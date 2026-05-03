package com.subtrack.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.subtrack.bill.BillMapper;
import com.subtrack.bill.BillRecord;
import com.subtrack.bill.enums.BillStatus;
import com.subtrack.common.util.TimeUtil;
import com.subtrack.subscription.CycleCalculator;
import com.subtrack.subscription.Subscription;
import com.subtrack.subscription.SubscriptionMapper;
import com.subtrack.subscription.enums.CycleType;
import com.subtrack.subscription.enums.SubscriptionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class BillGenerationService {
    private final SubscriptionMapper subscriptionMapper;
    private final BillMapper billMapper;
    private final CycleCalculator cycleCalculator;

    @Transactional
    public void generateDueBills(LocalDate today) {
        subscriptionMapper.selectList(new LambdaQueryWrapper<Subscription>()
            .eq(Subscription::getDeleted, 0)
            .eq(Subscription::getStatus, SubscriptionStatus.ACTIVE.name())
            .le(Subscription::getNextBillingDate, today)).forEach(subscription -> generateOne(subscription, today));
    }

    public void refreshOverdue(LocalDate today) {
        billMapper.selectList(new LambdaQueryWrapper<BillRecord>()
            .eq(BillRecord::getDeleted, 0)
            .eq(BillRecord::getStatus, BillStatus.PENDING.name())
            .lt(BillRecord::getDueDate, today)).forEach(bill -> {
                bill.setStatus(BillStatus.OVERDUE.name());
                bill.setUpdatedAt(TimeUtil.now());
                billMapper.updateById(bill);
            });
    }

    private void generateOne(Subscription subscription, LocalDate today) {
        LocalDate dueDate = subscription.getNextBillingDate();
        BillRecord bill = new BillRecord();
        bill.setUserId(subscription.getUserId());
        bill.setSubscriptionId(subscription.getId());
        bill.setBillName(subscription.getName());
        bill.setAmount(subscription.getAmount());
        bill.setCurrency(subscription.getCurrency());
        bill.setDueDate(dueDate);
        bill.setPaymentMethodId(subscription.getPaymentMethodId());
        bill.setStatus(dueDate.isBefore(today) ? BillStatus.OVERDUE.name() : BillStatus.PENDING.name());
        bill.setRemark(subscription.getRemark());
        bill.setCreatedAt(TimeUtil.now());
        bill.setUpdatedAt(TimeUtil.now());
        bill.setDeleted(0);
        try {
            billMapper.insert(bill);
        } catch (DuplicateKeyException ignored) {
        }
        LocalDate next = cycleCalculator.next(dueDate, CycleType.valueOf(subscription.getCycleType()), subscription.getCustomDays(), subscription.getBillingDay());
        if (next == null) {
            subscription.setStatus(SubscriptionStatus.CANCELLED.name());
        } else {
            subscription.setNextBillingDate(next);
        }
        subscription.setUpdatedAt(TimeUtil.now());
        subscriptionMapper.updateById(subscription);
    }
}
