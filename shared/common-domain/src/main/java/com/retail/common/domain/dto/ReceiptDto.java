package com.retail.common.domain.dto;

import java.time.Instant;
import java.util.UUID;

public record ReceiptDto(
    UUID sessionId,
    String shortOrderId,
    String shortCustomerId,
    String storeName,
    String customerName,
    Instant paidAt,
    BillSummaryDto bill,
    String exitQrPayload,
    String receiptPdfUrl
) {}
