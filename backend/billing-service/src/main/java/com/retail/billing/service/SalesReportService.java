package com.retail.billing.service;

import com.retail.billing.api.SalesReportDtos;
import com.retail.billing.repo.SessionItemRepository;
import com.retail.billing.repo.ShoppingSessionRepository;
import com.retail.common.domain.enums.SessionStatus;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SalesReportService {
  private static final List<SessionStatus> COMPLETED = List.of(SessionStatus.PAID, SessionStatus.EXITED);
  private final ShoppingSessionRepository sessions;
  private final SessionItemRepository items;

  public SalesReportService(ShoppingSessionRepository sessions, SessionItemRepository items) {
    this.sessions = sessions;
    this.items = items;
  }

  public SalesReportDtos.Summary summary() {
    BigDecimal revenue = sessions.sumGrandTotal(COMPLETED);
    Long quantity = items.sumQuantityForStatuses(COMPLETED);
    return new SalesReportDtos.Summary(sessions.countByStatusIn(COMPLETED),
        revenue == null ? BigDecimal.ZERO : revenue, quantity == null ? 0 : quantity);
  }

  public Page<SalesReportDtos.Bill> bills(int page, int size) {
    var paging = PageRequest.of(Math.max(0, page), Math.max(1, Math.min(size, 100)),
        Sort.by(Sort.Direction.DESC, "paidAt"));
    return sessions.findByStatusIn(COMPLETED, paging).map(s ->
        new SalesReportDtos.Bill(s.getId(), s.getStoreName(), s.getPaidAt(), s.getGrandTotal(), s.getStatus()));
  }
}
