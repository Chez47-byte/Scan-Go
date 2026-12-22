package com.retail.auth.service;

import com.retail.auth.api.AuthDtos.*;
import com.retail.auth.domain.User;
import com.retail.auth.repo.UserRepository;
import com.retail.common.domain.dto.UserDto;
import com.retail.common.domain.exception.DuplicateResourceException;
import com.retail.common.domain.exception.ResourceNotFoundException;
import com.retail.common.domain.exception.UnauthorizedException;
import com.retail.common.domain.exception.ValidationException;
import com.retail.security.JwtTokenProvider;
import com.retail.utils.EmailUtil;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.UUID;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
  private final UserRepository users;
  private final PasswordEncoder passwordEncoder;
  private final StringRedisTemplate redis;
  private final EmailUtil emailUtil;
  private final JwtTokenProvider jwt;
  private final SecureRandom random = new SecureRandom();

  public AuthService(UserRepository users, PasswordEncoder passwordEncoder, StringRedisTemplate redis,
      EmailUtil emailUtil, JwtTokenProvider jwt) {
    this.users = users;
    this.passwordEncoder = passwordEncoder;
    this.redis = redis;
    this.emailUtil = emailUtil;
    this.jwt = jwt;
  }

  @Transactional
  public MessageResponse register(RegisterRequest request) {
    if (users.existsByEmail(request.email())) throw new DuplicateResourceException("Email already registered");
    if (users.existsByPhone(request.phone())) throw new DuplicateResourceException("Phone already registered");
    User user = new User();
    user.setFullName(request.fullName());
    user.setEmail(request.email());
    user.setPhone(request.phone());
    user.setPasswordHash(passwordEncoder.encode(request.password()));
    users.save(user);
    sendOtp(request.email());
    return new MessageResponse("OTP sent to " + request.email());
  }

  @Transactional
  public AuthResponse verifyOtp(VerifyOtpRequest request) {
    User user = users.findByEmail(request.email()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    verifyOtpValue(request.email(), request.otp());
    user.setVerified(true);
    return authResponse(user);
  }

  public AuthResponse login(LoginRequest request) {
    User user = users.findByEmail(request.email()).orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
    if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) throw new UnauthorizedException("Invalid credentials");
    if (!user.isVerified()) throw new UnauthorizedException("Account is not verified");
    return authResponse(user);
  }

  public AuthResponse refresh(RefreshTokenRequest request) {
    UUID userId = jwt.extractUserId(request.refreshToken());
    String stored = redis.opsForValue().get("refresh:" + userId);
    if (!request.refreshToken().equals(stored)) throw new UnauthorizedException("Refresh token revoked");
    User user = users.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    return authResponse(user);
  }

  public void logout(UUID userId) {
    redis.delete("refresh:" + userId);
  }

  public MessageResponse forgotPassword(String email) {
    if (users.findByEmail(email).isEmpty()) throw new ResourceNotFoundException("User not found");
    sendOtp(email);
    return new MessageResponse("OTP sent to " + email);
  }

  @Transactional
  public MessageResponse resetPassword(ResetPasswordRequest request) {
    verifyOtpValue(request.email(), request.otp());
    User user = users.findByEmail(request.email()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    user.setPasswordHash(passwordEncoder.encode(request.password()));
    return new MessageResponse("Password reset successful");
  }

  public UserDto getUser(UUID id) {
    return users.findById(id).map(this::toDto).orElseThrow(() -> new ResourceNotFoundException("User not found"));
  }

  private void sendOtp(String email) {
    String otp = String.format("%06d", random.nextInt(1_000_000));
    redis.opsForValue().set("otp:" + email, otp, Duration.ofMinutes(10));
    emailUtil.sendOtpEmail(email, otp);
  }

  private void verifyOtpValue(String email, String otp) {
    String stored = redis.opsForValue().get("otp:" + email);
    if (stored == null) throw new ValidationException("otp", "expired");
    if (!stored.equals(otp)) throw new ValidationException("otp", "invalid");
    redis.delete("otp:" + email);
  }

  private AuthResponse authResponse(User user) {
    return new AuthResponse(jwt.generateAccessToken(user.getId(), user.getRole(), user.getEmail()),
        jwt.generateRefreshToken(user.getId()), toDto(user));
  }

  private UserDto toDto(User user) {
    return new UserDto(user.getId(), user.getFullName(), user.getEmail(), user.getPhone(), user.getRole());
  }
}
