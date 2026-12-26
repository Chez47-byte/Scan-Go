package com.retail.billing.repo;

import com.retail.billing.domain.SessionItem;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.retail.common.domain.enums.SessionStatus;
import org.springframework.data.repository.query.Param;

public interface SessionItemRepository extends JpaRepository<SessionItem, UUID> {
  List<SessionItem> findBySessionId(UUID sessionId);
  @Query("select sum(i.quantity) from SessionItem i where i.sessionId in (select s.id from ShoppingSession s where s.status in :statuses)")
  Long sumQuantityForStatuses(@Param("statuses") List<SessionStatus> statuses);
}
