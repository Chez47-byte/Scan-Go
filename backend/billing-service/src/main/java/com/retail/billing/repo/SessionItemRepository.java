package com.retail.billing.repo;

import com.retail.billing.domain.SessionItem;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessionItemRepository extends JpaRepository<SessionItem, UUID> {
  List<SessionItem> findBySessionId(UUID sessionId);
}
