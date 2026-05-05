package com.subtrack.statistics;

import com.subtrack.common.security.CurrentUser;
import com.subtrack.common.security.UserContext;
import com.subtrack.statistics.vo.CategoryShareVo;
import com.subtrack.statistics.vo.SubscriptionMonthlyCostVo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest
@Sql(statements = {
    "DROP TABLE IF EXISTS bill_record",
    "DROP TABLE IF EXISTS subscription",
    "DROP TABLE IF EXISTS subscription_category",
    "DROP TABLE IF EXISTS budget",
    "CREATE TABLE subscription_category (id BIGINT PRIMARY KEY, user_id BIGINT NOT NULL, name VARCHAR(64) NOT NULL, icon VARCHAR(64) NOT NULL, color VARCHAR(32) NOT NULL, monthly_budget DECIMAL(12,2), sort_order INT NOT NULL, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL, deleted TINYINT NOT NULL)",
    "CREATE TABLE subscription (id BIGINT PRIMARY KEY, user_id BIGINT NOT NULL, name VARCHAR(100) NOT NULL, category_id BIGINT NOT NULL, amount DECIMAL(12,2) NOT NULL, currency VARCHAR(10) NOT NULL, cycle_type VARCHAR(32) NOT NULL, custom_days INT, start_date DATE NOT NULL, next_billing_date DATE NOT NULL, billing_day INT, payment_method_id BIGINT, auto_renew TINYINT NOT NULL, status VARCHAR(20) NOT NULL, remark VARCHAR(500), created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL, deleted TINYINT NOT NULL)",
    "CREATE TABLE bill_record (id BIGINT PRIMARY KEY, user_id BIGINT NOT NULL, subscription_id BIGINT, bill_name VARCHAR(100) NOT NULL, amount DECIMAL(12,2) NOT NULL, currency VARCHAR(10) NOT NULL, due_date DATE NOT NULL, paid_date DATE, payment_method_id BIGINT, status VARCHAR(20) NOT NULL, remark VARCHAR(500), created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL, deleted TINYINT NOT NULL)",
    "CREATE TABLE budget (id BIGINT PRIMARY KEY, user_id BIGINT NOT NULL, budget_type VARCHAR(32) NOT NULL, category_id BIGINT, amount DECIMAL(12,2) NOT NULL, period VARCHAR(20) NOT NULL, start_date DATE NOT NULL, end_date DATE NOT NULL, enabled TINYINT NOT NULL, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL, deleted TINYINT NOT NULL)",
    "INSERT INTO subscription_category VALUES (10, 1, '云服务', 'cloud', '#1677ff', NULL, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)",
    "INSERT INTO subscription_category VALUES (11, 1, '影音会员', 'play', '#7047eb', NULL, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)",
    "INSERT INTO subscription VALUES (100, 1, '云服务器', 10, 120.00, 'CNY', 'MONTHLY', NULL, DATE '2026-01-01', DATE '2026-02-01', 1, NULL, 1, 'ACTIVE', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)",
    "INSERT INTO subscription VALUES (101, 1, '网盘会员', 10, 30.00, 'CNY', 'MONTHLY', NULL, DATE '2026-01-01', DATE '2026-02-01', 1, NULL, 1, 'ACTIVE', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)",
    "INSERT INTO subscription VALUES (102, 1, '视频会员', 11, 50.00, 'CNY', 'MONTHLY', NULL, DATE '2026-01-01', DATE '2026-02-01', 1, NULL, 1, 'ACTIVE', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)",
    "INSERT INTO subscription VALUES (103, 1, '设计工具', 10, 300.00, 'CNY', 'QUARTERLY', NULL, DATE '2026-01-01', DATE '2026-03-01', 1, NULL, 1, 'ACTIVE', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)",
    "INSERT INTO subscription VALUES (104, 1, '开发套件', 10, 600.00, 'CNY', 'HALF_YEARLY', NULL, DATE '2026-01-01', DATE '2026-06-01', 1, NULL, 1, 'ACTIVE', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)",
    "INSERT INTO subscription VALUES (105, 1, '域名服务', 10, 1200.00, 'CNY', 'YEARLY', NULL, DATE '2026-01-01', DATE '2027-01-01', 1, NULL, 1, 'ACTIVE', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)",
    "INSERT INTO subscription VALUES (106, 1, '训练平台', 10, 90.00, 'CNY', 'CUSTOM_DAYS', 45, DATE '2026-01-01', DATE '2026-02-15', 1, NULL, 1, 'ACTIVE', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)",
    "INSERT INTO subscription VALUES (107, 1, '一次性软件', 10, 999.00, 'CNY', 'ONCE', NULL, DATE '2026-01-01', DATE '2026-01-01', 1, NULL, 1, 'ACTIVE', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)",
    "INSERT INTO subscription VALUES (108, 1, '暂停会员', 10, 999.00, 'CNY', 'MONTHLY', NULL, DATE '2026-01-01', DATE '2026-02-01', 1, NULL, 1, 'PAUSED', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)",
    "INSERT INTO subscription VALUES (109, 1, '取消会员', 10, 999.00, 'CNY', 'MONTHLY', NULL, DATE '2026-01-01', DATE '2026-02-01', 1, NULL, 1, 'CANCELLED', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)",
    "INSERT INTO subscription VALUES (110, 2, '其他用户订阅', 10, 999.00, 'CNY', 'MONTHLY', NULL, DATE '2026-01-01', DATE '2026-02-01', 1, NULL, 1, 'ACTIVE', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)",
    "INSERT INTO bill_record VALUES (1000, 1, 100, '云服务器', 120.00, 'CNY', DATE '2026-01-05', NULL, NULL, 'PAID', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)",
    "INSERT INTO bill_record VALUES (1001, 1, 101, '网盘会员', 30.00, 'CNY', DATE '2026-01-06', NULL, NULL, 'PENDING', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)",
    "INSERT INTO bill_record VALUES (1002, 1, 102, '视频会员', 50.00, 'CNY', DATE '2026-01-07', NULL, NULL, 'PAID', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)"
})
class StatisticsServiceTests {
    @Autowired
    private StatisticsService statisticsService;

