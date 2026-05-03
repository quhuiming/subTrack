package com.subtrack.statistics.vo;

import java.math.BigDecimal;

public record StatisticsOverviewVo(BigDecimal monthlyTotal, BigDecimal annualTotal, BigDecimal budgetUsageRate) {
}
