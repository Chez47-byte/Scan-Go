package com.retail.cart.repo;

import com.retail.cart.domain.CartItem;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CartItemRepository extends JpaRepository<CartItem, UUID> {
  List<CartItem> findBySessionId(UUID sessionId);
  Optional<CartItem> findBySessionIdAndProductId(UUID sessionId, String productId);
  @Modifying @Query("delete from CartItem c where c.sessionId = :sessionId")
  void deleteBySessionId(@Param("sessionId") UUID sessionId);
}
