package com.subtrack.subscription;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("subscription")
public class Subscription {
    @TableId
    private Long id;
    private Long userId;
    private String name;
    private Long categoryId;
    private BigDecimal amount;
    private String currency;
    private String cycleType;
    private Integer customDays;
    private LocalDate startDate;
    private LocalDate nextBillingDate;
    private Integer billingDay;
    private Long paymentMethodId;
    private Integer autoRenew;
    private String status;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer deleted;
}
