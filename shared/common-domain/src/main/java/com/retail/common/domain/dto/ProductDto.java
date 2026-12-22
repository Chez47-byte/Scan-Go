package com.retail.common.domain.dto;

import java.math.BigDecimal;
import java.util.Map;

public record ProductDto(
    String id,
    String name,
    String brand,
    String category,
    String description,
    BigDecimal originalPrice,
    BigDecimal discountPercent,
    BigDecimal finalPrice,
    Map<String, String> variant,
    Integer stockQty,
    String imageUrl
) {}
