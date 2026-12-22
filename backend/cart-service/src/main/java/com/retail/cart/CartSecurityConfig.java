package com.retail.cart;

import com.retail.security.JwtTokenProvider;
import com.retail.security.InternalServiceAuthFilter;
import com.retail.security.SecurityConfig;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CartSecurityConfig extends SecurityConfig {
  public CartSecurityConfig(JwtTokenProvider jwtTokenProvider, InternalServiceAuthFilter internalServiceAuthFilter) {
    super(jwtTokenProvider, internalServiceAuthFilter);
  }
}
