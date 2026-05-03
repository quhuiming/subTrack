package com.subtrack.notification.vo;

import java.time.LocalDate;

public record NotificationVo(Long id, String type, String title, String content, String readStatus, LocalDate remindDate) {
}
