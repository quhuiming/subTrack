package com.subtrack.category;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("subscription_category")
public class Category {
    @TableId
    private Long id;
    private Long userId;
    private String name;
    private String icon;
    private String color;
    private BigDecimal monthlyBudget;
    private Integer sortOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer deleted;
}
