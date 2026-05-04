package com.subtrack.bill;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.subtrack.common.security.CurrentUser;
import com.subtrack.config.JwtTokenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@Sql(statements = {
    "DROP TABLE IF EXISTS bill_record",
    "DROP TABLE IF EXISTS subscription",
    "DROP TABLE IF EXISTS subscription_category",
    "CREATE TABLE subscription_category (id BIGINT PRIMARY KEY, user_id BIGINT NOT NULL, name VARCHAR(64) NOT NULL, icon VARCHAR(64) NOT NULL, color VARCHAR(32) NOT NULL, monthly_budget DECIMAL(12,2), sort_order INT NOT NULL, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL, deleted TINYINT NOT NULL)",
    "CREATE TABLE subscription (id BIGINT PRIMARY KEY, user_id BIGINT NOT NULL, name VARCHAR(100) NOT NULL, category_id BIGINT NOT NULL, amount DECIMAL(12,2) NOT NULL, currency VARCHAR(10) NOT NULL, cycle_type VARCHAR(32) NOT NULL, custom_days INT, start_date DATE NOT NULL, next_billing_date DATE NOT NULL, billing_day INT, payment_method_id BIGINT, auto_renew TINYINT NOT NULL, status VARCHAR(20) NOT NULL, remark VARCHAR(500), created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL, deleted TINYINT NOT NULL)",
    "CREATE TABLE bill_record (id BIGINT PRIMARY KEY, user_id BIGINT NOT NULL, subscription_id BIGINT, bill_name VARCHAR(100) NOT NULL, amount DECIMAL(12,2) NOT NULL, currency VARCHAR(10) NOT NULL, due_date DATE NOT NULL, paid_date DATE, payment_method_id BIGINT, status VARCHAR(20) NOT NULL, remark VARCHAR(500), created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL, deleted TINYINT NOT NULL)"
})
class BillControllerSerializationTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void billIdsAreSerializedAsStringsToAvoidJavascriptPrecisionLoss() throws Exception {
        long id = 2051232549691191297L;
        jdbcTemplate.update("""
            INSERT INTO bill_record
            (id, user_id, subscription_id, bill_name, amount, currency, due_date, status, created_at, updated_at, deleted)
            VALUES (?, 1, NULL, '房租', ?, 'CNY', ?, 'PENDING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0)
            """, id, new BigDecimal("1600.00"), LocalDate.now());
        String token = jwtTokenService.createToken(new CurrentUser(1L, "demo", "林然"));

        String response = mockMvc.perform(get("/bills")
                .header("Authorization", "Bearer " + token)
                .param("month", LocalDate.now().toString().substring(0, 7))
                .param("status", "PENDING"))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();

        JsonNode bill = objectMapper.readTree(response).path("data").path("records").get(0);
        assertThat(bill.path("id").isTextual()).isTrue();
        assertThat(bill.path("id").asText()).isEqualTo(String.valueOf(id));
    }
}
