package com.subtrack.scheduler;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class BillGenerationJob {
    private final DistributedLockService lockService;
    private final BillGenerationService billGenerationService;
    private final ReminderGenerationService reminderGenerationService;

    @Scheduled(cron = "0 5 0 * * *")
    public void runDaily() {
        LocalDate today = LocalDate.now();
        lockService.runWithDailyLock("bill_generate_lock", today, () -> {
            billGenerationService.generateDueBills(today);
            billGenerationService.refreshOverdue(today);
            reminderGenerationService.generate(today);
        });
    }
}
