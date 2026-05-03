package com.subtrack.subscription.dto;

import com.subtrack.subscription.enums.CycleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record SubscriptionSaveRequest(
    @NotBlank String name,
    @NotNull Long categoryId,
    @NotNull @Positive BigDecimal amount,
    String currency,
    @NotNull CycleType cycleType,
    Integer customDays,
    @NotNull LocalDate startDate,
    @NotNull LocalDate nextBillingDate,
    Integer billingDay,
    Long paymentMethodId,
    Boolean autoRenew,
    List<Integer> remindDays,
    String remark
) {
}
