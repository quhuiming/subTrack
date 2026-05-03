package com.subtrack.statistics.vo;

import java.math.BigDecimal;

public record CategoryShareVo(Long categoryId, String categoryName, BigDecimal amount, BigDecimal percentage) {
}
