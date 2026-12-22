package com.retail.common.domain.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SessionHistoryDto(
    UUID sessionId,
    String shortOrderId,
    String storeName,
    Instant paidAt,
    BigDecimal grandFinalTotal,
    Integer itemCount,
    BillSummaryDto bill
) {}
