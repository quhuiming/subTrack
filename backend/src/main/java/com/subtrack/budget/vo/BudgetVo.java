package com.subtrack.budget.vo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BudgetVo(Long id, BigDecimal amount, String period, Long categoryId, Boolean enabled, LocalDate startDate, LocalDate endDate) {
}
