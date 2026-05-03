package com.subtrack.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.subtrack.notification.NotificationService;
import com.subtrack.notification.enums.NotificationType;
import com.subtrack.subscription.Subscription;
import com.subtrack.subscription.SubscriptionMapper;
import com.subtrack.subscription.enums.SubscriptionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReminderGenerationService {
    private final SubscriptionMapper subscriptionMapper;
    private final NotificationService notificationService;

    public void generate(LocalDate today) {
        for (Integer days : List.of(7, 3, 0)) {
            LocalDate target = today.plusDays(days);
            subscriptionMapper.selectList(new LambdaQueryWrapper<Subscription>()
                .eq(Subscription::getDeleted, 0)
                .eq(Subscription::getStatus, SubscriptionStatus.ACTIVE.name())
                .eq(Subscription::getNextBillingDate, target)).forEach(s ->
                notificationService.createUnique(s.getUserId(), NotificationType.DUE_SOON.name(), "SUBSCRIPTION", s.getId(),
                    "订阅即将到期", s.getName() + " 将在 " + s.getNextBillingDate() + " 到期", today));
        }
    }
}
