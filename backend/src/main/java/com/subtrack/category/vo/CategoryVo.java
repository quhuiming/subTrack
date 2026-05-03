package com.subtrack.category.vo;

import java.math.BigDecimal;

public record CategoryVo(Long id, String name, String icon, String color, BigDecimal monthlyBudget, Integer sortOrder) {
}
