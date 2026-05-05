package com.subtrack.bill;

import com.subtrack.bill.vo.BillVo;
import com.subtrack.bill.dto.OneTimeBillCreateRequest;
import com.subtrack.common.api.PageResponse;
import com.subtrack.common.security.CurrentUser;
import com.subtrack.common.security.UserContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest
@Sql(statements = {
    "DROP TABLE IF EXISTS bill_record",
    "DROP TABLE IF EXISTS subscription",
    "DROP TABLE IF EXISTS subscription_category",
    "CREATE TABLE subscription_category (id BIGINT PRIMARY KEY, user_id BIGINT NOT NULL, name VARCHAR(64) NOT NULL, icon VARCHAR(64) NOT NULL, color VARCHAR(32) NOT NULL, monthly_budget DECIMAL(12,2), sort_order INT NOT NULL, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL, deleted TINYINT NOT NULL)",
    "CREATE TABLE subscription (id BIGINT PRIMARY KEY, user_id BIGINT NOT NULL, name VARCHAR(100) NOT NULL, category_id BIGINT NOT NULL, amount DECIMAL(12,2) NOT NULL, currency VARCHAR(10) NOT NULL, cycle_type VARCHAR(32) NOT NULL, custom_days INT, start_date DATE NOT NULL, next_billing_date DATE NOT NULL, billing_day INT, payment_method_id BIGINT, auto_renew TINYINT NOT NULL, status VARCHAR(20) NOT NULL, remark VARCHAR(500), created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL, deleted TINYINT NOT NULL)",
    "CREATE TABLE bill_record (id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT NOT NULL, subscription_id BIGINT, bill_name VARCHAR(100) NOT NULL, amount DECIMAL(12,2) NOT NULL, currency VARCHAR(10) NOT NULL, due_date DATE NOT NULL, paid_date DATE, payment_method_id BIGINT, status VARCHAR(20) NOT NULL, remark VARCHAR(500), created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL, deleted TINYINT NOT NULL, UNIQUE KEY uk_bill_subscription_due (subscription_id, due_date, deleted))",
    "INSERT INTO subscription_category VALUES (1, 1, '云服务', 'cloud', '#1677ff', NULL, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)"
})
class BillServiceTests {
    @Autowired
    private BillService billService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void clearUser() {
        UserContext.clear();
    }

    @Test
    void pageDoesNotCreateMissingSubscriptionBillForRequestedMonth() {
        UserContext.set(new CurrentUser(1L, "demo", "林然"));
        LocalDate dueDate = LocalDate.now().plusDays(2);
        insertSubscription(100L, "云服务器", dueDate);

        PageResponse<BillVo> page = billService.page(YearMonth.from(dueDate).toString(), "PENDING", null, 1, 20);

        assertThat(jdbcTemplate.queryForObject("select count(*) from subscription", Long.class)).isEqualTo(1);
        assertThat(jdbcTemplate.queryForObject("select count(*) from bill_record", Long.class)).isZero();
        assertThat(page.total()).isZero();
        assertThat(page.records()).isEmpty();
    }

    @Test
    void pendingTabIncludesOverdueUnpaidBills() {
        UserContext.set(new CurrentUser(1L, "demo", "林然"));
        LocalDate dueDate = LocalDate.now().minusDays(1);
        insertSubscription(101L, "过期会员", dueDate);
        insertPendingBill(101L, "过期会员", dueDate);

        PageResponse<BillVo> page = billService.page(YearMonth.from(dueDate).toString(), "PENDING", null, 1, 20);

        assertThat(jdbcTemplate.queryForObject("select count(*) from subscription", Long.class)).isEqualTo(1);
        assertThat(jdbcTemplate.queryForObject("select count(*) from bill_record", Long.class)).isEqualTo(1);
        assertThat(page.total()).isEqualTo(1);
        assertThat(page.records()).singleElement()
            .satisfies(bill -> assertThat(bill.status()).isEqualTo("OVERDUE"));
    }

    @Test
    void createOneTimeBillDefaultsToPaidExpenseRecord() {
        UserContext.set(new CurrentUser(1L, "demo", "林然"));
        LocalDate paidDate = LocalDate.now();

        BillVo bill = billService.createOneTime(new OneTimeBillCreateRequest(
            "电费",
            new BigDecimal("186.45"),
            "CNY",
            paidDate,
            paidDate,
            null,
            null,
            "已缴纳"
        ));

        assertThat(bill.status()).isEqualTo("PAID");
        assertThat(bill.dueDate()).isEqualTo(paidDate);
        assertThat(bill.paidDate()).isEqualTo(paidDate);
    }

    @Test
    void createOneTimeBillCanStillCreatePendingReminderBill() {
        UserContext.set(new CurrentUser(1L, "demo", "林然"));
        LocalDate dueDate = LocalDate.now().plusDays(3);

        BillVo bill = billService.createOneTime(new OneTimeBillCreateRequest(
            "下月宽带费",
            new BigDecimal("169.00"),
            "CNY",
            dueDate,
            null,
            null,
            "PENDING",
            "提前记录"
        ));

        assertThat(bill.status()).isEqualTo("PENDING");
        assertThat(bill.dueDate()).isEqualTo(dueDate);
        assertThat(bill.paidDate()).isNull();
    }

    private void insertSubscription(Long id, String name, LocalDate dueDate) {
        jdbcTemplate.update("""
            INSERT INTO subscription
            (id, user_id, name, category_id, amount, currency, cycle_type, start_date, next_billing_date, billing_day, auto_renew, status, created_at, updated_at, deleted)
            VALUES (?, 1, ?, 1, ?, 'CNY', 'MONTHLY', ?, ?, ?, 1, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)
            """, id, name, new BigDecimal("88.00"), dueDate.minusMonths(1), dueDate, dueDate.getDayOfMonth());
    }

    private void insertPendingBill(Long subscriptionId, String name, LocalDate dueDate) {
        jdbcTemplate.update("""
            INSERT INTO bill_record
            (user_id, subscription_id, bill_name, amount, currency, due_date, status, created_at, updated_at, deleted)
            VALUES (1, ?, ?, ?, 'CNY', ?, 'PENDING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)
            """, subscriptionId, name, new BigDecimal("88.00"), dueDate);
    }
}
