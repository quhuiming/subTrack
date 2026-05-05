package com.subtrack.bill;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.subtrack.bill.dto.BillMarkPaidRequest;
import com.subtrack.bill.dto.OneTimeBillCreateRequest;
import com.subtrack.bill.enums.BillStatus;
import com.subtrack.bill.vo.BillVo;
import com.subtrack.category.Category;
import com.subtrack.category.CategoryMapper;
import com.subtrack.common.api.PageResponse;
import com.subtrack.common.exception.BusinessException;
import com.subtrack.common.exception.ErrorCode;
import com.subtrack.common.security.UserContext;
import com.subtrack.common.util.TimeUtil;
import com.subtrack.subscription.Subscription;
import com.subtrack.subscription.SubscriptionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class BillService {
    private final BillMapper billMapper;
    private final SubscriptionMapper subscriptionMapper;
    private final CategoryMapper categoryMapper;

    public PageResponse<BillVo> page(String month, String status, Long subscriptionId, long pageNo, long pageSize) {
        LocalDate start = month == null ? LocalDate.now().withDayOfMonth(1) : LocalDate.parse(month + "-01");
        LocalDate end = start.plusMonths(1);
        refreshOverdueBills(start, end, subscriptionId);
        LambdaQueryWrapper<BillRecord> query = new LambdaQueryWrapper<BillRecord>()
            .eq(BillRecord::getUserId, UserContext.userId())
            .eq(BillRecord::getDeleted, 0)
            .ge(BillRecord::getDueDate, start)
            .lt(BillRecord::getDueDate, end)
            .orderByAsc(BillRecord::getDueDate);
        if ("PENDING".equals(status)) query.in(BillRecord::getStatus, BillStatus.PENDING.name(), BillStatus.OVERDUE.name());
        else if (status != null && !status.isBlank() && !"ALL".equals(status)) query.eq(BillRecord::getStatus, status);
        if (subscriptionId != null) query.eq(BillRecord::getSubscriptionId, subscriptionId);
        Page<BillRecord> page = billMapper.selectPage(Page.of(pageNo, pageSize), query);
        return new PageResponse<>(pageNo, pageSize, page.getTotal(), page.getRecords().stream().map(this::toVo).toList());
    }

    public BillVo get(Long id) {
        return toVo(owned(id));
    }

    public BillVo createOneTime(OneTimeBillCreateRequest request) {
        BillStatus status = oneTimeStatus(request.status());
        LocalDate paidDate = request.paidDate() == null ? request.dueDate() : request.paidDate();
        BillRecord bill = new BillRecord();
        bill.setUserId(UserContext.userId());
        bill.setBillName(request.billName());
        bill.setAmount(request.amount());
        bill.setCurrency(request.currency() == null ? "CNY" : request.currency());
        bill.setDueDate(request.dueDate());
        bill.setPaidDate(status == BillStatus.PAID ? paidDate : null);
        bill.setPaymentMethodId(request.paymentMethodId());
        bill.setStatus(status.name());
        bill.setRemark(request.remark());
        bill.setCreatedAt(TimeUtil.now());
        bill.setUpdatedAt(TimeUtil.now());
        bill.setDeleted(0);
        billMapper.insert(bill);
        return toVo(bill);
    }

    private BillStatus oneTimeStatus(String status) {
        if (status == null || status.isBlank()) return BillStatus.PAID;
        try {
            BillStatus billStatus = BillStatus.valueOf(status);
            if (billStatus == BillStatus.PAID || billStatus == BillStatus.PENDING) return billStatus;
        } catch (IllegalArgumentException ignored) {
        }
        throw new BusinessException(ErrorCode.VALIDATION_ERROR, "One-time bill status must be PAID or PENDING");
    }

    public BillVo markPaid(Long id, BillMarkPaidRequest request) {
        BillRecord bill = owned(id);
        if (!BillStatus.PENDING.name().equals(bill.getStatus()) && !BillStatus.OVERDUE.name().equals(bill.getStatus())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "Only pending or overdue bills can be paid");
        }
        bill.setStatus(BillStatus.PAID.name());
        bill.setPaidDate(request.paidDate());
        bill.setAmount(request.amount());
        bill.setPaymentMethodId(request.paymentMethodId());
        bill.setUpdatedAt(TimeUtil.now());
        billMapper.updateById(bill);
        return toVo(bill);
    }

    public void cancel(Long id) {
        BillRecord bill = owned(id);
        if (BillStatus.PAID.name().equals(bill.getStatus())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "Paid bills cannot be cancelled");
        }
        bill.setStatus(BillStatus.CANCELLED.name());
        bill.setUpdatedAt(TimeUtil.now());
        billMapper.updateById(bill);
    }

    public BillRecord owned(Long id) {
        BillRecord bill = billMapper.selectById(id);
        if (bill == null || bill.getDeleted() == 1 || !bill.getUserId().equals(UserContext.userId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "Bill not found");
        }
        return bill;
    }

    public BillVo toVo(BillRecord bill) {
        return new BillVo(bill.getId(), bill.getSubscriptionId(), bill.getBillName(), billType(bill), bill.getAmount(), bill.getCurrency(), bill.getDueDate(), bill.getPaidDate(), bill.getPaymentMethodId(), bill.getStatus(), bill.getRemark());
    }

    private String billType(BillRecord bill) {
        if (bill.getSubscriptionId() == null) return "生活账单";
        Subscription subscription = subscriptionMapper.selectById(bill.getSubscriptionId());
        if (subscription == null || !subscription.getUserId().equals(UserContext.userId())) return "订阅服务";
        Category category = categoryMapper.selectById(subscription.getCategoryId());
        if (category == null || category.getDeleted() == 1 || !category.getUserId().equals(UserContext.userId())) return "订阅服务";
        return category.getName();
    }

    private void refreshOverdueBills(LocalDate start, LocalDate end, Long subscriptionId) {
        LambdaQueryWrapper<BillRecord> query = new LambdaQueryWrapper<BillRecord>()
            .eq(BillRecord::getUserId, UserContext.userId())
            .eq(BillRecord::getDeleted, 0)
            .eq(BillRecord::getStatus, BillStatus.PENDING.name())
            .ge(BillRecord::getDueDate, start)
            .lt(BillRecord::getDueDate, end)
            .lt(BillRecord::getDueDate, LocalDate.now());
        if (subscriptionId != null) query.eq(BillRecord::getSubscriptionId, subscriptionId);
        billMapper.selectList(query).forEach(bill -> {
            bill.setStatus(BillStatus.OVERDUE.name());
            bill.setUpdatedAt(TimeUtil.now());
            billMapper.updateById(bill);
        });
    }
}
