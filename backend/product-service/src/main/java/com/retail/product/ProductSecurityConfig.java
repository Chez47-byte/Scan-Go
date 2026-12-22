package com.retail.product;

import com.retail.security.JwtTokenProvider;
import com.retail.security.InternalServiceAuthFilter;
import com.retail.security.SecurityConfig;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ProductSecurityConfig extends SecurityConfig {
  public ProductSecurityConfig(JwtTokenProvider jwtTokenProvider, InternalServiceAuthFilter internalServiceAuthFilter) {
    super(jwtTokenProvider, internalServiceAuthFilter);
  }
}
