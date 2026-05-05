package com.subtrack.category;

import com.subtrack.category.dto.CategorySaveRequest;
import com.subtrack.category.vo.CategoryVo;
import com.subtrack.common.security.CurrentUser;
import com.subtrack.common.security.UserContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest
@Sql(statements = {
    "DROP TABLE IF EXISTS subscription_category",
    "CREATE TABLE subscription_category (id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT NOT NULL, name VARCHAR(64) NOT NULL, icon VARCHAR(64) NOT NULL, color VARCHAR(32) NOT NULL, monthly_budget DECIMAL(12,2), sort_order INT NOT NULL, created_at TIMESTAMP NOT NULL, updated_at TIMESTAMP NOT NULL, deleted TINYINT NOT NULL)"
})
class CategoryServiceTests {
    @Autowired
    private CategoryService categoryService;

    @AfterEach
    void clearUser() {
        UserContext.clear();
    }

    @Test
    void createDefaultsMediaIconFromCategoryNameWhenIconIsBlank() {
        UserContext.set(new CurrentUser(1L, "demo", "林然"));

        CategoryVo category = categoryService.create(new CategorySaveRequest("影音娱乐", "", "#7047eb", BigDecimal.ZERO, 1));

        assertThat(category.icon()).isEqualTo("media");
        assertThat(category.color()).isEqualTo("#7047eb");
    }

    @Test
    void createDefaultsCloudIconFromCategoryNameWhenIconIsNull() {
        UserContext.set(new CurrentUser(1L, "demo", "林然"));

        CategoryVo category = categoryService.create(new CategorySaveRequest("云资源", null, "#1677ff", BigDecimal.ZERO, 1));

        assertThat(category.icon()).isEqualTo("cloud");
    }
}
