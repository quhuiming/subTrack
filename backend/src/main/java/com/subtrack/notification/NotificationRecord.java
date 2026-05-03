package com.subtrack.notification;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("notification_record")
public class NotificationRecord {
    @TableId
    private Long id;
    private Long userId;
    private String type;
    private String targetType;
    private Long targetId;
    private String title;
    private String content;
    private String readStatus;
    private String sendStatus;
    private LocalDate remindDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer deleted;
}
