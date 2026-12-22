package com.retail.auth;

import com.retail.security.JwtTokenProvider;
import com.retail.security.InternalServiceAuthFilter;
import com.retail.security.SecurityConfig;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AuthSecurityConfig extends SecurityConfig {
  public AuthSecurityConfig(JwtTokenProvider jwtTokenProvider, InternalServiceAuthFilter internalServiceAuthFilter) {
    super(jwtTokenProvider, internalServiceAuthFilter);
  }
}
