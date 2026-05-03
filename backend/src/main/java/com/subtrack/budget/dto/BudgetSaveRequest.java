package com.subtrack.budget.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BudgetSaveRequest(@NotNull @Positive BigDecimal amount, String period, Long categoryId, Boolean enabled, LocalDate startDate, LocalDate endDate) {
}
