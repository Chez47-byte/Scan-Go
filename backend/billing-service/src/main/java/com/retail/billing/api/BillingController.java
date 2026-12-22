package com.retail.billing.api;

import com.retail.billing.api.BillingDtos.*;
import com.retail.billing.service.BillingService;
import com.retail.common.domain.dto.ExitScanResultDto;
import com.retail.common.domain.dto.ReceiptDto;
import com.retail.common.domain.dto.SessionHistoryDto;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/billing")
public class BillingController {
  private final BillingService service;
  public BillingController(BillingService service) { this.service = service; }

  @PostMapping("/orders")
  OrderResponse order(@Valid @RequestBody OrderRequest request) {
    return service.createOrder(request.sessionId());
  }

  @PostMapping("/pay")
  ReceiptDto pay(@Valid @RequestBody PaymentRequest request) {
    return service.processPayment(request.sessionId(), request);
  }

  @PostMapping("/verify-exit")
  ExitScanResultDto exit(@RequestHeader("X-User-Id") UUID staffId, @Valid @RequestBody ExitRequest request) {
    return service.verifyExit(request.exitQrPayload(), staffId);
  }

  @GetMapping("/history")
  Page<SessionHistoryDto> history(
      @RequestHeader("X-User-Id") UUID userId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return service.history(userId, page, size);
  }
}
