package com.retail.billing.client;

import com.retail.common.domain.dto.CartDto;
import com.retail.common.domain.dto.UserDto;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ServiceClients {
  private final RestClient cart; private final RestClient products; private final RestClient auth;
  private final String internalToken;

  public ServiceClients(RestClient.Builder builder, @Value("${clients.cart-service:http://localhost:8083}") String cartUrl,
      @Value("${clients.product-service:http://localhost:8082}") String productUrl,
      @Value("${clients.auth-service:http://localhost:8081}") String authUrl,
      @Value("${internal.service-token:dev-internal-token}") String internalToken) {
    this.cart = builder.baseUrl(cartUrl).build(); this.products = builder.baseUrl(productUrl).build(); this.auth = builder.baseUrl(authUrl).build();
    this.internalToken = internalToken;
  }

  public CartDto getCart(UUID sessionId) {
    return cart.get().uri("/cart/{id}", sessionId).header("X-Internal-Token", internalToken).retrieve().body(CartDto.class);
  }

  public void clearCart(UUID sessionId) {
    cart.delete().uri("/cart/{id}", sessionId).header("X-Internal-Token", internalToken).retrieve().toBodilessEntity();
  }

  public void batchDeleteProducts(List<String> ids) {
    products.method(org.springframework.http.HttpMethod.DELETE).uri("/products/batch")
        .header("X-Internal-Token", internalToken)
        .body(ids)
        .retrieve()
        .toBodilessEntity();
  }

  public UserDto getUser(UUID userId) {
    return auth.get().uri("/auth/users/{id}", userId).header("X-Internal-Token", internalToken).retrieve().body(UserDto.class);
  }
}
