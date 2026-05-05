package com.subtrack.subscription.vo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SubscriptionVo(
    Long id,
    String name,
    Long categoryId,
    BigDecimal amount,
    String currency,
    String cycleType,
    LocalDate nextBillingDate,
    Integer billingDay,
    Long paymentMethodId,
    Boolean autoRenew,
    String status,
    String remark,
    BigDecimal totalPaidAmount
) {
}
