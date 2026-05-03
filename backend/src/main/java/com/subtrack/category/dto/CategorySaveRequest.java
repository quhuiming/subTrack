package com.subtrack.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CategorySaveRequest(
    @NotBlank String name,
    @NotBlank String icon,
    @NotBlank String color,
    BigDecimal monthlyBudget,
    @NotNull Integer sortOrder
) {
}
