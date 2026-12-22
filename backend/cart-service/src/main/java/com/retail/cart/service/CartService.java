package com.retail.cart.service;

import com.retail.cart.client.ProductClient;
import com.retail.cart.domain.CartItem;
import com.retail.cart.domain.ShoppingSession;
import com.retail.cart.repo.CartItemRepository;
import com.retail.cart.repo.ShoppingSessionRepository;
import com.retail.common.domain.dto.CartDto;
import com.retail.common.domain.dto.CartItemDto;
import com.retail.common.domain.enums.SessionStatus;
import com.retail.common.domain.exception.ResourceNotFoundException;
import com.retail.common.domain.exception.UnauthorizedException;
import com.retail.common.domain.util.BillCalculator;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {
  private final ShoppingSessionRepository sessions; private final CartItemRepository items; private final ProductClient products;
  public CartService(ShoppingSessionRepository sessions, CartItemRepository items, ProductClient products) {
    this.sessions = sessions; this.items = items; this.products = products;
  }

  @Transactional
  public ShoppingSession startOrResumeSession(UUID customerId, String storeName) {
    return sessions.findFirstByCustomerIdAndStatus(customerId, SessionStatus.ACTIVE).orElseGet(() -> {
      ShoppingSession s = new ShoppingSession(); s.setCustomerId(customerId); s.setStoreName(storeName); return sessions.save(s);
    });
  }

  @Transactional
  public CartDto getCart(UUID sessionId) {
    var cartItems = items.findBySessionId(sessionId).stream().map(item -> {
      var product = products.getProduct(item.getProductId());
      BigDecimal finalPrice = product.finalPrice() == null ? BillCalculator.finalPrice(product.originalPrice(), product.discountPercent()) : product.finalPrice();
      return new CartItemDto(item.getId(), item.getSessionId(), product, item.getQuantity(), BillCalculator.lineTotal(finalPrice, item.getQuantity()));
    }).toList();
    var bill = BillCalculator.buildSummaryFromCart(cartItems);
    ShoppingSession session = sessions.findById(sessionId).orElseThrow(() -> new ResourceNotFoundException("Session not found"));
    session.setSubtotal(bill.grossCartTotal().subtract(bill.totalPromoSavings()));
    session.setTotalDiscount(bill.totalPromoSavings()); session.setTax(bill.gst()); session.setGrandTotal(bill.grandFinalTotal());
    return new CartDto(sessionId, cartItems, session.getSubtotal(), session.getTotalDiscount(), session.getTax(), session.getGrandTotal());
  }

  @Transactional
  public CartDto addItem(UUID userId, String barcodeId, int quantity) {
    ShoppingSession session = sessions.findFirstByCustomerIdAndStatus(userId, SessionStatus.ACTIVE)
        .orElseGet(() -> startOrResumeSession(userId, "TRENDS / ZUDIO"));
    products.getProduct(barcodeId);
    CartItem item = items.findBySessionIdAndProductId(session.getId(), barcodeId).orElseGet(() -> {
      CartItem ci = new CartItem(); ci.setSessionId(session.getId()); ci.setProductId(barcodeId); ci.setQuantity(0); return ci;
    });
    item.setQuantity(item.getQuantity() + Math.max(quantity, 1));
    items.save(item);
    return getCart(session.getId());
  }

  @Transactional
  public CartDto updateQuantity(UUID itemId, UUID userId, int qty) {
    CartItem item = items.findById(itemId).orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
    verifyOwner(item.getSessionId(), userId);
    if (qty <= 0) items.delete(item); else { item.setQuantity(qty); items.save(item); }
    return getCart(item.getSessionId());
  }

  @Transactional public CartDto removeItem(UUID itemId, UUID userId) { return updateQuantity(itemId, userId, 0); }
  @Transactional public void clearCart(UUID sessionId) { items.deleteBySessionId(sessionId); }

  private void verifyOwner(UUID sessionId, UUID userId) {
    ShoppingSession s = sessions.findById(sessionId).orElseThrow(() -> new ResourceNotFoundException("Session not found"));
    if (!s.getCustomerId().equals(userId)) throw new UnauthorizedException("Cart does not belong to user");
  }
}
