package com.subtrack.statistics.vo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record SubscriptionMonthlyCostVo(
    BigDecimal monthlyTotal,
    BigDecimal annualTotal,
    Long subscriptionCount,
    List<Item> items
) {
    public record Item(
        Long subscriptionId,
        String name,
        Long categoryId,
        BigDecimal amount,
        String cycleType,
        BigDecimal monthlyAmount,
        LocalDate nextBillingDate
    ) {
    }
}
