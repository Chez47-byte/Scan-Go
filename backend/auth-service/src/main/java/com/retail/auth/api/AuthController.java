package com.retail.auth.api;

import com.retail.auth.api.AuthDtos.*;
import com.retail.auth.service.AuthService;
import jakarta.validation.Valid;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {
  private final AuthService authService;
  public AuthController(AuthService authService) { this.authService = authService; }

  @PostMapping("/register") MessageResponse register(@Valid @RequestBody RegisterRequest request) { return authService.register(request); }
  @PostMapping("/verify-otp") AuthResponse verify(@Valid @RequestBody VerifyOtpRequest request) { return authService.verifyOtp(request); }
  @PostMapping("/login") AuthResponse login(@Valid @RequestBody LoginRequest request) { return authService.login(request); }
  @PostMapping("/refresh") AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest request) { return authService.refresh(request); }
  @PostMapping("/logout") ResponseEntity<Void> logout(@RequestHeader("X-User-Id") UUID userId) { authService.logout(userId); return ResponseEntity.noContent().build(); }
  @PostMapping("/forgot-password") MessageResponse forgot(@RequestBody Map<String, String> body) { return authService.forgotPassword(body.get("email")); }
  @PostMapping("/reset-password") MessageResponse reset(@Valid @RequestBody ResetPasswordRequest request) { return authService.resetPassword(request); }
  @GetMapping("/users/{id}") Object user(@PathVariable UUID id) { return authService.getUser(id); }
}
