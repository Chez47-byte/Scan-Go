package com.retail.billing.domain;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UuidGenerator;

@Entity @Table(name = "session_items")
public class SessionItem {
  @Id @UuidGenerator private UUID id;
  @Column(name = "session_id") private UUID sessionId; @Column(name = "product_id") private String productId; @Column(name = "product_name") private String productName;
  private String brand; @Type(JsonType.class) @Column(columnDefinition = "jsonb") private Map<String, String> variant;
  @Column(name = "original_price") private BigDecimal originalPrice; @Column(name = "discount_percent") private BigDecimal discountPercent;
  @Column(name = "final_price") private BigDecimal finalPrice; private Integer quantity; @Column(name = "line_total") private BigDecimal lineTotal;
  public SessionItem() {}
  public SessionItem(UUID sessionId, String productId, String productName, String brand, Map<String, String> variant, BigDecimal originalPrice,
      BigDecimal discountPercent, BigDecimal finalPrice, Integer quantity, BigDecimal lineTotal) {
    this.sessionId = sessionId; this.productId = productId; this.productName = productName; this.brand = brand; this.variant = variant;
    this.originalPrice = originalPrice; this.discountPercent = discountPercent; this.finalPrice = finalPrice; this.quantity = quantity; this.lineTotal = lineTotal;
  }
  public UUID getSessionId() { return sessionId; } public String getProductId() { return productId; } public String getProductName() { return productName; }
  public String getBrand() { return brand; } public Map<String, String> getVariant() { return variant; } public BigDecimal getOriginalPrice() { return originalPrice; }
  public BigDecimal getDiscountPercent() { return discountPercent; } public BigDecimal getFinalPrice() { return finalPrice; } public Integer getQuantity() { return quantity; } public BigDecimal getLineTotal() { return lineTotal; }
}
