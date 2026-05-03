package com.subtrack.subscription;

import com.subtrack.common.exception.BusinessException;
import com.subtrack.common.exception.ErrorCode;
import com.subtrack.subscription.enums.CycleType;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.YearMonth;

@Component
public class CycleCalculator {
    public LocalDate next(LocalDate current, CycleType cycleType, Integer customDays, Integer billingDay) {
        if (cycleType == CycleType.ONCE) {
            return null;
        }
        if (cycleType == CycleType.CUSTOM_DAYS) {
            if (customDays == null || customDays <= 0) {
                throw new BusinessException(ErrorCode.VALIDATION_ERROR, "customDays must be positive");
            }
            return current.plusDays(customDays);
        }
        int months = switch (cycleType) {
            case MONTHLY -> 1;
            case QUARTERLY -> 3;
            case HALF_YEARLY -> 6;
            case YEARLY -> 12;
            default -> throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Unsupported cycle type");
        };
        LocalDate target = current.plusMonths(months);
        if (billingDay == null) {
            return target;
        }
        YearMonth yearMonth = YearMonth.from(target);
        return yearMonth.atDay(Math.min(billingDay, yearMonth.lengthOfMonth()));
    }
}
