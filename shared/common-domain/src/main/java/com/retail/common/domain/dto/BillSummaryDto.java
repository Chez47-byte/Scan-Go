package com.retail.common.domain.dto;

import java.math.BigDecimal;
import java.util.List;

public record BillSummaryDto(
    List<BillRowDto> items,
    int totalItems,
    BigDecimal grossCartTotal,
    BigDecimal totalPromoSavings,
    BigDecimal gst,
    BigDecimal grandFinalTotal
) {}