    @AfterEach
    void clearUser() {
        UserContext.clear();
    }

    @Test
    void categoryShareGroupsBillsBySubscriptionCategory() {
        UserContext.set(new CurrentUser(1L, "demo", "林然"));

        List<CategoryShareVo> shares = statisticsService.categoryShare("2026-01");

        assertThat(shares).extracting(CategoryShareVo::categoryName)
            .containsExactly("云服务", "影音会员");
        assertThat(shares.get(0).categoryId()).isEqualTo(10L);
        assertThat(shares.get(0).amount()).isEqualByComparingTo(new BigDecimal("150.00"));
        assertThat(shares.get(0).percentage()).isEqualByComparingTo(new BigDecimal("75.00"));
    }

    @Test
    void subscriptionMonthlyCostSummarizesActiveRecurringSubscriptions() {
        UserContext.set(new CurrentUser(1L, "demo", "林然"));

        SubscriptionMonthlyCostVo cost = statisticsService.subscriptionMonthlyCost();

        assertThat(cost.monthlyTotal()).isEqualByComparingTo(new BigDecimal("560.00"));
        assertThat(cost.annualTotal()).isEqualByComparingTo(new BigDecimal("6720.00"));
        assertThat(cost.subscriptionCount()).isEqualTo(7);
        assertThat(cost.items()).hasSize(5);
        assertThat(cost.items()).extracting(SubscriptionMonthlyCostVo.Item::name)
            .containsExactly("云服务器", "设计工具", "开发套件", "域名服务", "训练平台");
        assertThat(cost.items()).extracting(SubscriptionMonthlyCostVo.Item::monthlyAmount)
            .containsExactly(
                new BigDecimal("120.00"),
                new BigDecimal("100.00"),
                new BigDecimal("100.00"),
                new BigDecimal("100.00"),
                new BigDecimal("60.00")
            );
    }

    @Test
    void subscriptionMonthlyCostReturnsEmptySummaryWhenUserHasNoActiveRecurringSubscriptions() {
        UserContext.set(new CurrentUser(3L, "empty", "空用户"));

        SubscriptionMonthlyCostVo cost = statisticsService.subscriptionMonthlyCost();

        assertThat(cost.monthlyTotal()).isEqualByComparingTo(new BigDecimal("0.00"));
        assertThat(cost.annualTotal()).isEqualByComparingTo(new BigDecimal("0.00"));
        assertThat(cost.subscriptionCount()).isZero();
        assertThat(cost.items()).isEmpty();
    }
}
