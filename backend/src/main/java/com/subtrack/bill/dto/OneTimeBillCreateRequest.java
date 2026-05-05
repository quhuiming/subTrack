package com.subtrack.bill.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OneTimeBillCreateRequest(
    @NotBlank String billName,
    @NotNull @Positive BigDecimal amount,
    String currency,
    @NotNull LocalDate dueDate,
    LocalDate paidDate,
    Long paymentMethodId,
    String status,
    String remark
) {
}
