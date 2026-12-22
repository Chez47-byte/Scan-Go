package com.retail.billing.api;

import com.retail.common.domain.enums.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public final class BillingDtos {
  private BillingDtos() {}
  public record PaymentRequest(@NotBlank String razorpayOrderId, @NotBlank String razorpayPaymentId,
      @NotBlank String razorpaySignature, @NotNull PaymentMethod paymentMethod, @NotNull UUID sessionId) {}
  public record OrderRequest(@NotNull UUID sessionId) {}
  public record OrderResponse(String orderId, BigDecimal amount, String currency) {}
  public record ExitRequest(@NotBlank String exitQrPayload) {}
}
