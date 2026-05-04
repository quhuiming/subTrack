package com.subtrack.statistics.vo;

import com.subtrack.bill.vo.BillVo;
import com.subtrack.subscription.vo.SubscriptionVo;

import java.math.BigDecimal;
import java.util.List;

public record DashboardVo(
    BigDecimal monthlyExpected,
    BigDecimal monthlyPaid,
    Long pendingBillCount,
    Long upcomingSubscriptionCount,
    BigDecimal monthlyBudget,
    BigDecimal budgetUsageRate,
    List<SubscriptionVo> upcomingSubscriptions,
    List<BillVo> recentBills
) {
}
