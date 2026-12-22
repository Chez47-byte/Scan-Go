package com.retail.security;

import com.retail.common.domain.enums.UserRole;
import com.retail.common.domain.exception.UnauthorizedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenProvider {
  private static final Duration ACCESS_TTL = Duration.ofMinutes(15);
  private static final Duration REFRESH_TTL = Duration.ofDays(7);

  private final StringRedisTemplate redisTemplate;
  private final PrivateKey privateKey;
  private final PublicKey publicKey;

  public JwtTokenProvider(StringRedisTemplate redisTemplate) {
    this.redisTemplate = redisTemplate;
    KeyPair devKeyPair = null;
    if (usesDevKeys()) {
      devKeyPair = generateDevKeyPair();
    }
    this.privateKey = devKeyPair == null ? privateKeyFromEnv() : devKeyPair.getPrivate();
    this.publicKey = devKeyPair == null ? publicKeyFromEnv() : devKeyPair.getPublic();
  }

  public String generateAccessToken(UUID userId, UserRole role, String email) {
    Instant now = Instant.now();
    return Jwts.builder()
        .subject(userId.toString())
        .claim("role", role.name())
        .claim("email", email)
        .issuedAt(Date.from(now))
        .expiration(Date.from(now.plus(ACCESS_TTL)))
        .signWith(privateKey, SignatureAlgorithm.RS256)
        .compact();
  }

  public String generateRefreshToken(UUID userId) {
    Instant now = Instant.now();
    String token = Jwts.builder()
        .subject(userId.toString())
        .issuedAt(Date.from(now))
        .expiration(Date.from(now.plus(REFRESH_TTL)))
        .signWith(privateKey, SignatureAlgorithm.RS256)
        .compact();
    redisTemplate.opsForValue().set("refresh:" + userId, token, REFRESH_TTL);
    return token;
  }

  public Claims validateToken(String token) {
    try {
      return Jwts.parser().verifyWith(publicKey).build().parseSignedClaims(token).getPayload();
    } catch (Exception ex) {
      throw new UnauthorizedException("Invalid or expired token");
    }
  }

  public UUID extractUserId(String token) {
    return UUID.fromString(validateToken(token).getSubject());
  }

  public UserRole extractRole(String token) {
    return UserRole.valueOf(validateToken(token).get("role", String.class));
  }

  private PrivateKey privateKeyFromEnv() {
    try {
      byte[] der = decodePem(System.getenv("JWT_PRIVATE_KEY"));
      return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(der));
    } catch (Exception ex) {
      throw new IllegalStateException("JWT_PRIVATE_KEY must contain a base64 PEM PKCS8 RSA private key", ex);
    }
  }

  private PublicKey publicKeyFromEnv() {
    try {
      byte[] der = decodePem(System.getenv("JWT_PUBLIC_KEY"));
      return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(der));
    } catch (Exception ex) {
      throw new IllegalStateException("JWT_PUBLIC_KEY must contain a base64 PEM RSA public key", ex);
    }
  }

  private byte[] decodePem(String value) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("Missing JWT key");
    }
    String decoded = new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    String normalized = decoded
        .replace("-----BEGIN PRIVATE KEY-----", "")
        .replace("-----END PRIVATE KEY-----", "")
        .replace("-----BEGIN PUBLIC KEY-----", "")
        .replace("-----END PUBLIC KEY-----", "")
        .replaceAll("\\s", "");
    return Base64.getDecoder().decode(normalized);
  }

  private boolean usesDevKeys() {
    String privateKey = System.getenv("JWT_PRIVATE_KEY");
    String publicKey = System.getenv("JWT_PUBLIC_KEY");
    return isPlaceholder(privateKey) || isPlaceholder(publicKey);
  }

  private boolean isPlaceholder(String value) {
    return value == null || value.isBlank() || value.startsWith("<");
  }

  private KeyPair generateDevKeyPair() {
    try {
      KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
      generator.initialize(2048);
      return generator.generateKeyPair();
    } catch (Exception ex) {
      throw new IllegalStateException("Unable to generate local development JWT key pair", ex);
    }
  }
}
