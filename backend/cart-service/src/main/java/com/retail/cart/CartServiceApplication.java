package com.retail.cart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;

@SpringBootApplication(scanBasePackages = "com.retail")
public class CartServiceApplication {
  public static void main(String[] args) { SpringApplication.run(CartServiceApplication.class, args); }
  @Bean RestClient.Builder restClientBuilder() { return RestClient.builder(); }
}
