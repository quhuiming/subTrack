package com.subtrack.budget;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.subtrack.budget.dto.BudgetSaveRequest;
import com.subtrack.budget.vo.BudgetVo;
import com.subtrack.common.security.UserContext;
import com.subtrack.common.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

@Service
@RequiredArgsConstructor
public class BudgetService {
    private final BudgetMapper budgetMapper;

    public BudgetVo current() {
        YearMonth month = YearMonth.now();
        Budget budget = currentBudget(month.toString());
        if (budget == null) {
            return new BudgetVo(null, BigDecimal.ZERO, month.toString(), null, false, month.atDay(1), month.atEndOfMonth());
        }
        return toVo(budget);
    }

    public BudgetVo save(BudgetSaveRequest request) {
        String period = request.period() == null ? YearMonth.now().toString() : request.period();
        Budget budget = currentBudget(period);
        boolean create = budget == null;
        if (create) {
            budget = new Budget();
            budget.setUserId(UserContext.userId());
            budget.setBudgetType("MONTHLY_TOTAL");
            budget.setPeriod(period);
            budget.setCreatedAt(TimeUtil.now());
            budget.setDeleted(0);
        }
        YearMonth ym = YearMonth.parse(period);
        budget.setAmount(request.amount());
        budget.setCategoryId(request.categoryId());
        budget.setEnabled(Boolean.FALSE.equals(request.enabled()) ? 0 : 1);
        budget.setStartDate(request.startDate() == null ? ym.atDay(1) : request.startDate());
        budget.setEndDate(request.endDate() == null ? ym.atEndOfMonth() : request.endDate());
        budget.setUpdatedAt(TimeUtil.now());
        if (create) budgetMapper.insert(budget); else budgetMapper.updateById(budget);
        return toVo(budget);
    }

    public Budget currentBudget(String period) {
        return budgetMapper.selectOne(new LambdaQueryWrapper<Budget>()
            .eq(Budget::getUserId, UserContext.userId())
            .eq(Budget::getBudgetType, "MONTHLY_TOTAL")
            .eq(Budget::getPeriod, period)
            .eq(Budget::getDeleted, 0)
            .last("limit 1"));
    }

    private BudgetVo toVo(Budget b) {
        return new BudgetVo(b.getId(), b.getAmount(), b.getPeriod(), b.getCategoryId(), b.getEnabled() == 1, b.getStartDate(), b.getEndDate());
    }
}
