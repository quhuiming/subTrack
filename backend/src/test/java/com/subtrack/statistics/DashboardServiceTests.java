package com.subtrack.statistics;

import com.subtrack.common.security.CurrentUser;
import com.subtrack.common.security.UserContext;
import com.subtrack.statistics.vo.DashboardVo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest
@Sql(statements = {
    "DROP TABLE IF EXISTS bill_record",
    "DROP TABLE IF EXISTS subscription",
    "DROP TABLE IF EXISTS budget",
    "CREATE TABLE subscription (id BIGINT PRIMARY KEY, user_id BIGINT NOT NULL, name VARCHAR(100) NOT NULL, category_id BIGINT NOT NULL, amount DECIMAL(12,2) NOT NULL, currency VARCHAR(10) NOT NULL, cycle_type VARCHAR(32) NOT NULL, custom_days INT, start_date DATE NOT NULL, next_billing_date DATE NOT NULL, billing_day INT, payment_method_id BIGINT, auto_renew TINYINT NOT NULL, status VARCHAR(20) NOT NULL, remark VARCHAR(500), created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL, deleted TINYINT NOT NULL)",
    "CREATE TABLE bill_record (id BIGINT PRIMARY KEY, user_id BIGINT NOT NULL, subscription_id BIGINT, bill_name VARCHAR(100) NOT NULL, amount DECIMAL(12,2) NOT NULL, currency VARCHAR(10) NOT NULL, due_date DATE NOT NULL, paid_date DATE, payment_method_id BIGINT, status VARCHAR(20) NOT NULL, remark VARCHAR(500), created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL, deleted TINYINT NOT NULL)",
    "CREATE TABLE budget (id BIGINT PRIMARY KEY, user_id BIGINT NOT NULL, budget_type VARCHAR(32) NOT NULL, category_id BIGINT, amount DECIMAL(12,2) NOT NULL, period VARCHAR(20) NOT NULL, start_date DATE NOT NULL, end_date DATE NOT NULL, enabled TINYINT NOT NULL, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL, deleted TINYINT NOT NULL)"
})
class DashboardServiceTests {
    @Autowired
    private StatisticsService statisticsService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void clearUser() {
        UserContext.clear();
    }

    @Test
    void dashboardExcludesUpcomingSubscriptionWhenCurrentBillIsAlreadyPaid() {
        UserContext.set(new CurrentUser(1L, "demo", "林然"));
        LocalDate dueDate = LocalDate.now().plusDays(2);
        insertSubscription(100L, "房租", dueDate);
        insertPaidBill(1000L, 100L, "房租", dueDate);

        DashboardVo dashboard = statisticsService.dashboard(dueDate.toString().substring(0, 7));

        assertThat(dashboard.upcomingSubscriptionCount()).isZero();
        assertThat(dashboard.upcomingSubscriptions()).isEmpty();
    }

    private void insertSubscription(Long id, String name, LocalDate dueDate) {
        jdbcTemplate.update("""
            INSERT INTO subscription
            (id, user_id, name, category_id, amount, currency, cycle_type, start_date, next_billing_date, billing_day, auto_renew, status, created_at, updated_at, deleted)
            VALUES (?, 1, ?, 1, ?, 'CNY', 'MONTHLY', ?, ?, ?, 1, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)
            """, id, name, new BigDecimal("1600.00"), dueDate.minusMonths(1), dueDate, dueDate.getDayOfMonth());
    }

    private void insertPaidBill(Long id, Long subscriptionId, String name, LocalDate dueDate) {
        jdbcTemplate.update("""
            INSERT INTO bill_record
            (id, user_id, subscription_id, bill_name, amount, currency, due_date, paid_date, status, created_at, updated_at, deleted)
            VALUES (?, 1, ?, ?, ?, 'CNY', ?, ?, 'PAID', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)
            """, id, subscriptionId, name, new BigDecimal("1600.00"), dueDate, LocalDate.now());
    }
}
