package com.subtrack.payment;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.subtrack.common.exception.BusinessException;
import com.subtrack.common.exception.ErrorCode;
import com.subtrack.common.security.UserContext;
import com.subtrack.common.util.TimeUtil;
import com.subtrack.payment.dto.PaymentMethodSaveRequest;
import com.subtrack.payment.vo.PaymentMethodVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentMethodService {
    private final PaymentMethodMapper paymentMethodMapper;

    public List<PaymentMethodVo> list() {
        return paymentMethodMapper.selectList(new LambdaQueryWrapper<PaymentMethod>()
                .eq(PaymentMethod::getUserId, UserContext.userId())
                .eq(PaymentMethod::getDeleted, 0)
                .orderByDesc(PaymentMethod::getIsDefault)
                .orderByDesc(PaymentMethod::getCreatedAt))
            .stream().map(this::toVo).toList();
    }

    @Transactional
    public PaymentMethodVo create(PaymentMethodSaveRequest request) {
        PaymentMethod method = new PaymentMethod();
        apply(method, request);
        method.setUserId(UserContext.userId());
        method.setIsDefault(Boolean.TRUE.equals(request.defaultMethod()) ? 1 : 0);
        method.setCreatedAt(TimeUtil.now());
        method.setUpdatedAt(TimeUtil.now());
        method.setDeleted(0);
        if (method.getIsDefault() == 1) {
            clearDefault();
        }
        paymentMethodMapper.insert(method);
        return toVo(method);
    }

    @Transactional
    public PaymentMethodVo update(Long id, PaymentMethodSaveRequest request) {
        PaymentMethod method = owned(id);
        apply(method, request);
        if (Boolean.TRUE.equals(request.defaultMethod())) {
            clearDefault();
            method.setIsDefault(1);
        }
        method.setUpdatedAt(TimeUtil.now());
        paymentMethodMapper.updateById(method);
        return toVo(method);
    }

    @Transactional
    public void setDefault(Long id) {
        PaymentMethod method = owned(id);
        clearDefault();
        method.setIsDefault(1);
        method.setUpdatedAt(TimeUtil.now());
        paymentMethodMapper.updateById(method);
    }

    public void delete(Long id) {
        PaymentMethod method = owned(id);
        method.setDeleted(1);
        method.setUpdatedAt(TimeUtil.now());
        paymentMethodMapper.updateById(method);
    }

    public PaymentMethod owned(Long id) {
        PaymentMethod method = paymentMethodMapper.selectById(id);
        if (method == null || method.getDeleted() == 1 || !method.getUserId().equals(UserContext.userId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "Payment method not found");
        }
        return method;
    }

    private void clearDefault() {
        paymentMethodMapper.update(null, new LambdaUpdateWrapper<PaymentMethod>()
            .eq(PaymentMethod::getUserId, UserContext.userId())
            .eq(PaymentMethod::getDeleted, 0)
            .set(PaymentMethod::getIsDefault, 0)
            .set(PaymentMethod::getUpdatedAt, TimeUtil.now()));
    }

    private void apply(PaymentMethod method, PaymentMethodSaveRequest request) {
        method.setName(request.name());
        method.setType(request.type());
        method.setRemark(request.remark());
    }

    private PaymentMethodVo toVo(PaymentMethod method) {
        return new PaymentMethodVo(method.getId(), method.getName(), method.getType(), method.getIsDefault() == 1, method.getRemark());
    }
}
