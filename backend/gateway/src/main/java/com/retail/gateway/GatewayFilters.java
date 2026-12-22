package com.retail.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.retail.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Configuration
public class GatewayFilters {
  private static final Logger log = LoggerFactory.getLogger(GatewayFilters.class);
  private static final Set<String> PUBLIC = Set.of("/auth/register", "/auth/login", "/auth/verify-otp",
      "/auth/forgot-password", "/auth/reset-password", "/auth/refresh");

  @Bean
  @Order(-2147483648)
  GlobalFilter jwtGlobalFilter(JwtTokenProvider jwt) {
    return (exchange, chain) -> {
      String path = exchange.getRequest().getPath().value();
      if (PUBLIC.contains(path) || path.startsWith("/actuator/")) return chain.filter(exchange);
      String header = exchange.getRequest().getHeaders().getFirst("Authorization");
      if (header == null || !header.startsWith("Bearer ")) return unauthorized(exchange);
      try {
        Claims claims = jwt.validateToken(header.substring(7));
        var request = exchange.getRequest().mutate()
            .header("X-User-Id", claims.getSubject())
            .header("X-User-Role", claims.get("role", String.class))
            .header("X-User-Email", claims.get("email", String.class))
            .build();
        return chain.filter(exchange.mutate().request(request).build());
      } catch (Exception ex) {
        return unauthorized(exchange);
      }
    };
  }

  @Bean
  @Order(-50)
  GlobalFilter rateLimitFilter(ReactiveStringRedisTemplate redis) {
    return (exchange, chain) -> {
      String ip = exchange.getRequest().getRemoteAddress() == null ? "unknown" : exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
      String key = "ratelimit:" + ip;
      return redis.opsForValue().increment(key)
          .flatMap(count -> redis.expire(key, Duration.ofSeconds(60)).thenReturn(count))
          .flatMap(count -> {
            if (count > 100) {
              exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
              exchange.getResponse().getHeaders().set("Retry-After", "60");
              return exchange.getResponse().setComplete();
            }
            return chain.filter(exchange);
          });
    };
  }

  @Bean
  @Order(0)
  GlobalFilter requestLoggingFilter() {
    return (exchange, chain) -> {
      String requestId = UUID.randomUUID().toString();
      Instant start = Instant.now();
      log.info("[REQ] {} {} {}", requestId, exchange.getRequest().getMethod(), exchange.getRequest().getPath());
      exchange.getResponse().getHeaders().add("X-Request-Id", requestId);
      return chain.filter(exchange).doFinally(signal ->
          log.info("[RES] {} {} {}ms", requestId, exchange.getResponse().getStatusCode(), Duration.between(start, Instant.now()).toMillis()));
    };
  }

  private Mono<Void> unauthorized(ServerWebExchange exchange) {
    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
    exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
    byte[] bytes = "{\"success\":false,\"error\":\"UNAUTHORIZED\",\"message\":\"Invalid or expired token\"}".getBytes(StandardCharsets.UTF_8);
    DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
    return exchange.getResponse().writeWith(Mono.just(buffer));
  }
}
