package com.retail.common.domain.dto;

import java.math.BigDecimal;
import java.util.Map;

public record BillRowDto(
    String productId,
    String productName,
    String brand,
    Map<String, String> variant,
    BigDecimal originalPrice,
    BigDecimal discountPercent,
    BigDecimal discountAmount,
    BigDecimal finalPrice,
    Integer quantity,
    BigDecimal lineTotal
) {}
