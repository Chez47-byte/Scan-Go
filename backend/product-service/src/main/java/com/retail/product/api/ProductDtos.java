package com.retail.product.api;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Map;

public final class ProductDtos {
  private ProductDtos() {}
  public record CreateProductRequest(
      @NotBlank @Size(min = 4, max = 50) @Pattern(regexp = "^[0-9A-Za-z\\-]+$") String productId,
      @NotBlank String name,
      String brand,
      String category,
      String description,
      @NotNull @Positive BigDecimal originalPrice,
      @DecimalMin("0") @DecimalMax("100") BigDecimal discountPercent,
      Map<String, String> variant,
      @Min(1) Integer stockQty
  ) {}
  public record UpdateProductRequest(String name, String brand, String category, String description,
      BigDecimal originalPrice, BigDecimal discountPercent, Map<String, String> variant, Integer stockQty) {}
}
