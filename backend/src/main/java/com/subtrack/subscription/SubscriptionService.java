package com.subtrack.subscription;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.subtrack.bill.BillMapper;
import com.subtrack.bill.BillRecord;
import com.subtrack.common.api.PageResponse;
import com.subtrack.common.exception.BusinessException;
import com.subtrack.common.exception.ErrorCode;
import com.subtrack.common.security.UserContext;
import com.subtrack.common.util.TimeUtil;
import com.subtrack.subscription.dto.SubscriptionSaveRequest;
import com.subtrack.subscription.enums.SubscriptionStatus;
import com.subtrack.subscription.vo.SubscriptionVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubscriptionService {
    private final SubscriptionMapper subscriptionMapper;
    private final BillMapper billMapper;

    public PageResponse<SubscriptionVo> page(String keyword, Long categoryId, String status, Boolean autoRenew, Integer dueInDays, long pageNo, long pageSize) {
        LambdaQueryWrapper<Subscription> query = new LambdaQueryWrapper<Subscription>()
            .eq(Subscription::getUserId, UserContext.userId())
            .eq(Subscription::getDeleted, 0)
            .orderByAsc(Subscription::getNextBillingDate);
        if (keyword != null && !keyword.isBlank()) query.like(Subscription::getName, keyword);
        if (categoryId != null) query.eq(Subscription::getCategoryId, categoryId);
        if (status != null && !status.isBlank()) query.eq(Subscription::getStatus, status);
        if (autoRenew != null) query.eq(Subscription::getAutoRenew, autoRenew ? 1 : 0);
        if (dueInDays != null) query.le(Subscription::getNextBillingDate, java.time.LocalDate.now().plusDays(dueInDays));
        Page<Subscription> page = subscriptionMapper.selectPage(Page.of(pageNo, pageSize), query);

        List<Long> subscriptionIds = page.getRecords().stream().map(Subscription::getId).toList();
        Map<Long, BigDecimal> paidMap = buildPaidAmountMap(subscriptionIds);

        return new PageResponse<>(pageNo, pageSize, page.getTotal(), page.getRecords().stream().map(s -> toVo(s, paidMap)).toList());
    }

    public SubscriptionVo get(Long id) {
        Subscription s = owned(id);
        Map<Long, BigDecimal> paidMap = buildPaidAmountMap(List.of(id));
        return toVo(s, paidMap);
    }

    public SubscriptionVo create(SubscriptionSaveRequest request) {
        Subscription s = new Subscription();
        apply(s, request);
        s.setUserId(UserContext.userId());
        s.setStatus(SubscriptionStatus.ACTIVE.name());
        s.setCreatedAt(TimeUtil.now());
        s.setUpdatedAt(TimeUtil.now());
        s.setDeleted(0);
        subscriptionMapper.insert(s);
        return toVo(s, Map.of());
    }

    public SubscriptionVo update(Long id, SubscriptionSaveRequest request) {
        Subscription s = owned(id);
        apply(s, request);
        s.setUpdatedAt(TimeUtil.now());
        subscriptionMapper.updateById(s);
        return toVo(s, buildPaidAmountMap(List.of(id)));
    }

    public void pause(Long id) {
        changeStatus(id, SubscriptionStatus.PAUSED);
    }

    public void resume(Long id) {
        changeStatus(id, SubscriptionStatus.ACTIVE);
    }

    public void cancel(Long id) {
        changeStatus(id, SubscriptionStatus.CANCELLED);
    }

    public void delete(Long id) {
        Subscription s = owned(id);
        s.setDeleted(1);
        s.setUpdatedAt(TimeUtil.now());
        subscriptionMapper.updateById(s);
    }

    public Subscription owned(Long id) {
        Subscription s = subscriptionMapper.selectById(id);
        if (s == null || s.getDeleted() == 1 || !s.getUserId().equals(UserContext.userId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "Subscription not found");
        }
        return s;
    }

    private void changeStatus(Long id, SubscriptionStatus status) {
        Subscription s = owned(id);
        s.setStatus(status.name());
        s.setUpdatedAt(TimeUtil.now());
        subscriptionMapper.updateById(s);
    }

    private void apply(Subscription s, SubscriptionSaveRequest request) {
        s.setName(request.name());
        s.setCategoryId(request.categoryId());
        s.setAmount(request.amount());
        s.setCurrency(request.currency() == null ? "CNY" : request.currency());
        s.setCycleType(request.cycleType().name());
        s.setCustomDays(request.customDays());
        s.setStartDate(request.startDate());
        s.setNextBillingDate(request.nextBillingDate());
        s.setBillingDay(request.billingDay());
        s.setPaymentMethodId(request.paymentMethodId());
        s.setAutoRenew(Boolean.FALSE.equals(request.autoRenew()) ? 0 : 1);
        s.setRemark(request.remark());
    }

    private SubscriptionVo toVo(Subscription s, Map<Long, BigDecimal> paidMap) {
        return new SubscriptionVo(s.getId(), s.getName(), s.getCategoryId(), s.getAmount(), s.getCurrency(), s.getCycleType(), s.getNextBillingDate(), s.getBillingDay(), s.getPaymentMethodId(), s.getAutoRenew() == 1, s.getStatus(), s.getRemark(), paidMap.getOrDefault(s.getId(), BigDecimal.ZERO));
    }

    private Map<Long, BigDecimal> buildPaidAmountMap(List<Long> subscriptionIds) {
        if (subscriptionIds.isEmpty()) return Map.of();
        List<BillRecord> paidBills = billMapper.selectList(new LambdaQueryWrapper<BillRecord>()
            .eq(BillRecord::getUserId, UserContext.userId())
            .eq(BillRecord::getDeleted, 0)
            .in(BillRecord::getSubscriptionId, subscriptionIds)
            .eq(BillRecord::getStatus, "PAID"));
        return paidBills.stream().collect(Collectors.groupingBy(BillRecord::getSubscriptionId, Collectors.reducing(BigDecimal.ZERO, BillRecord::getAmount, BigDecimal::add)));
    }
}
