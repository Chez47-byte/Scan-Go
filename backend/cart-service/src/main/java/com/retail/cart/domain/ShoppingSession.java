package com.retail.cart.domain;

import com.retail.common.domain.enums.PaymentMethod;
import com.retail.common.domain.enums.SessionStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.UuidGenerator;

@Entity @Table(name = "shopping_sessions")
public class ShoppingSession {
  @Id @UuidGenerator private UUID id;
  @Column(name = "customer_id") private UUID customerId;
  @Column(name = "store_name") private String storeName;
  @Enumerated(EnumType.STRING) private SessionStatus status = SessionStatus.ACTIVE;
  private BigDecimal subtotal; @Column(name = "total_discount") private BigDecimal totalDiscount;
  private BigDecimal tax; @Column(name = "grand_total") private BigDecimal grandTotal;
  @Enumerated(EnumType.STRING) @Column(name = "payment_method") private PaymentMethod paymentMethod;
  @Column(name = "created_at") private Instant createdAt = Instant.now();
  public UUID getId() { return id; } public UUID getCustomerId() { return customerId; } public void setCustomerId(UUID customerId) { this.customerId = customerId; }
  public String getStoreName() { return storeName; } public void setStoreName(String storeName) { this.storeName = storeName; }
  public SessionStatus getStatus() { return status; } public void setStatus(SessionStatus status) { this.status = status; }
  public BigDecimal getSubtotal() { return subtotal; } public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
  public BigDecimal getTotalDiscount() { return totalDiscount; } public void setTotalDiscount(BigDecimal totalDiscount) { this.totalDiscount = totalDiscount; }
  public BigDecimal getTax() { return tax; } public void setTax(BigDecimal tax) { this.tax = tax; }
  public BigDecimal getGrandTotal() { return grandTotal; } public void setGrandTotal(BigDecimal grandTotal) { this.grandTotal = grandTotal; }
}
