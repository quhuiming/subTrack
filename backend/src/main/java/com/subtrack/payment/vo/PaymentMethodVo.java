package com.subtrack.payment.vo;

public record PaymentMethodVo(Long id, String name, String type, Boolean defaultMethod, String remark) {
}
