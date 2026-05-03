package com.subtrack.payment.dto;

import jakarta.validation.constraints.NotBlank;

public record PaymentMethodSaveRequest(@NotBlank String name, @NotBlank String type, Boolean defaultMethod, String remark) {
}
