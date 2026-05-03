package com.subtrack.bill;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.subtrack.bill.dto.BillMarkPaidRequest;
import com.subtrack.bill.dto.OneTimeBillCreateRequest;
import com.subtrack.bill.enums.BillStatus;
import com.subtrack.bill.vo.BillVo;
import com.subtrack.common.api.PageResponse;
import com.subtrack.common.exception.BusinessException;
import com.subtrack.common.exception.ErrorCode;
import com.subtrack.common.security.UserContext;
import com.subtrack.common.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class BillService {
    private final BillMapper billMapper;

    public PageResponse<BillVo> page(String month, String status, Long subscriptionId, long pageNo, long pageSize) {
        LocalDate start = month == null ? LocalDate.now().withDayOfMonth(1) : LocalDate.parse(month + "-01");
        LocalDate end = start.plusMonths(1);
        LambdaQueryWrapper<BillRecord> query = new LambdaQueryWrapper<BillRecord>()
            .eq(BillRecord::getUserId, UserContext.userId())
            .eq(BillRecord::getDeleted, 0)
            .ge(BillRecord::getDueDate, start)
            .lt(BillRecord::getDueDate, end)
            .orderByAsc(BillRecord::getDueDate);
        if (status != null && !status.isBlank() && !"ALL".equals(status)) query.eq(BillRecord::getStatus, status);
        if (subscriptionId != null) query.eq(BillRecord::getSubscriptionId, subscriptionId);
        Page<BillRecord> page = billMapper.selectPage(Page.of(pageNo, pageSize), query);
        return new PageResponse<>(pageNo, pageSize, page.getTotal(), page.getRecords().stream().map(this::toVo).toList());
    }

    public BillVo get(Long id) {
        return toVo(owned(id));
    }

    public BillVo createOneTime(OneTimeBillCreateRequest request) {
        BillRecord bill = new BillRecord();
        bill.setUserId(UserContext.userId());
        bill.setBillName(request.billName());
        bill.setAmount(request.amount());
        bill.setCurrency(request.currency() == null ? "CNY" : request.currency());
        bill.setDueDate(request.dueDate());
        bill.setPaymentMethodId(request.paymentMethodId());
        bill.setStatus(BillStatus.PENDING.name());
        bill.setRemark(request.remark());
        bill.setCreatedAt(TimeUtil.now());
        bill.setUpdatedAt(TimeUtil.now());
        bill.setDeleted(0);
        billMapper.insert(bill);
        return toVo(bill);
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
        return new BillVo(bill.getId(), bill.getSubscriptionId(), bill.getBillName(), bill.getAmount(), bill.getCurrency(), bill.getDueDate(), bill.getPaidDate(), bill.getPaymentMethodId(), bill.getStatus(), bill.getRemark());
    }
}
