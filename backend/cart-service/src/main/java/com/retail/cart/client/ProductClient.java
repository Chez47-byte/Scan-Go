package com.retail.cart.client;

import com.retail.common.domain.dto.ProductDto;
import com.retail.common.domain.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ProductClient {
  private final RestClient restClient;
  private final String internalToken;

  public ProductClient(
      RestClient.Builder builder,
      @Value("${clients.product-service:http://localhost:8082}") String baseUrl,
      @Value("${internal.service-token:dev-internal-token}") String internalToken) {
    this.restClient = builder.baseUrl(baseUrl).build();
    this.internalToken = internalToken;
  }

  public ProductDto getProduct(String barcodeId) {
    return restClient.get()
        .uri("/products/{id}", barcodeId)
        .header("X-Internal-Token", internalToken)
        .retrieve()
        .onStatus(status -> status.value() == 404, (req, res) -> { throw new ResourceNotFoundException("Product not found"); })
        .body(ProductDto.class);
  }
}
