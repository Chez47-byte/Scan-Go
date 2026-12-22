package com.retail.billing.service;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.retail.billing.api.BillingDtos.OrderResponse;
import com.retail.billing.api.BillingDtos.PaymentRequest;
import com.retail.billing.client.ServiceClients;
import com.retail.billing.domain.SessionItem;
import com.retail.billing.domain.ShoppingSession;
import com.retail.billing.repo.SessionItemRepository;
import com.retail.billing.repo.ShoppingSessionRepository;
import com.retail.common.domain.dto.BillRowDto;
import com.retail.common.domain.dto.BillSummaryDto;
import com.retail.common.domain.dto.CartDto;
import com.retail.common.domain.dto.ExitScanResultDto;
import com.retail.common.domain.dto.ProductDto;
import com.retail.common.domain.dto.ReceiptDto;
import com.retail.common.domain.dto.SessionHistoryDto;
import com.retail.common.domain.dto.UserDto;
import com.retail.common.domain.enums.SessionStatus;
import com.retail.common.domain.exception.PaymentException;
import com.retail.common.domain.exception.ResourceNotFoundException;
import com.retail.common.domain.util.BillCalculator;
import com.retail.utils.PdfReceiptGenerator;
import com.retail.utils.QrCodeUtil;
import com.retail.utils.S3Util;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.apache.commons.codec.digest.HmacUtils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BillingService {
  private static final String CURRENCY = "INR";
  private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

  private final ShoppingSessionRepository sessions;
  private final SessionItemRepository sessionItems;
  private final ServiceClients clients;
  private final S3Util s3;
  private final PdfReceiptGenerator pdf;
  private final RazorpayClient razorpayClient;
  private final String razorpayKeySecret;

  public BillingService(
      ShoppingSessionRepository sessions,
      SessionItemRepository sessionItems,
      ServiceClients clients,
      S3Util s3,
      PdfReceiptGenerator pdf,
      RazorpayClient razorpayClient,
      @Value("${razorpay.key.secret:local_secret}") String razorpayKeySecret) {
    this.sessions = sessions;
    this.sessionItems = sessionItems;
    this.clients = clients;
    this.s3 = s3;
    this.pdf = pdf;
    this.razorpayClient = razorpayClient;
    this.razorpayKeySecret = razorpayKeySecret;
  }

  public OrderResponse createOrder(UUID sessionId) {
    CartDto cart = clients.getCart(sessionId);
    requireNonEmptyCart(cart);

    try {
      JSONObject options = new JSONObject();
      options.put("amount", toPaise(cart.grandTotal()));
      options.put("currency", CURRENCY);
      options.put("receipt", sessionId.toString());

      String orderId = razorpayClient.orders.create(options).get("id");
      return new OrderResponse(orderId, cart.grandTotal(), CURRENCY);
    } catch (RazorpayException ex) {
      throw new PaymentException("Unable to create Razorpay order");
    }
  }

  @Transactional
  public ReceiptDto processPayment(UUID sessionId, PaymentRequest request) {
    ShoppingSession session = loadActiveSession(sessionId);
    CartDto cart = clients.getCart(sessionId);
    requireNonEmptyCart(cart);
    verifyRazorpaySignature(request);

    List<SessionItem> paidItems = snapshotCartItems(sessionId, cart);
    sessionItems.saveAll(paidItems);

    clients.batchDeleteProducts(productIds(cart));
    clients.clearCart(sessionId);

    BillSummaryDto bill = buildSummary(paidItems);
    markPaid(session, request, bill);
    attachExitQr(session);
    sessions.save(session);

    generateReceiptPdfAsync(sessionId);

    UserDto customer = clients.getUser(session.getCustomerId());
    return receiptFor(session, customer, bill, session.getExitQrPayload());
  }

  @Async
  public CompletableFuture<Void> generateReceiptPdfAsync(UUID sessionId) {
    ShoppingSession session = sessions.findById(sessionId)
        .orElseThrow(() -> new ResourceNotFoundException("Session not found"));
    UserDto user = clients.getUser(session.getCustomerId());
    BillSummaryDto bill = buildSummary(sessionItems.findBySessionId(sessionId));
    ReceiptDto receipt = receiptFor(session, user, bill, session.getExitQrPayload());

    String key = "sessions/%s/receipt_%s_%s.pdf".formatted(
        sessionId,
        receipt.shortOrderId().substring(1),
        DateTimeFormatter.ofPattern("ddMMyyyy").withZone(IST).format(session.getPaidAt()));

    session.setReceiptPdfUrl(s3.uploadBytes(key, pdf.generateReceipt(receipt), "application/pdf"));
    sessions.save(session);
    return CompletableFuture.completedFuture(null);
  }

  @Transactional
  public ExitScanResultDto verifyExit(String payload, UUID staffId) {
    ShoppingSession session = sessions.findByExitQrPayload(payload)
        .orElseThrow(() -> new ResourceNotFoundException("Session not found"));
    BillSummaryDto bill = buildSummary(sessionItems.findBySessionId(session.getId()));
    UserDto customer = clients.getUser(session.getCustomerId());

    if (session.getStatus() != SessionStatus.PAID) {
      return exitDenied(session, customer, bill);
    }

    session.setStatus(SessionStatus.EXITED);
    session.setExitVerifiedAt(Instant.now());
    session.setExitVerifiedBy(staffId);
    return exitApproved(session, customer, bill);
  }

  public Page<SessionHistoryDto> history(UUID customerId, int page, int size) {
    PageRequest request = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "paidAt"));
    return sessions.findByCustomerIdAndStatusIn(customerId, List.of(SessionStatus.PAID, SessionStatus.EXITED), request)
        .map(this::toHistory);
  }

  private ShoppingSession loadActiveSession(UUID sessionId) {
    ShoppingSession session = sessions.findById(sessionId)
        .orElseThrow(() -> new ResourceNotFoundException("Session not found"));
    if (session.getStatus() != SessionStatus.ACTIVE) {
      throw new PaymentException("Session already paid or expired");
    }
    return session;
  }

  private void verifyRazorpaySignature(PaymentRequest request) {
    String data = request.razorpayOrderId() + "|" + request.razorpayPaymentId();
    String expected = HmacUtils.hmacSha256Hex(razorpayKeySecret, data);
    if (!expected.equals(request.razorpaySignature())) {
      throw new PaymentException("Invalid payment signature");
    }
  }

  private List<SessionItem> snapshotCartItems(UUID sessionId, CartDto cart) {
    return cart.items().stream()
        .map(item -> {
          ProductDto product = item.product();
          BigDecimal finalPrice = product.finalPrice() == null
              ? BillCalculator.finalPrice(product.originalPrice(), product.discountPercent())
              : product.finalPrice();

          return new SessionItem(
              sessionId,
              product.id(),
              product.name(),
              product.brand(),
              product.variant(),
              product.originalPrice(),
              product.discountPercent(),
              finalPrice,
              item.quantity(),
              BillCalculator.lineTotal(finalPrice, item.quantity()));
        })
        .toList();
  }

  private void markPaid(ShoppingSession session, PaymentRequest request, BillSummaryDto bill) {
    session.setStatus(SessionStatus.PAID);
    session.setPaidAt(Instant.now());
    session.setPaymentMethod(request.paymentMethod());
    session.setPaymentReference(request.razorpayPaymentId());
    session.setRazorpayOrderId(request.razorpayOrderId());
    session.setSubtotal(bill.grossCartTotal().subtract(bill.totalPromoSavings()));
    session.setTotalDiscount(bill.totalPromoSavings());
    session.setTax(bill.gst());
    session.setGrandTotal(bill.grandFinalTotal());
  }

  private void attachExitQr(ShoppingSession session) {
    String payload = session.getId().toString();
    String key = "sessions/" + session.getId() + "/exit-qr.png";
    session.setExitQrPayload(payload);
    session.setExitQrUrl(s3.uploadBytes(key, QrCodeUtil.generateQrPng(payload, 400), "image/png"));
  }

  private ReceiptDto receiptFor(ShoppingSession session, UserDto customer, BillSummaryDto bill, String qrPayload) {
    return new ReceiptDto(
        session.getId(),
        BillCalculator.shortOrderId(session.getId()),
        BillCalculator.shortCustomerId(session.getCustomerId()),
        session.getStoreName(),
        customer.fullName(),
        session.getPaidAt(),
        bill,
        qrPayload,
        session.getReceiptPdfUrl());
  }

  private SessionHistoryDto toHistory(ShoppingSession session) {
    BillSummaryDto bill = buildSummary(sessionItems.findBySessionId(session.getId()));
    return new SessionHistoryDto(
        session.getId(),
        BillCalculator.shortOrderId(session.getId()),
        session.getStoreName(),
        session.getPaidAt(),
        bill.grandFinalTotal(),
        bill.totalItems(),
        bill);
  }

  private ExitScanResultDto exitApproved(ShoppingSession session, UserDto customer, BillSummaryDto bill) {
    return new ExitScanResultDto(
        true,
        "EXIT APPROVED",
        customer.fullName(),
        BillCalculator.shortOrderId(session.getId()),
        session.getPaidAt(),
        bill.grandFinalTotal(),
        bill);
  }

  private ExitScanResultDto exitDenied(ShoppingSession session, UserDto customer, BillSummaryDto bill) {
    return new ExitScanResultDto(
        false,
        "Payment not completed",
        customer.fullName(),
        BillCalculator.shortOrderId(session.getId()),
        session.getPaidAt(),
        bill.grandFinalTotal(),
        bill);
  }

  private BillSummaryDto buildSummary(List<SessionItem> items) {
    List<BillRowDto> rows = items.stream()
        .map(item -> new BillRowDto(
            item.getProductId(),
            item.getProductName(),
            item.getBrand(),
            item.getVariant(),
            item.getOriginalPrice(),
            item.getDiscountPercent(),
            BillCalculator.discountAmount(item.getOriginalPrice(), item.getDiscountPercent()),
            item.getFinalPrice(),
            item.getQuantity(),
            item.getLineTotal()))
        .toList();
    return BillCalculator.buildSummary(rows);
  }

  private List<String> productIds(CartDto cart) {
    return cart.items().stream().map(item -> item.product().id()).toList();
  }

  private void requireNonEmptyCart(CartDto cart) {
    if (cart.items().isEmpty()) {
      throw new PaymentException("Cart is empty");
    }
  }

  private long toPaise(BigDecimal amount) {
    return amount.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).longValueExact();
  }
}
