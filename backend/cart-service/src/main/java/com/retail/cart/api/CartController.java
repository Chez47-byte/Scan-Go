package com.retail.cart.api;

import com.retail.cart.service.CartService;
import com.retail.common.domain.dto.CartDto;
import java.util.Map;
import java.util.UUID;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/cart")
public class CartController {
  private final CartService service;
  public CartController(CartService service) { this.service = service; }
  public record AddItemRequest(String barcodeId, Integer quantity) {}
  public record QuantityRequest(Integer quantity) {}

  @PostMapping("/session") Object session(@RequestHeader("X-User-Id") UUID userId, @RequestBody Map<String, String> body) {
    return service.startOrResumeSession(userId, body.getOrDefault("storeName", "TRENDS / ZUDIO"));
  }
  @GetMapping CartDto get(@RequestHeader("X-User-Id") UUID userId) {
    var session = service.startOrResumeSession(userId, "TRENDS / ZUDIO"); return service.getCart(session.getId());
  }
  @GetMapping("/{sessionId}") CartDto getBySession(@PathVariable UUID sessionId) { return service.getCart(sessionId); }
  @PostMapping("/items") CartDto add(@RequestHeader("X-User-Id") UUID userId, @RequestBody AddItemRequest req) {
    return service.addItem(userId, req.barcodeId(), req.quantity() == null ? 1 : req.quantity());
  }
  @PatchMapping("/items/{itemId}") CartDto update(@PathVariable UUID itemId, @RequestHeader("X-User-Id") UUID userId, @RequestBody QuantityRequest req) {
    return service.updateQuantity(itemId, userId, req.quantity());
  }
  @DeleteMapping("/items/{itemId}") CartDto remove(@PathVariable UUID itemId, @RequestHeader("X-User-Id") UUID userId) { return service.removeItem(itemId, userId); }
  @DeleteMapping("/{sessionId}") void clear(@PathVariable UUID sessionId) { service.clearCart(sessionId); }
}
