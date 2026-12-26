package com.retail.billing.api;

import com.retail.common.domain.enums.SessionStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class SalesReportDtos {
  private SalesReportDtos() {}
  public record Summary(long bills, BigDecimal revenue, long itemsSold) {}
  public record Bill(UUID sessionId, String storeName, Instant paidAt, BigDecimal total, SessionStatus status) {}
}
