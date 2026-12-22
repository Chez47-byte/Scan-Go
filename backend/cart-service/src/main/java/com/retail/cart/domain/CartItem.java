package com.retail.cart.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.UuidGenerator;

@Entity @Table(name = "cart_items")
public class CartItem {
  @Id @UuidGenerator private UUID id;
  @Column(name = "session_id") private UUID sessionId;
  @Column(name = "product_id") private String productId;
  private int quantity = 1;
  @Column(name = "added_at") private Instant addedAt = Instant.now();
  public UUID getId() { return id; } public UUID getSessionId() { return sessionId; } public void setSessionId(UUID sessionId) { this.sessionId = sessionId; }
  public String getProductId() { return productId; } public void setProductId(String productId) { this.productId = productId; }
  public int getQuantity() { return quantity; } public void setQuantity(int quantity) { this.quantity = quantity; }
}
