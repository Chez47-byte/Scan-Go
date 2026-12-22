package com.retail.common.domain.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CartDto(
    UUID sessionId,
    List<CartItemDto> items,
    BigDecimal subtotal,
    BigDecimal totalDiscount,
    BigDecimal tax,
    BigDecimal grandTotal
) {}
