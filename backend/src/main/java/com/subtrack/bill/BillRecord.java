package com.subtrack.bill;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("bill_record")
public class BillRecord {
    @TableId
    private Long id;
    private Long userId;
    private Long subscriptionId;
    private String billName;
    private BigDecimal amount;
    private String currency;
    private LocalDate dueDate;
    private LocalDate paidDate;
    private Long paymentMethodId;
    private String status;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer deleted;
}
