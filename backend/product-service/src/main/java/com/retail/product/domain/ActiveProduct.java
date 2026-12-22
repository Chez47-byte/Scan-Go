package com.retail.product.domain;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.Type;

@Entity
@Table(name = "active_products")
public class ActiveProduct {
  @Id private String id;
  private String name;
  private String brand;
  private String category;
  private String description;
  @Column(name = "original_price") private BigDecimal originalPrice;
  @Column(name = "discount_percent") private BigDecimal discountPercent = BigDecimal.ZERO;
  @Column(name = "final_price", insertable = false, updatable = false) private BigDecimal finalPrice;
  @Type(JsonType.class) @Column(columnDefinition = "jsonb") private Map<String, String> variant;
  @Column(name = "stock_qty") private Integer stockQty = 1;
  @Column(name = "image_url") private String imageUrl;
  @Column(name = "created_by") private UUID createdBy;
  @Column(name = "created_at") private Instant createdAt = Instant.now();
  @Column(name = "updated_at") private Instant updatedAt = Instant.now();

  @PreUpdate void preUpdate() { updatedAt = Instant.now(); }
  public String getId() { return id; } public void setId(String id) { this.id = id; }
  public String getName() { return name; } public void setName(String name) { this.name = name; }
  public String getBrand() { return brand; } public void setBrand(String brand) { this.brand = brand; }
  public String getCategory() { return category; } public void setCategory(String category) { this.category = category; }
  public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
  public BigDecimal getOriginalPrice() { return originalPrice; } public void setOriginalPrice(BigDecimal originalPrice) { this.originalPrice = originalPrice; }
  public BigDecimal getDiscountPercent() { return discountPercent; } public void setDiscountPercent(BigDecimal discountPercent) { this.discountPercent = discountPercent; }
  public BigDecimal getFinalPrice() { return finalPrice; }
  public Map<String, String> getVariant() { return variant; } public void setVariant(Map<String, String> variant) { this.variant = variant; }
  public Integer getStockQty() { return stockQty; } public void setStockQty(Integer stockQty) { this.stockQty = stockQty; }
  public String getImageUrl() { return imageUrl; } public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
  public UUID getCreatedBy() { return createdBy; } public void setCreatedBy(UUID createdBy) { this.createdBy = createdBy; }
}
