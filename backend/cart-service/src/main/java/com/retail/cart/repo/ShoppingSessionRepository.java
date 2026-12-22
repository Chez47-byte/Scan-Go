package com.retail.cart.repo;

import com.retail.cart.domain.ShoppingSession;
import com.retail.common.domain.enums.SessionStatus;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShoppingSessionRepository extends JpaRepository<ShoppingSession, UUID> {
  Optional<ShoppingSession> findFirstByCustomerIdAndStatus(UUID customerId, SessionStatus status);
}
