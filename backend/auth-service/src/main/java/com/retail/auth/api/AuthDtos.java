package com.retail.auth.api;

import com.retail.common.domain.dto.UserDto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
  private AuthDtos() {}
  public record RegisterRequest(@NotBlank String fullName, @Email @NotBlank String email,
      @Pattern(regexp = "^[6-9]\\d{9}$") String phone, @Size(min = 8) String password) {}
  public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}
  public record VerifyOtpRequest(@Email @NotBlank String email, @NotBlank @Size(min = 6, max = 6) String otp) {}
  public record RefreshTokenRequest(@NotBlank String refreshToken) {}
  public record ResetPasswordRequest(@Email @NotBlank String email, @NotBlank @Size(min = 6, max = 6) String otp,
      @Size(min = 8) String password) {}
  public record MessageResponse(String message) {}
  public record AuthResponse(String accessToken, String refreshToken, UserDto user) {}
}
