package com.subtrack.statistics.vo;

import java.math.BigDecimal;

public record TopSpendingVo(Long targetId, String name, BigDecimal amount, BigDecimal percentage) {
}
