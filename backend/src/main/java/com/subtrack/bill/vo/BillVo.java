package com.subtrack.bill.vo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BillVo(
    Long id,
    Long subscriptionId,
    String billName,
    String billType,
    BigDecimal amount,
    String currency,
    LocalDate dueDate,
    LocalDate paidDate,
    Long paymentMethodId,
    String status,
    String remark
) {
}
