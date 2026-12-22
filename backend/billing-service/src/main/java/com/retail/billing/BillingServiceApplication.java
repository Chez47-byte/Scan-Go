package com.retail.billing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.client.RestClient;

@EnableAsync
@SpringBootApplication(scanBasePackages = "com.retail")
public class BillingServiceApplication {
  public static void main(String[] args) { SpringApplication.run(BillingServiceApplication.class, args); }
  @Bean RestClient.Builder restClientBuilder() { return RestClient.builder(); }
}
