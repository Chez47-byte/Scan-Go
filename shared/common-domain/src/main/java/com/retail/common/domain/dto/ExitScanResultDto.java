package com.retail.common.domain.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ExitScanResultDto(
    boolean allowed,
    String reason,
    String customerName,
    String shortOrderId,
    Instant paidAt,
    BigDecimal grandFinalTotal,
    BillSummaryDto bill
) {}
