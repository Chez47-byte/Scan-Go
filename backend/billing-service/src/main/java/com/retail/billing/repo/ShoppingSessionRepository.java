package com.retail.billing.repo;

import com.retail.billing.domain.ShoppingSession;
import com.retail.common.domain.enums.SessionStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;

public interface ShoppingSessionRepository extends JpaRepository<ShoppingSession, UUID> {
  Optional<ShoppingSession> findByExitQrPayload(String exitQrPayload);
  Page<ShoppingSession> findByCustomerIdAndStatusIn(UUID customerId, List<SessionStatus> statuses, Pageable pageable);
  Page<ShoppingSession> findByStatusIn(List<SessionStatus> statuses, Pageable pageable);
  long countByStatusIn(List<SessionStatus> statuses);
  @Query("select sum(s.grandTotal) from ShoppingSession s where s.status in :statuses")
  BigDecimal sumGrandTotal(@Param("statuses") List<SessionStatus> statuses);
}
