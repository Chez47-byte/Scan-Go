package com.retail.common.domain.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CartItemDto(UUID id, UUID sessionId, ProductDto product, Integer quantity, BigDecimal lineTotal) {}
