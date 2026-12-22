package com.retail.common.domain.util;

import com.retail.common.domain.dto.BillRowDto;
import com.retail.common.domain.dto.BillSummaryDto;
import com.retail.common.domain.dto.CartItemDto;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

public final class BillCalculator {
  private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
  private static final BigDecimal GST_RATE = new BigDecimal("0.18");

  private BillCalculator() {}

  public static BigDecimal discountAmount(BigDecimal originalPrice, BigDecimal discountPercent) {
    BigDecimal discount = discountPercent == null ? BigDecimal.ZERO : discountPercent;
    return originalPrice.multiply(discount).divide(HUNDRED, 2, RoundingMode.HALF_UP);
  }

  public static BigDecimal finalPrice(BigDecimal originalPrice, BigDecimal discountPercent) {
    return originalPrice.subtract(discountAmount(originalPrice, discountPercent)).setScale(2, RoundingMode.HALF_UP);
  }

  public static BigDecimal lineTotal(BigDecimal finalPrice, int qty) {
    return finalPrice.multiply(BigDecimal.valueOf(qty)).setScale(2, RoundingMode.HALF_UP);
  }

  public static BillSummaryDto buildSummaryFromCart(List<CartItemDto> items) {
    List<BillRowDto> rows = items.stream().map(item -> {
      var p = item.product();
      BigDecimal discount = discountAmount(p.originalPrice(), p.discountPercent());
      BigDecimal finalPrice = p.finalPrice() == null ? finalPrice(p.originalPrice(), p.discountPercent()) : p.finalPrice();
      return new BillRowDto(p.id(), p.name(), p.brand(), p.variant(), p.originalPrice(), p.discountPercent(),
          discount, finalPrice, item.quantity(), lineTotal(finalPrice, item.quantity()));
    }).toList();
    return buildSummary(rows);
  }

  public static BillSummaryDto buildSummary(List<BillRowDto> rows) {
    BigDecimal gross = BigDecimal.ZERO;
    BigDecimal savings = BigDecimal.ZERO;
    BigDecimal gstBase = BigDecimal.ZERO;
    int totalItems = 0;
    for (BillRowDto row : rows) {
      int qty = row.quantity() == null ? 0 : row.quantity();
      totalItems += qty;
      gross = gross.add(row.originalPrice().multiply(BigDecimal.valueOf(qty)));
      savings = savings.add(row.discountAmount().multiply(BigDecimal.valueOf(qty)));
      gstBase = gstBase.add(row.finalPrice().multiply(BigDecimal.valueOf(qty)));
    }
    gross = gross.setScale(2, RoundingMode.HALF_UP);
    savings = savings.setScale(2, RoundingMode.HALF_UP);
    BigDecimal gst = gstBase.multiply(GST_RATE).setScale(2, RoundingMode.HALF_UP);
    return new BillSummaryDto(rows, totalItems, gross, savings, gst, gstBase.add(gst).setScale(2, RoundingMode.HALF_UP));
  }

  public static String shortOrderId(UUID sessionId) {
    return "#" + sessionId.toString().substring(0, 6).toUpperCase();
  }

  public static String shortCustomerId(UUID userId) {
    return "USR-" + userId.toString().substring(0, 4).toUpperCase();
  }
}
