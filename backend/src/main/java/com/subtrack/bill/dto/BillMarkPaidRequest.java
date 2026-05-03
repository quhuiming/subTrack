package com.subtrack.bill.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BillMarkPaidRequest(@NotNull LocalDate paidDate, @NotNull @Positive BigDecimal amount, Long paymentMethodId) {
}
