package com.subtrack.statistics;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.subtrack.bill.BillMapper;
import com.subtrack.bill.BillRecord;
import com.subtrack.bill.BillService;
import com.subtrack.bill.enums.BillStatus;
import com.subtrack.bill.vo.BillVo;
import com.subtrack.budget.Budget;
import com.subtrack.budget.BudgetService;
import com.subtrack.category.CategoryMapper;
import com.subtrack.common.security.UserContext;
import com.subtrack.statistics.vo.*;
import com.subtrack.subscription.Subscription;
import com.subtrack.subscription.SubscriptionMapper;
import com.subtrack.subscription.enums.CycleType;
import com.subtrack.subscription.enums.SubscriptionStatus;
import com.subtrack.subscription.vo.SubscriptionVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsService {
    private final BillMapper billMapper;
    private final SubscriptionMapper subscriptionMapper;
    private final CategoryMapper categoryMapper;
    private final BudgetService budgetService;
    private final BillService billService;

    public DashboardVo dashboard(String month) {
        YearMonth ym = month == null ? YearMonth.now() : YearMonth.parse(month);
        List<BillRecord> bills = billsInRange(ym.atDay(1), ym.plusMonths(1).atDay(1));
        BigDecimal expected = sum(bills.stream().filter(b -> !BillStatus.CANCELLED.name().equals(b.getStatus())).toList());
        BigDecimal paid = sum(bills.stream().filter(b -> BillStatus.PAID.name().equals(b.getStatus())).toList());
        long pending = bills.stream()
            .filter(b -> BillStatus.PENDING.name().equals(b.getStatus()) || BillStatus.OVERDUE.name().equals(b.getStatus()))
            .count();
        List<Subscription> upcomingAll = subscriptionMapper.selectList(new LambdaQueryWrapper<Subscription>()
            .eq(Subscription::getUserId, UserContext.userId())
            .eq(Subscription::getDeleted, 0)
            .eq(Subscription::getStatus, SubscriptionStatus.ACTIVE.name())
            .between(Subscription::getNextBillingDate, LocalDate.now(), LocalDate.now().plusDays(7))
            .orderByAsc(Subscription::getNextBillingDate))
            .stream()
            .filter(subscription -> !hasPaidCurrentBill(subscription))
            .toList();
        List<Subscription> upcoming = upcomingAll.stream().limit(3).toList();
        List<BillVo> recent = billMapper.selectList(new LambdaQueryWrapper<BillRecord>()
                .eq(BillRecord::getUserId, UserContext.userId())
                .eq(BillRecord::getDeleted, 0)
                .orderByDesc(BillRecord::getCreatedAt)
                .last("limit 4"))
            .stream().map(billService::toVo).toList();
        BigDecimal monthlyBudget = monthlyBudget(ym);
        return new DashboardVo(expected, paid, pending, (long) upcomingAll.size(), monthlyBudget, budgetUsage(paid, monthlyBudget), upcoming.stream().map(this::subVo).toList(), recent);
    }

    public StatisticsOverviewVo overview(String month) {
        YearMonth ym = month == null ? YearMonth.now() : YearMonth.parse(month);
        BigDecimal monthly = sum(billsInRange(ym.atDay(1), ym.plusMonths(1).atDay(1)));
        BigDecimal annual = sum(billsInRange(LocalDate.of(ym.getYear(), 1, 1), LocalDate.of(ym.getYear() + 1, 1, 1)).stream()
            .filter(b -> BillStatus.PAID.name().equals(b.getStatus())).toList());
        return new StatisticsOverviewVo(monthly, annual, budgetUsage(monthly, monthlyBudget(ym)));
    }

    public List<CategoryShareVo> categoryShare(String month) {
        YearMonth ym = month == null ? YearMonth.now() : YearMonth.parse(month);
        List<BillRecord> bills = billsInRange(ym.atDay(1), ym.plusMonths(1).atDay(1));
        BigDecimal total = sum(bills);
        Set<Long> subscriptionIds = bills.stream()
            .map(BillRecord::getSubscriptionId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        Map<Long, Subscription> subscriptions = subscriptionIds.isEmpty() ? Map.of() :
            subscriptionMapper.selectBatchIds(subscriptionIds).stream()
                .collect(Collectors.toMap(Subscription::getId, Function.identity()));
        Set<Long> categoryIds = subscriptions.values().stream()
            .map(Subscription::getCategoryId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        Map<Long, String> categoryNames = categoryIds.isEmpty() ? Map.of() :
            categoryMapper.selectBatchIds(categoryIds).stream()
                .collect(Collectors.toMap(c -> c.getId(), c -> c.getName()));
        return bills.stream()
            .collect(Collectors.groupingBy(b -> {
                Subscription subscription = subscriptions.get(b.getSubscriptionId());
                return subscription == null ? 0L : subscription.getCategoryId();
            }, Collectors.reducing(BigDecimal.ZERO, BillRecord::getAmount, BigDecimal::add)))
            .entrySet().stream()
            .map(e -> new CategoryShareVo(e.getKey() == 0L ? null : e.getKey(), categoryNames.getOrDefault(e.getKey(), "固定账单"), e.getValue(), percent(e.getValue(), total)))
            .sorted(Comparator.comparing(CategoryShareVo::amount).reversed())
            .toList();
    }

    public List<MonthlyTrendVo> monthlyTrend() {
        YearMonth end = YearMonth.now();
        List<MonthlyTrendVo> list = new ArrayList<>();
        for (int i = 11; i >= 0; i--) {
            YearMonth ym = end.minusMonths(i);
            list.add(new MonthlyTrendVo(ym.toString(), sum(billsInRange(ym.atDay(1), ym.plusMonths(1).atDay(1)))));
        }
        return list;
    }

    public List<TopSpendingVo> topSpending(String month) {
        YearMonth ym = month == null ? YearMonth.now() : YearMonth.parse(month);
        List<BillRecord> bills = billsInRange(ym.atDay(1), ym.plusMonths(1).atDay(1));
        BigDecimal total = sum(bills);
        return bills.stream()
            .collect(java.util.stream.Collectors.groupingBy(BillRecord::getBillName, java.util.stream.Collectors.reducing(BigDecimal.ZERO, BillRecord::getAmount, BigDecimal::add)))
            .entrySet().stream()
            .map(e -> new TopSpendingVo(null, e.getKey(), e.getValue(), percent(e.getValue(), total)))
            .sorted(Comparator.comparing(TopSpendingVo::amount).reversed())
            .limit(5)
            .toList();
    }

    public SubscriptionMonthlyCostVo subscriptionMonthlyCost() {
        List<SubscriptionMonthlyCostVo.Item> allItems = subscriptionMapper.selectList(new LambdaQueryWrapper<Subscription>()
                .eq(Subscription::getUserId, UserContext.userId())
                .eq(Subscription::getDeleted, 0)
                .eq(Subscription::getStatus, SubscriptionStatus.ACTIVE.name()))
            .stream()
            .map(this::monthlyCostItem)
            .filter(Objects::nonNull)
            .sorted(Comparator
                .comparing(SubscriptionMonthlyCostVo.Item::monthlyAmount).reversed()
                .thenComparing(SubscriptionMonthlyCostVo.Item::subscriptionId))
            .toList();
        BigDecimal monthlyTotal = allItems.stream()
            .map(SubscriptionMonthlyCostVo.Item::monthlyAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);
        BigDecimal annualTotal = monthlyTotal.multiply(BigDecimal.valueOf(12)).setScale(2, RoundingMode.HALF_UP);
        return new SubscriptionMonthlyCostVo(monthlyTotal, annualTotal, (long) allItems.size(), allItems.stream().limit(5).toList());
    }

    private List<BillRecord> billsInRange(LocalDate start, LocalDate end) {
        return billMapper.selectList(new LambdaQueryWrapper<BillRecord>()
            .eq(BillRecord::getUserId, UserContext.userId())
            .eq(BillRecord::getDeleted, 0)
            .ge(BillRecord::getDueDate, start)
            .lt(BillRecord::getDueDate, end)
            .ne(BillRecord::getStatus, BillStatus.CANCELLED.name()));
    }

    private BigDecimal sum(List<BillRecord> bills) {
        return bills.stream().map(BillRecord::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal monthlyBudget(YearMonth ym) {
        Budget budget = budgetService.currentBudget(ym.toString());
        if (budget == null || budget.getEnabled() == 0) return BigDecimal.ZERO;
        return budget.getAmount();
    }

    private BigDecimal budgetUsage(BigDecimal paid, BigDecimal budgetAmount) {
        if (budgetAmount.compareTo(BigDecimal.ZERO) <= 0) return BigDecimal.ZERO;
        return paid.multiply(BigDecimal.valueOf(100)).divide(budgetAmount, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal percent(BigDecimal amount, BigDecimal total) {
        if (total.compareTo(BigDecimal.ZERO) <= 0) return BigDecimal.ZERO;
        return amount.multiply(BigDecimal.valueOf(100)).divide(total, 2, RoundingMode.HALF_UP);
    }

    private boolean hasPaidCurrentBill(Subscription subscription) {
        return billMapper.selectCount(new LambdaQueryWrapper<BillRecord>()
            .eq(BillRecord::getUserId, UserContext.userId())
            .eq(BillRecord::getDeleted, 0)
            .eq(BillRecord::getSubscriptionId, subscription.getId())
            .eq(BillRecord::getDueDate, subscription.getNextBillingDate())
            .eq(BillRecord::getStatus, BillStatus.PAID.name())) > 0;
    }

    private SubscriptionMonthlyCostVo.Item monthlyCostItem(Subscription subscription) {
        BigDecimal monthlyAmount = monthlyAmount(subscription);
        if (monthlyAmount == null) return null;
        return new SubscriptionMonthlyCostVo.Item(
            subscription.getId(),
            subscription.getName(),
            subscription.getCategoryId(),
            subscription.getAmount(),
            subscription.getCycleType(),
            monthlyAmount,
            subscription.getNextBillingDate()
        );
    }

    private BigDecimal monthlyAmount(Subscription subscription) {
        CycleType cycleType = CycleType.valueOf(subscription.getCycleType());
        return switch (cycleType) {
            case MONTHLY -> subscription.getAmount();
            case QUARTERLY -> subscription.getAmount().divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);
            case HALF_YEARLY -> subscription.getAmount().divide(BigDecimal.valueOf(6), 2, RoundingMode.HALF_UP);
            case YEARLY -> subscription.getAmount().divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
            case CUSTOM_DAYS -> {
                Integer customDays = subscription.getCustomDays();
                if (customDays == null || customDays <= 0) yield null;
                yield subscription.getAmount().multiply(BigDecimal.valueOf(30)).divide(BigDecimal.valueOf(customDays), 2, RoundingMode.HALF_UP);
            }
            case ONCE -> null;
        };
    }

    private SubscriptionVo subVo(Subscription s) {
        return new SubscriptionVo(s.getId(), s.getName(), s.getCategoryId(), s.getAmount(), s.getCurrency(), s.getCycleType(), s.getNextBillingDate(), s.getBillingDay(), s.getPaymentMethodId(), s.getAutoRenew() == 1, s.getStatus(), s.getRemark(), BigDecimal.ZERO);
    }
}
