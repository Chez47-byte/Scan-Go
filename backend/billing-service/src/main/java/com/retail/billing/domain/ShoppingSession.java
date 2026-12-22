package com.retail.billing.domain;

import com.retail.common.domain.enums.PaymentMethod;
import com.retail.common.domain.enums.SessionStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name = "shopping_sessions")
public class ShoppingSession {
  @Id private UUID id;
  @Column(name = "customer_id") private UUID customerId;
  @Column(name = "store_name") private String storeName;
  @Enumerated(EnumType.STRING) private SessionStatus status;
  private BigDecimal subtotal; @Column(name = "total_discount") private BigDecimal totalDiscount; private BigDecimal tax; @Column(name = "grand_total") private BigDecimal grandTotal;
  @Enumerated(EnumType.STRING) @Column(name = "payment_method") private PaymentMethod paymentMethod;
  @Column(name = "payment_reference") private String paymentReference; @Column(name = "razorpay_order_id") private String razorpayOrderId;
  @Column(name = "exit_qr_payload") private String exitQrPayload; @Column(name = "exit_qr_url") private String exitQrUrl; @Column(name = "receipt_pdf_url") private String receiptPdfUrl;
  @Column(name = "exit_verified_at") private Instant exitVerifiedAt; @Column(name = "exit_verified_by") private UUID exitVerifiedBy; @Column(name = "paid_at") private Instant paidAt;
  public UUID getId() { return id; } public UUID getCustomerId() { return customerId; } public String getStoreName() { return storeName; }
  public SessionStatus getStatus() { return status; } public void setStatus(SessionStatus status) { this.status = status; }
  public BigDecimal getGrandTotal() { return grandTotal; } public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; } public void setTotalDiscount(BigDecimal totalDiscount) { this.totalDiscount = totalDiscount; } public void setTax(BigDecimal tax) { this.tax = tax; } public void setGrandTotal(BigDecimal grandTotal) { this.grandTotal = grandTotal; }
  public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; } public void setPaymentReference(String paymentReference) { this.paymentReference = paymentReference; } public void setRazorpayOrderId(String razorpayOrderId) { this.razorpayOrderId = razorpayOrderId; }
  public String getExitQrPayload() { return exitQrPayload; } public void setExitQrPayload(String exitQrPayload) { this.exitQrPayload = exitQrPayload; } public void setExitQrUrl(String exitQrUrl) { this.exitQrUrl = exitQrUrl; }
  public String getReceiptPdfUrl() { return receiptPdfUrl; } public void setReceiptPdfUrl(String receiptPdfUrl) { this.receiptPdfUrl = receiptPdfUrl; }
  public Instant getPaidAt() { return paidAt; } public void setPaidAt(Instant paidAt) { this.paidAt = paidAt; }
  public void setExitVerifiedAt(Instant exitVerifiedAt) { this.exitVerifiedAt = exitVerifiedAt; } public void setExitVerifiedBy(UUID exitVerifiedBy) { this.exitVerifiedBy = exitVerifiedBy; }
}
