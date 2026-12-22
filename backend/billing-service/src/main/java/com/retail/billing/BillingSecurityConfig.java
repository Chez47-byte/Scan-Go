package com.retail.billing;

import com.retail.security.JwtTokenProvider;
import com.retail.security.InternalServiceAuthFilter;
import com.retail.security.SecurityConfig;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BillingSecurityConfig extends SecurityConfig {
  public BillingSecurityConfig(JwtTokenProvider jwtTokenProvider, InternalServiceAuthFilter internalServiceAuthFilter) {
    super(jwtTokenProvider, internalServiceAuthFilter);
  }
}
