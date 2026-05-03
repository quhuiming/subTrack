# SubTrack MVP Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 构建 SubTrack 的 App / 微信小程序前端与 Spring Boot 后端完整 MVP 闭环：添加订阅 -> 生成账单 -> 到期提醒 -> 标记支付 -> 首页和统计更新。

**Architecture:** 使用 `backend/` 与 `frontend/` 双工程结构。后端是 Spring Boot 3 单体应用，按 controller/service/mapper/entity/dto/vo/enums/common/config 分层；前端是 uni-app + Vue 3 + TypeScript 应用，按 pages/api/store/components/styles 分层。

**Tech Stack:** Java 17, Spring Boot 3, Spring Security, JWT, MyBatis-Plus, MySQL 8, Redis, Spring Scheduler, JUnit 5, Testcontainers, uni-app, Vue 3, TypeScript, Pinia, uCharts.

---

## 0. 执行约定

- 当前目录：`D:\subtrack`
- 计划文件：`D:\subtrack\docs\superpowers\plans\2026-05-04-subtrack-mvp-implementation.md`
- 设计文档：`D:\subtrack\docs\superpowers\specs\2026-05-04-subtrack-mvp-design.md`
- 中文设计文档：`D:\subtrack\SubTrack_MVP设计方案_中文.md`
- 不在本计划执行阶段写业务代码。实施本计划时，按任务顺序逐项完成。
- 每个任务完成后运行该任务列出的验证命令。
- 每个任务通过后提交一次 git commit。
- 如果执行时目录还不是 git 仓库，先执行 Task 1 的 git 初始化步骤。

## 1. 文件结构总览

实施后项目结构如下：

```text
D:\subtrack
├── backend
│   ├── pom.xml
│   ├── src\main\java\com\subtrack
│   │   ├── SubTrackApplication.java
│   │   ├── auth
│   │   ├── bill
│   │   ├── budget
│   │   ├── category
│   │   ├── common
│   │   ├── config
│   │   ├── notification
│   │   ├── payment
│   │   ├── scheduler
│   │   ├── statistics
│   │   ├── subscription
│   │   └── user
│   ├── src\main\resources
│   │   ├── application.yml
│   │   ├── db\migration
│   │   └── mapper
│   └── src\test\java\com\subtrack
├── frontend
│   ├── package.json
│   ├── src
│   │   ├── App.vue
│   │   ├── main.ts
│   │   ├── manifest.json
│   │   ├── pages.json
│   │   ├── api
│   │   ├── components
│   │   ├── pages
│   │   ├── static
│   │   ├── store
│   │   ├── styles
│   │   └── types
│   └── tests
├── docs
│   ├── api
│   ├── database
│   ├── test
│   └── superpowers
└── README.md
```

后端模块职责：

- `common`：统一响应、异常、错误码、分页、用户上下文、审计字段。
- `config`：安全、JWT、MyBatis-Plus、Redis、Scheduler、CORS 配置。
- `auth`：登录、退出、Token 签发和当前用户鉴权入口。
- `user`：用户资料、我的页摘要。
- `category`：分类 CRUD、排序、颜色、图标、分类预算。
- `payment`：支付方式 CRUD、默认支付方式唯一性。
- `subscription`：订阅 CRUD、状态流转、周期日期计算。
- `bill`：账单查询、详情、标记支付、取消、一次性账单。
- `scheduler`：周期账单生成、逾期刷新、提醒触发、预算预警触发。
- `notification`：通知列表、未读数、标记已读。
- `budget`：月度总预算与分类预算。
- `statistics`：首页和统计页数据集。

前端模块职责：

- `api`：请求封装和每个业务模块的 typed API。
- `store`：认证状态、用户资料、分类与支付方式字典。
- `components`：移动端卡片、筛选、状态、弹层、图表基础组件。
- `pages/login`：登录。
- `pages/home`：首页。
- `pages/subscription`：订阅列表、新增、编辑、详情。
- `pages/bill`：账单列表、详情、标记支付。
- `pages/statistics`：统计页。
- `pages/profile`：我的页。
- `pages/settings`：分类、支付方式、预算、提醒、通知中心。

---

## Phase 1: 项目骨架、文档与数据库

### Task 1: 初始化仓库与目录骨架

**Files:**
- Create: `D:\subtrack\.gitignore`
- Create: `D:\subtrack\README.md`
- Create: `D:\subtrack\backend\.gitkeep`
- Create: `D:\subtrack\frontend\.gitkeep`
- Create: `D:\subtrack\docs\api\.gitkeep`
- Create: `D:\subtrack\docs\database\.gitkeep`
- Create: `D:\subtrack\docs\test\.gitkeep`

- [ ] **Step 1: 初始化 git 仓库**

Run:

```powershell
git init
```

Expected:

```text
Initialized empty Git repository in D:/subtrack/.git/
```

- [ ] **Step 2: 写入根目录说明文件**

Create `D:\subtrack\README.md`:

```markdown
# SubTrack

SubTrack 是一个个人订阅与周期账单管理系统。

MVP 目标：

- App / 微信小程序前端：uni-app + Vue 3 + TypeScript。
- 后端：Spring Boot 3 + Java 17 + MyBatis-Plus。
- 数据库：MySQL 8。
- 核心闭环：添加订阅 -> 自动生成账单 -> 到期提醒 -> 标记支付 -> 首页和统计更新。

重要文档：

- 中文设计方案：`SubTrack_MVP设计方案_中文.md`
- Superpowers 设计文档：`docs/superpowers/specs/2026-05-04-subtrack-mvp-design.md`
- Superpowers 实施计划：`docs/superpowers/plans/2026-05-04-subtrack-mvp-implementation.md`
```

- [ ] **Step 3: 写入忽略规则**

Create `D:\subtrack\.gitignore`:

```gitignore
.idea/
.vscode/
*.iml

backend/target/
backend/.mvn/wrapper/maven-wrapper.jar

frontend/node_modules/
frontend/dist/
frontend/unpackage/
frontend/.hbuilderx/

*.log
.env
.env.*
!.env.example
```

- [ ] **Step 4: 创建空目录保留文件**

Run:

```powershell
New-Item -ItemType Directory -Force -Path backend,frontend,docs\api,docs\database,docs\test | Out-Null
New-Item -ItemType File -Force -Path backend\.gitkeep,frontend\.gitkeep,docs\api\.gitkeep,docs\database\.gitkeep,docs\test\.gitkeep | Out-Null
```

Expected:

```text
No output. The command exits with code 0.
```

- [ ] **Step 5: 验证目录**

Run:

```powershell
Get-ChildItem -Force
```

Expected includes:

```text
.git
.gitignore
README.md
backend
frontend
docs
prd
ui
```

- [ ] **Step 6: Commit**

```powershell
git add .gitignore README.md backend\.gitkeep frontend\.gitkeep docs\api\.gitkeep docs\database\.gitkeep docs\test\.gitkeep
git commit -m "chore: initialize repository structure"
```

Expected:

```text
[main ...] chore: initialize repository structure
```

### Task 2: 编写数据库设计与迁移脚本

**Files:**
- Create: `D:\subtrack\docs\database\schema.md`
- Create: `D:\subtrack\backend\src\main\resources\db\migration\V1__init_schema.sql`

- [ ] **Step 1: 写入数据库设计文档**

Create `D:\subtrack\docs\database\schema.md`:

```markdown
# SubTrack Database Schema

## 公共约定

- 主键：`BIGINT`，后端使用雪花 ID 或 MyBatis-Plus ID 生成策略。
- 金额：`DECIMAL(12,2)`。
- 日期：`DATE`。
- 时间：`DATETIME`。
- 软删除：`deleted TINYINT NOT NULL DEFAULT 0`。
- 所有业务表必须包含 `user_id`。

## 核心表

1. `sys_user`：用户账号。
2. `subscription_category`：订阅分类。
3. `payment_method`：支付方式。
4. `subscription`：订阅记录。
5. `bill_record`：账单记录。
6. `reminder_rule`：提醒规则。
7. `notification_record`：站内通知。
8. `budget`：预算。

## 幂等约束

- `bill_record` 使用唯一索引 `uk_bill_subscription_due(subscription_id, due_date, deleted)`。
- `notification_record` 使用唯一索引 `uk_notification_target_remind(user_id, target_type, target_id, type, remind_date, deleted)`。

## 用户隔离

每个业务查询必须在 SQL 或 QueryWrapper 中追加 `user_id = currentUserId`。
```

- [ ] **Step 2: 创建迁移脚本目录**

Run:

```powershell
New-Item -ItemType Directory -Force -Path backend\src\main\resources\db\migration | Out-Null
```

Expected:

```text
No output. The command exits with code 0.
```

- [ ] **Step 3: 写入 Flyway 初始化 SQL**

Create `D:\subtrack\backend\src\main\resources\db\migration\V1__init_schema.sql`:

```sql
CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY,
  username VARCHAR(64) NOT NULL,
  password VARCHAR(100) NOT NULL,
  nickname VARCHAR(64) NOT NULL,
  avatar VARCHAR(255) NULL,
  email VARCHAR(128) NULL,
  mobile VARCHAR(32) NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_sys_user_username (username, deleted)
);

CREATE TABLE subscription_category (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  name VARCHAR(64) NOT NULL,
  icon VARCHAR(64) NOT NULL,
  color VARCHAR(32) NOT NULL,
  monthly_budget DECIMAL(12,2) NULL,
  sort_order INT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_category_user (user_id, deleted)
);

CREATE TABLE payment_method (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  name VARCHAR(64) NOT NULL,
  type VARCHAR(32) NOT NULL,
  is_default TINYINT NOT NULL DEFAULT 0,
  remark VARCHAR(255) NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_payment_user (user_id, deleted)
);

CREATE TABLE subscription (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  name VARCHAR(100) NOT NULL,
  category_id BIGINT NOT NULL,
  amount DECIMAL(12,2) NOT NULL,
  currency VARCHAR(10) NOT NULL DEFAULT 'CNY',
  cycle_type VARCHAR(32) NOT NULL,
  custom_days INT NULL,
  start_date DATE NOT NULL,
  next_billing_date DATE NOT NULL,
  billing_day INT NULL,
  payment_method_id BIGINT NULL,
  auto_renew TINYINT NOT NULL DEFAULT 1,
  status VARCHAR(20) NOT NULL,
  remark VARCHAR(500) NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_subscription_user_status (user_id, status, deleted),
  KEY idx_subscription_next_billing (next_billing_date, status, deleted)
);

CREATE TABLE bill_record (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  subscription_id BIGINT NULL,
  bill_name VARCHAR(100) NOT NULL,
  amount DECIMAL(12,2) NOT NULL,
  currency VARCHAR(10) NOT NULL DEFAULT 'CNY',
  due_date DATE NOT NULL,
  paid_date DATE NULL,
  payment_method_id BIGINT NULL,
  status VARCHAR(20) NOT NULL,
  remark VARCHAR(500) NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_bill_subscription_due (subscription_id, due_date, deleted),
  KEY idx_bill_user_due_status (user_id, due_date, status, deleted)
);

CREATE TABLE reminder_rule (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  target_type VARCHAR(32) NOT NULL,
  target_id BIGINT NOT NULL,
  remind_days_before INT NOT NULL,
  channel VARCHAR(32) NOT NULL DEFAULT 'IN_APP',
  enabled TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_reminder_target (user_id, target_type, target_id, enabled, deleted)
);

CREATE TABLE notification_record (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  type VARCHAR(32) NOT NULL,
  target_type VARCHAR(32) NOT NULL,
  target_id BIGINT NOT NULL,
  title VARCHAR(100) NOT NULL,
  content VARCHAR(500) NOT NULL,
  read_status VARCHAR(20) NOT NULL,
  send_status VARCHAR(20) NOT NULL,
  remind_date DATE NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_notification_target_remind (user_id, target_type, target_id, type, remind_date, deleted),
  KEY idx_notification_user_read (user_id, read_status, deleted)
);

CREATE TABLE budget (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  budget_type VARCHAR(32) NOT NULL,
  category_id BIGINT NULL,
  amount DECIMAL(12,2) NOT NULL,
  period VARCHAR(20) NOT NULL,
  start_date DATE NOT NULL,
  end_date DATE NOT NULL,
  enabled TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_budget_user_period (user_id, period, enabled, deleted)
);
```

- [ ] **Step 4: 验证 SQL 文件存在**

Run:

```powershell
Test-Path backend\src\main\resources\db\migration\V1__init_schema.sql
```

Expected:

```text
True
```

- [ ] **Step 5: Commit**

```powershell
git add docs\database\schema.md backend\src\main\resources\db\migration\V1__init_schema.sql
git commit -m "docs: define initial database schema"
```

Expected:

```text
[main ...] docs: define initial database schema
```

### Task 3: 编写 API 契约文档

**Files:**
- Create: `D:\subtrack\docs\api\openapi.yml`
- Create: `D:\subtrack\docs\api\README.md`

- [ ] **Step 1: 写入 API README**

Create `D:\subtrack\docs\api\README.md`:

```markdown
# SubTrack API

统一响应结构：

```json
{
  "code": "OK",
  "message": "success",
  "data": {}
}
```

认证方式：

- 登录接口返回 JWT。
- 前端请求业务接口时传入请求头：`Authorization: Bearer <token>`。

分页参数：

- `pageNo`：从 1 开始。
- `pageSize`：默认 20。

日期格式：

- 日期：`yyyy-MM-dd`。
- 时间：`yyyy-MM-dd HH:mm:ss`。
```

- [ ] **Step 2: 写入 OpenAPI 契约骨架**

Create `D:\subtrack\docs\api\openapi.yml`:

```yaml
openapi: 3.0.3
info:
  title: SubTrack MVP API
  version: 1.0.0
servers:
  - url: http://localhost:8080/api
security:
  - bearerAuth: []
components:
  securitySchemes:
    bearerAuth:
      type: http
      scheme: bearer
      bearerFormat: JWT
  schemas:
    ApiResponse:
      type: object
      required: [code, message, data]
      properties:
        code:
          type: string
          example: OK
        message:
          type: string
          example: success
        data:
          nullable: true
    LoginRequest:
      type: object
      required: [username, password]
      properties:
        username:
          type: string
          example: demo
        password:
          type: string
          example: password123
    LoginResponse:
      type: object
      required: [token, user]
      properties:
        token:
          type: string
        user:
          $ref: '#/components/schemas/UserProfile'
    UserProfile:
      type: object
      required: [id, username, nickname]
      properties:
        id:
          type: integer
          format: int64
        username:
          type: string
        nickname:
          type: string
        avatar:
          type: string
          nullable: true
paths:
  /auth/login:
    post:
      summary: Login with username and password
      security: []
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/LoginRequest'
      responses:
        '200':
          description: Login response
  /users/me:
    get:
      summary: Current user profile
      responses:
        '200':
          description: Current user profile
  /home/dashboard:
    get:
      summary: Home dashboard summary
      parameters:
        - name: month
          in: query
          schema:
            type: string
            example: '2026-01'
      responses:
        '200':
          description: Dashboard data
```

- [ ] **Step 3: 验证 YAML 可读**

Run:

```powershell
Get-Content docs\api\openapi.yml | Select-Object -First 20
```

Expected includes:

```text
openapi: 3.0.3
title: SubTrack MVP API
```

- [ ] **Step 4: Commit**

```powershell
git add docs\api\README.md docs\api\openapi.yml
git commit -m "docs: add initial api contract"
```

Expected:

```text
[main ...] docs: add initial api contract
```

---

## Phase 2: 后端基础设施

### Task 4: 创建 Spring Boot 后端骨架

**Files:**
- Create: `D:\subtrack\backend\pom.xml`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\SubTrackApplication.java`
- Create: `D:\subtrack\backend\src\main\resources\application.yml`
- Create: `D:\subtrack\backend\src\test\java\com\subtrack\SubTrackApplicationTests.java`

- [ ] **Step 1: 写入 Maven 配置**

Create `D:\subtrack\backend\pom.xml` with Java 17, Spring Boot 3, Web, Validation, Security, MyBatis-Plus, MySQL, Flyway, Redis, JWT, Lombok, JUnit, Testcontainers dependencies.

Use this exact dependency set:

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.3.5</version>
    <relativePath/>
  </parent>
  <groupId>com.subtrack</groupId>
  <artifactId>subtrack-backend</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <properties>
    <java.version>17</java.version>
    <mybatis-plus.version>3.5.7</mybatis-plus.version>
    <jjwt.version>0.12.6</jjwt.version>
  </properties>
  <dependencies>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-data-redis</artifactId>
    </dependency>
    <dependency>
      <groupId>com.baomidou</groupId>
      <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
      <version>${mybatis-plus.version}</version>
    </dependency>
    <dependency>
      <groupId>com.mysql</groupId>
      <artifactId>mysql-connector-j</artifactId>
      <scope>runtime</scope>
    </dependency>
    <dependency>
      <groupId>org.flywaydb</groupId>
      <artifactId>flyway-core</artifactId>
    </dependency>
    <dependency>
      <groupId>org.flywaydb</groupId>
      <artifactId>flyway-mysql</artifactId>
    </dependency>
    <dependency>
      <groupId>io.jsonwebtoken</groupId>
      <artifactId>jjwt-api</artifactId>
      <version>${jjwt.version}</version>
    </dependency>
    <dependency>
      <groupId>io.jsonwebtoken</groupId>
      <artifactId>jjwt-impl</artifactId>
      <version>${jjwt.version}</version>
      <scope>runtime</scope>
    </dependency>
    <dependency>
      <groupId>io.jsonwebtoken</groupId>
      <artifactId>jjwt-jackson</artifactId>
      <version>${jjwt.version}</version>
      <scope>runtime</scope>
    </dependency>
    <dependency>
      <groupId>org.projectlombok</groupId>
      <artifactId>lombok</artifactId>
      <optional>true</optional>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-test</artifactId>
      <scope>test</scope>
    </dependency>
    <dependency>
      <groupId>org.springframework.security</groupId>
      <artifactId>spring-security-test</artifactId>
      <scope>test</scope>
    </dependency>
    <dependency>
      <groupId>org.testcontainers</groupId>
      <artifactId>junit-jupiter</artifactId>
      <scope>test</scope>
    </dependency>
    <dependency>
      <groupId>org.testcontainers</groupId>
      <artifactId>mysql</artifactId>
      <scope>test</scope>
    </dependency>
  </dependencies>
  <build>
    <plugins>
      <plugin>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-maven-plugin</artifactId>
      </plugin>
    </plugins>
  </build>
</project>
```

- [ ] **Step 2: 写入启动类**

Create `D:\subtrack\backend\src\main\java\com\subtrack\SubTrackApplication.java`:

```java
package com.subtrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class SubTrackApplication {
    public static void main(String[] args) {
        SpringApplication.run(SubTrackApplication.class, args);
    }
}
```

- [ ] **Step 3: 写入应用配置**

Create `D:\subtrack\backend\src\main\resources\application.yml`:

```yaml
server:
  port: 8080
  servlet:
    context-path: /api

spring:
  application:
    name: subtrack-backend
  datasource:
    url: jdbc:mysql://localhost:3306/subtrack?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: root
  flyway:
    enabled: true
    locations: classpath:db/migration
  data:
    redis:
      host: localhost
      port: 6379

mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
  global-config:
    db-config:
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0

subtrack:
  jwt:
    secret: "change-this-secret-to-at-least-32-characters"
    expiration-minutes: 10080
```

- [ ] **Step 4: 写入启动测试**

Create `D:\subtrack\backend\src\test\java\com\subtrack\SubTrackApplicationTests.java`:

```java
package com.subtrack;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class SubTrackApplicationTests {
    @Test
    void contextLoads() {
    }
}
```

- [ ] **Step 5: 运行编译**

Run:

```powershell
cd backend
mvn -q -DskipTests compile
```

Expected:

```text
Build exits with code 0.
```

- [ ] **Step 6: Commit**

```powershell
cd D:\subtrack
git add backend\pom.xml backend\src\main\java\com\subtrack\SubTrackApplication.java backend\src\main\resources\application.yml backend\src\test\java\com\subtrack\SubTrackApplicationTests.java
git commit -m "chore: scaffold spring boot backend"
```

Expected:

```text
[main ...] chore: scaffold spring boot backend
```

### Task 5: 后端 common 层

**Files:**
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\common\api\ApiResponse.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\common\api\PageResponse.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\common\exception\BusinessException.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\common\exception\ErrorCode.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\common\exception\GlobalExceptionHandler.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\common\security\CurrentUser.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\common\security\UserContext.java`
- Test: `D:\subtrack\backend\src\test\java\com\subtrack\common\exception\GlobalExceptionHandlerTest.java`

- [ ] **Step 1: Write failing MVC exception test**

Create `GlobalExceptionHandlerTest.java` with a test-only controller that throws `BusinessException` and asserts JSON response:

```java
package com.subtrack.common.exception;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.test.web.servlet.MockMvc;

import jakarta.annotation.Resource;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GlobalExceptionHandlerTest.TestController.class)
@Import(GlobalExceptionHandler.class)
class GlobalExceptionHandlerTest {
    @Resource
    private MockMvc mockMvc;

    @Test
    void returnsBusinessErrorAsUnifiedResponse() throws Exception {
        mockMvc.perform(get("/boom"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.message").value("bad input"));
    }

    @Controller
    static class TestController {
        @GetMapping("/boom")
        @ResponseBody
        String boom() {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "bad input");
        }
    }
}
```

- [ ] **Step 2: Run failing test**

Run:

```powershell
cd backend
mvn -q -Dtest=GlobalExceptionHandlerTest test
```

Expected:

```text
Compilation failure because BusinessException, ErrorCode, and GlobalExceptionHandler do not exist.
```

- [ ] **Step 3: Implement common API and exception classes**

Create classes:

```java
// ApiResponse.java
package com.subtrack.common.api;

public record ApiResponse<T>(String code, String message, T data) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>("OK", "success", data);
    }

    public static <T> ApiResponse<T> error(String code, String message) {
        return new ApiResponse<>(code, message, null);
    }
}
```

```java
// PageResponse.java
package com.subtrack.common.api;

import java.util.List;

public record PageResponse<T>(long pageNo, long pageSize, long total, List<T> records) {
}
```

```java
// ErrorCode.java
package com.subtrack.common.exception;

public enum ErrorCode {
    VALIDATION_ERROR,
    UNAUTHORIZED,
    FORBIDDEN,
    NOT_FOUND,
    BUSINESS_ERROR,
    SYSTEM_ERROR
}
```

```java
// BusinessException.java
package com.subtrack.common.exception;

public class BusinessException extends RuntimeException {
    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
```

```java
// GlobalExceptionHandler.java
package com.subtrack.common.exception;

import com.subtrack.common.api.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException ex) {
        HttpStatus status = ex.getErrorCode() == ErrorCode.UNAUTHORIZED ? HttpStatus.UNAUTHORIZED : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(ApiResponse.error(ex.getErrorCode().name(), ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
            .findFirst()
            .map(error -> error.getField() + " " + error.getDefaultMessage())
            .orElse("Invalid request");
        return ResponseEntity.badRequest().body(ApiResponse.error(ErrorCode.VALIDATION_ERROR.name(), message));
    }
}
```

```java
// CurrentUser.java
package com.subtrack.common.security;

public record CurrentUser(Long id, String username, String nickname) {
}
```

```java
// UserContext.java
package com.subtrack.common.security;

import com.subtrack.common.exception.BusinessException;
import com.subtrack.common.exception.ErrorCode;

public final class UserContext {
    private static final ThreadLocal<CurrentUser> CURRENT = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(CurrentUser user) {
        CURRENT.set(user);
    }

    public static CurrentUser getRequired() {
        CurrentUser user = CURRENT.get();
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Login required");
        }
        return user;
    }

    public static Long userId() {
        return getRequired().id();
    }

    public static void clear() {
        CURRENT.remove();
    }
}
```

- [ ] **Step 4: Run test**

Run:

```powershell
cd backend
mvn -q -Dtest=GlobalExceptionHandlerTest test
```

Expected:

```text
Tests run: 1, Failures: 0, Errors: 0
```

- [ ] **Step 5: Commit**

```powershell
cd D:\subtrack
git add backend\src\main\java\com\subtrack\common backend\src\test\java\com\subtrack\common
git commit -m "feat: add backend common response and errors"
```

Expected:

```text
[main ...] feat: add backend common response and errors
```

### Task 6: 认证与用户模块

**Files:**
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\auth\AuthController.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\auth\AuthService.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\auth\dto\LoginRequest.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\auth\vo\LoginResponse.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\config\JwtProperties.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\config\SecurityConfig.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\config\JwtTokenService.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\user\User.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\user\UserMapper.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\user\UserController.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\user\vo\UserProfileVo.java`
- Test: `D:\subtrack\backend\src\test\java\com\subtrack\auth\AuthServiceTest.java`

- [ ] **Step 1: Write failing AuthService test**

Create `AuthServiceTest.java`:

```java
package com.subtrack.auth;

import com.subtrack.auth.dto.LoginRequest;
import com.subtrack.user.User;
import com.subtrack.user.UserMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class AuthServiceTest {
    @Test
    void loginReturnsTokenAndUserProfile() {
        UserMapper userMapper = Mockito.mock(UserMapper.class);
        JwtTokenServiceStub tokenService = new JwtTokenServiceStub();
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        User user = new User();
        user.setId(1L);
        user.setUsername("demo");
        user.setNickname("Demo");
        user.setPassword(encoder.encode("password123"));
        user.setStatus("ACTIVE");
        when(userMapper.selectOne(any())).thenReturn(user);

        AuthService service = new AuthService(userMapper, encoder, tokenService);

        var response = service.login(new LoginRequest("demo", "password123"));

        assertThat(response.token()).isEqualTo("token-1");
        assertThat(response.user().username()).isEqualTo("demo");
    }
}
```

The implementation may use a simple test stub that matches the chosen `JwtTokenService` API.

- [ ] **Step 2: Run failing test**

Run:

```powershell
cd backend
mvn -q -Dtest=AuthServiceTest test
```

Expected:

```text
Compilation failure because auth and user classes do not exist.
```

- [ ] **Step 3: Implement auth, security, and user classes**

Implementation requirements:

- `LoginRequest` validates non-blank username and password.
- `AuthService.login` loads user by username and `deleted = 0`.
- Password check uses `BCryptPasswordEncoder`.
- Inactive user is rejected.
- `LoginResponse` returns token and `UserProfileVo`.
- `GET /users/me` returns user profile from `UserContext`.
- `SecurityConfig` permits `/auth/login` and protects all other endpoints.

Key DTO/VO code:

```java
package com.subtrack.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    @NotBlank String username,
    @NotBlank String password
) {
}
```

```java
package com.subtrack.user.vo;

public record UserProfileVo(Long id, String username, String nickname, String avatar) {
}
```

```java
package com.subtrack.auth.vo;

import com.subtrack.user.vo.UserProfileVo;

public record LoginResponse(String token, UserProfileVo user) {
}
```

- [ ] **Step 4: Add demo seed user**

Append to `V1__init_schema.sql`:

```sql
INSERT INTO sys_user (id, username, password, nickname, avatar, email, mobile, status, created_at, updated_at, deleted)
VALUES (1, 'demo', '$2a$10$4/VQEYYaVghl5MTSluGvseLhI3Kj5L2tq8k.UVh5yjEeZLkacLd/S', '林然', NULL, NULL, NULL, 'ACTIVE', NOW(), NOW(), 0);
```

This bcrypt hash corresponds to `password123`.

- [ ] **Step 5: Run tests**

Run:

```powershell
cd backend
mvn -q test
```

Expected:

```text
BUILD SUCCESS
```

- [ ] **Step 6: Commit**

```powershell
cd D:\subtrack
git add backend\src\main\java\com\subtrack\auth backend\src\main\java\com\subtrack\config backend\src\main\java\com\subtrack\user backend\src\test\java\com\subtrack\auth backend\src\main\resources\db\migration\V1__init_schema.sql
git commit -m "feat: add authentication and current user api"
```

Expected:

```text
[main ...] feat: add authentication and current user api
```

---

## Phase 3: 后端基础配置模块

### Task 7: 分类模块

**Files:**
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\category\Category.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\category\CategoryMapper.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\category\CategoryService.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\category\CategoryController.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\category\dto\CategorySaveRequest.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\category\vo\CategoryVo.java`
- Test: `D:\subtrack\backend\src\test\java\com\subtrack\category\CategoryServiceTest.java`

- [ ] **Step 1: Write failing service test**

Test behavior:

- Creating a category sets `userId` from `UserContext`.
- Listing categories only returns current user's rows.
- Deleting an in-use category throws `BusinessException`.

Use this test case name:

```java
void createCategoryUsesCurrentUserId()
```

- [ ] **Step 2: Run failing test**

Run:

```powershell
cd backend
mvn -q -Dtest=CategoryServiceTest test
```

Expected:

```text
Compilation failure because category module does not exist.
```

- [ ] **Step 3: Implement category module**

Required request:

```java
package com.subtrack.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CategorySaveRequest(
    @NotBlank String name,
    @NotBlank String icon,
    @NotBlank String color,
    BigDecimal monthlyBudget,
    @NotNull Integer sortOrder
) {
}
```

Required endpoints:

- `GET /categories`
- `POST /categories`
- `PUT /categories/{id}`
- `DELETE /categories/{id}`

- [ ] **Step 4: Run tests**

Run:

```powershell
cd backend
mvn -q -Dtest=CategoryServiceTest test
```

Expected:

```text
Tests run: at least 3, Failures: 0, Errors: 0
```

- [ ] **Step 5: Commit**

```powershell
cd D:\subtrack
git add backend\src\main\java\com\subtrack\category backend\src\test\java\com\subtrack\category
git commit -m "feat: add category management api"
```

Expected:

```text
[main ...] feat: add category management api
```

### Task 8: 支付方式模块

**Files:**
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\payment\PaymentMethod.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\payment\PaymentMethodMapper.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\payment\PaymentMethodService.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\payment\PaymentMethodController.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\payment\dto\PaymentMethodSaveRequest.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\payment\vo\PaymentMethodVo.java`
- Test: `D:\subtrack\backend\src\test\java\com\subtrack\payment\PaymentMethodServiceTest.java`

- [ ] **Step 1: Write failing default payment method test**

Test behavior:

- Setting one payment method as default clears other default methods for the same user.
- Payment methods owned by another user cannot be updated or deleted.
- Deleting an in-use payment method throws `BusinessException`.

- [ ] **Step 2: Run failing test**

Run:

```powershell
cd backend
mvn -q -Dtest=PaymentMethodServiceTest test
```

Expected:

```text
Compilation failure because payment module does not exist.
```

- [ ] **Step 3: Implement payment method module**

Required request:

```java
package com.subtrack.payment.dto;

import jakarta.validation.constraints.NotBlank;

public record PaymentMethodSaveRequest(
    @NotBlank String name,
    @NotBlank String type,
    Boolean defaultMethod,
    String remark
) {
}
```

Required endpoints:

- `GET /payment-methods`
- `POST /payment-methods`
- `PUT /payment-methods/{id}`
- `DELETE /payment-methods/{id}`
- `POST /payment-methods/{id}/default`

- [ ] **Step 4: Run tests**

Run:

```powershell
cd backend
mvn -q -Dtest=PaymentMethodServiceTest test
```

Expected:

```text
Tests run: at least 3, Failures: 0, Errors: 0
```

- [ ] **Step 5: Commit**

```powershell
cd D:\subtrack
git add backend\src\main\java\com\subtrack\payment backend\src\test\java\com\subtrack\payment
git commit -m "feat: add payment method management api"
```

Expected:

```text
[main ...] feat: add payment method management api
```

---

## Phase 4: 后端核心业务模块

### Task 9: 订阅模块与周期计算

**Files:**
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\subscription\Subscription.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\subscription\SubscriptionMapper.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\subscription\SubscriptionService.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\subscription\SubscriptionController.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\subscription\CycleCalculator.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\subscription\dto\SubscriptionSaveRequest.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\subscription\vo\SubscriptionVo.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\subscription\enums\CycleType.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\subscription\enums\SubscriptionStatus.java`
- Test: `D:\subtrack\backend\src\test\java\com\subtrack\subscription\CycleCalculatorTest.java`
- Test: `D:\subtrack\backend\src\test\java\com\subtrack\subscription\SubscriptionServiceTest.java`

- [ ] **Step 1: Write failing cycle calculation tests**

Required test cases:

```java
void monthlyKeepsBillingDayWhenTargetMonthHasDay()
void monthlyFallsBackToLastDayWhenTargetMonthIsShorter()
void yearlyHandlesLeapDayByUsingLastDayOfFebruary()
void customDaysAddsConfiguredDays()
```

Expected examples:

- `2026-01-31 + MONTHLY + billingDay 31 = 2026-02-28`
- `2026-02-28 + MONTHLY + billingDay 31 = 2026-03-31`
- `2024-02-29 + YEARLY + billingDay 29 = 2025-02-28`
- `2026-01-01 + CUSTOM_DAYS 45 = 2026-02-15`

- [ ] **Step 2: Run failing test**

Run:

```powershell
cd backend
mvn -q -Dtest=CycleCalculatorTest test
```

Expected:

```text
Compilation failure because CycleCalculator does not exist.
```

- [ ] **Step 3: Implement CycleCalculator**

Required public method:

```java
public LocalDate next(LocalDate current, CycleType cycleType, Integer customDays, Integer billingDay)
```

Rules:

- Monthly, quarterly, half-yearly, and yearly use month arithmetic.
- If `billingDay` exists, adjust target date to `min(billingDay, targetMonthLastDay)`.
- `CUSTOM_DAYS` requires `customDays > 0`.
- `ONCE` returns `null`.

- [ ] **Step 4: Implement subscription CRUD and status transitions**

Required endpoints:

- `GET /subscriptions`
- `POST /subscriptions`
- `GET /subscriptions/{id}`
- `PUT /subscriptions/{id}`
- `POST /subscriptions/{id}/pause`
- `POST /subscriptions/{id}/resume`
- `POST /subscriptions/{id}/cancel`
- `DELETE /subscriptions/{id}`

Required filters:

- `keyword`
- `categoryId`
- `status`
- `autoRenew`
- `dueInDays`
- `pageNo`
- `pageSize`

- [ ] **Step 5: Run tests**

Run:

```powershell
cd backend
mvn -q -Dtest=CycleCalculatorTest,SubscriptionServiceTest test
```

Expected:

```text
Tests run: at least 8, Failures: 0, Errors: 0
```

- [ ] **Step 6: Commit**

```powershell
cd D:\subtrack
git add backend\src\main\java\com\subtrack\subscription backend\src\test\java\com\subtrack\subscription
git commit -m "feat: add subscription management and cycle calculation"
```

Expected:

```text
[main ...] feat: add subscription management and cycle calculation
```

### Task 10: 账单模块

**Files:**
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\bill\BillRecord.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\bill\BillMapper.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\bill\BillService.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\bill\BillController.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\bill\dto\BillMarkPaidRequest.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\bill\dto\OneTimeBillCreateRequest.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\bill\vo\BillVo.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\bill\enums\BillStatus.java`
- Test: `D:\subtrack\backend\src\test\java\com\subtrack\bill\BillServiceTest.java`

- [ ] **Step 1: Write failing bill status tests**

Required tests:

- Marking a PENDING bill as PAID records `paidDate`, `paymentMethodId`, and status `PAID`.
- Marking a CANCELLED bill as PAID throws `BusinessException`.
- Monthly bill query excludes deleted bills and enforces current user.
- Cancelling a PAID bill throws `BusinessException`.

- [ ] **Step 2: Run failing test**

Run:

```powershell
cd backend
mvn -q -Dtest=BillServiceTest test
```

Expected:

```text
Compilation failure because bill module does not exist.
```

- [ ] **Step 3: Implement bill module**

Required mark paid request:

```java
package com.subtrack.bill.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public record BillMarkPaidRequest(
    @NotNull LocalDate paidDate,
    @NotNull @Positive BigDecimal amount,
    Long paymentMethodId
) {
}
```

Required endpoints:

- `GET /bills`
- `GET /bills/{id}`
- `POST /bills/{id}/mark-paid`
- `POST /bills/{id}/cancel`
- `POST /bills/one-time`

- [ ] **Step 4: Run tests**

Run:

```powershell
cd backend
mvn -q -Dtest=BillServiceTest test
```

Expected:

```text
Tests run: at least 4, Failures: 0, Errors: 0
```

- [ ] **Step 5: Commit**

```powershell
cd D:\subtrack
git add backend\src\main\java\com\subtrack\bill backend\src\test\java\com\subtrack\bill
git commit -m "feat: add bill management api"
```

Expected:

```text
[main ...] feat: add bill management api
```

### Task 11: 定时账单生成与逾期刷新

**Files:**
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\scheduler\BillGenerationService.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\scheduler\BillGenerationJob.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\scheduler\DistributedLockService.java`
- Test: `D:\subtrack\backend\src\test\java\com\subtrack\scheduler\BillGenerationServiceTest.java`

- [ ] **Step 1: Write failing idempotency tests**

Required tests:

- Active subscription due today creates one PENDING bill.
- Running generation twice does not create duplicate bills.
- After generation, subscription `nextBillingDate` advances using `CycleCalculator`.
- PAUSED and CANCELLED subscriptions do not generate bills.

- [ ] **Step 2: Run failing test**

Run:

```powershell
cd backend
mvn -q -Dtest=BillGenerationServiceTest test
```

Expected:

```text
Compilation failure because scheduler bill generation classes do not exist.
```

- [ ] **Step 3: Implement distributed lock service**

Required method:

```java
public boolean runWithDailyLock(String keyPrefix, LocalDate date, Runnable action)
```

Behavior:

- Build key as `keyPrefix + ":" + date`.
- Use Redis `setIfAbsent` with expiration of 2 hours.
- Run action only if lock is acquired.
- Return `true` when action ran, `false` when another process holds the lock.

- [ ] **Step 4: Implement bill generation service and scheduled job**

Required behavior:

- Query ACTIVE subscriptions with `nextBillingDate <= today`.
- For each subscription, check `subscriptionId + dueDate`.
- Create PENDING bill if missing.
- Advance `nextBillingDate`.
- Refresh overdue PENDING bills whose `dueDate < today`.
- Scheduled cron: `0 5 0 * * *`.

- [ ] **Step 5: Run tests**

Run:

```powershell
cd backend
mvn -q -Dtest=BillGenerationServiceTest test
```

Expected:

```text
Tests run: at least 4, Failures: 0, Errors: 0
```

- [ ] **Step 6: Commit**

```powershell
cd D:\subtrack
git add backend\src\main\java\com\subtrack\scheduler backend\src\test\java\com\subtrack\scheduler
git commit -m "feat: add recurring bill generation job"
```

Expected:

```text
[main ...] feat: add recurring bill generation job
```

### Task 12: 通知与提醒模块

**Files:**
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\notification\NotificationRecord.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\notification\NotificationMapper.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\notification\NotificationService.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\notification\NotificationController.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\notification\enums\NotificationType.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\notification\enums\ReadStatus.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\notification\vo\NotificationVo.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\scheduler\ReminderGenerationService.java`
- Test: `D:\subtrack\backend\src\test\java\com\subtrack\notification\NotificationServiceTest.java`

- [ ] **Step 1: Write failing notification tests**

Required tests:

- Creating the same reminder twice produces one notification.
- Unread count only counts current user's unread notifications.
- Mark read changes `readStatus` to READ.
- Mark all read only affects current user.

- [ ] **Step 2: Run failing test**

Run:

```powershell
cd backend
mvn -q -Dtest=NotificationServiceTest test
```

Expected:

```text
Compilation failure because notification module does not exist.
```

- [ ] **Step 3: Implement notification endpoints**

Required endpoints:

- `GET /notifications`
- `GET /notifications/unread-count`
- `POST /notifications/{id}/read`
- `POST /notifications/read-all`

- [ ] **Step 4: Implement reminder generation**

Reminder rules:

- Default days: 7, 3, 0.
- For each ACTIVE subscription, if `nextBillingDate.minusDays(days) == today`, create one DUE_SOON notification.
- Same user, target, type, and remind date must be idempotent.

- [ ] **Step 5: Run tests**

Run:

```powershell
cd backend
mvn -q -Dtest=NotificationServiceTest test
```

Expected:

```text
Tests run: at least 4, Failures: 0, Errors: 0
```

- [ ] **Step 6: Commit**

```powershell
cd D:\subtrack
git add backend\src\main\java\com\subtrack\notification backend\src\main\java\com\subtrack\scheduler\ReminderGenerationService.java backend\src\test\java\com\subtrack\notification
git commit -m "feat: add notification and reminder generation"
```

Expected:

```text
[main ...] feat: add notification and reminder generation
```

### Task 13: 预算、首页与统计模块

**Files:**
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\budget\Budget.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\budget\BudgetMapper.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\budget\BudgetService.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\budget\BudgetController.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\statistics\StatisticsService.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\statistics\StatisticsController.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\statistics\vo\DashboardVo.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\statistics\vo\CategoryShareVo.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\statistics\vo\MonthlyTrendVo.java`
- Create: `D:\subtrack\backend\src\main\java\com\subtrack\statistics\vo\TopSpendingVo.java`
- Test: `D:\subtrack\backend\src\test\java\com\subtrack\statistics\StatisticsServiceTest.java`

- [ ] **Step 1: Write failing metric tests**

Required tests:

- Monthly expected includes PENDING and PAID and excludes CANCELLED.
- Monthly paid includes PAID only.
- Pending count includes current-month PENDING only.
- Upcoming subscription count uses next 7 days and ACTIVE only.
- Budget usage uses monthly paid / monthly budget.
- Annual cumulative expense uses current-year PAID only.

- [ ] **Step 2: Run failing test**

Run:

```powershell
cd backend
mvn -q -Dtest=StatisticsServiceTest test
```

Expected:

```text
Compilation failure because statistics and budget modules do not exist.
```

- [ ] **Step 3: Implement budget endpoints**

Required endpoints:

- `GET /budgets/current`
- `PUT /budgets/current`

Budget request fields:

- `amount`
- `period`
- `categoryId`
- `enabled`

- [ ] **Step 4: Implement dashboard and statistics endpoints**

Required endpoints:

- `GET /home/dashboard`
- `GET /statistics/overview`
- `GET /statistics/category-share`
- `GET /statistics/monthly-trend`
- `GET /statistics/top-spending`

- [ ] **Step 5: Run tests**

Run:

```powershell
cd backend
mvn -q -Dtest=StatisticsServiceTest test
```

Expected:

```text
Tests run: at least 6, Failures: 0, Errors: 0
```

- [ ] **Step 6: Commit**

```powershell
cd D:\subtrack
git add backend\src\main\java\com\subtrack\budget backend\src\main\java\com\subtrack\statistics backend\src\test\java\com\subtrack\statistics
git commit -m "feat: add budget dashboard and statistics api"
```

Expected:

```text
[main ...] feat: add budget dashboard and statistics api
```

---

## Phase 5: 前端基础设施

### Task 14: 创建 uni-app 前端骨架

**Files:**
- Create: `D:\subtrack\frontend\package.json`
- Create: `D:\subtrack\frontend\tsconfig.json`
- Create: `D:\subtrack\frontend\src\main.ts`
- Create: `D:\subtrack\frontend\src\App.vue`
- Create: `D:\subtrack\frontend\src\pages.json`
- Create: `D:\subtrack\frontend\src\manifest.json`
- Create: `D:\subtrack\frontend\src\styles\theme.scss`
- Create: `D:\subtrack\frontend\src\types\api.ts`

- [ ] **Step 1: Create package.json**

Create `D:\subtrack\frontend\package.json`:

```json
{
  "name": "subtrack-frontend",
  "version": "0.0.1",
  "private": true,
  "scripts": {
    "typecheck": "vue-tsc --noEmit",
    "dev:h5": "uni -p h5",
    "build:h5": "uni build -p h5",
    "build:mp-weixin": "uni build -p mp-weixin"
  },
  "dependencies": {
    "@dcloudio/uni-app": "latest",
    "@dcloudio/uni-ui": "latest",
    "pinia": "^2.2.6",
    "vue": "^3.5.12"
  },
  "devDependencies": {
    "@dcloudio/vite-plugin-uni": "latest",
    "typescript": "^5.6.3",
    "vite": "^5.4.10",
    "vue-tsc": "^2.1.10"
  }
}
```

- [ ] **Step 2: Create app entry and pages config**

Create minimal `main.ts`, `App.vue`, `pages.json`, and `manifest.json` so H5 build starts.

`pages.json` must define five tab pages:

```json
{
  "pages": [
    { "path": "pages/login/index", "style": { "navigationStyle": "custom" } },
    { "path": "pages/home/index", "style": { "navigationStyle": "custom" } },
    { "path": "pages/subscription/index", "style": { "navigationStyle": "custom" } },
    { "path": "pages/bill/index", "style": { "navigationStyle": "custom" } },
    { "path": "pages/statistics/index", "style": { "navigationStyle": "custom" } },
    { "path": "pages/profile/index", "style": { "navigationStyle": "custom" } }
  ],
  "tabBar": {
    "color": "#7A8496",
    "selectedColor": "#009F95",
    "backgroundColor": "#FFFFFF",
    "list": [
      { "pagePath": "pages/home/index", "text": "首页" },
      { "pagePath": "pages/subscription/index", "text": "订阅" },
      { "pagePath": "pages/bill/index", "text": "账单" },
      { "pagePath": "pages/statistics/index", "text": "统计" },
      { "pagePath": "pages/profile/index", "text": "我的" }
    ]
  }
}
```

- [ ] **Step 3: Create theme tokens**

Create `D:\subtrack\frontend\src\styles\theme.scss`:

```scss
$color-primary: #009f95;
$color-primary-dark: #007f78;
$color-warning: #ff6a00;
$color-danger: #ff2d2d;
$color-success: #10b981;
$color-text: #101828;
$color-muted: #667085;
$color-border: #e6eaf0;
$color-bg: #f7f9fb;
$radius-card: 8px;
$shadow-card: 0 8px 24px rgba(16, 24, 40, 0.08);
```

- [ ] **Step 4: Install and typecheck**

Run:

```powershell
cd frontend
npm install
npm run typecheck
```

Expected:

```text
No TypeScript errors.
```

- [ ] **Step 5: Commit**

```powershell
cd D:\subtrack
git add frontend
git commit -m "chore: scaffold uni-app frontend"
```

Expected:

```text
[main ...] chore: scaffold uni-app frontend
```

### Task 15: 前端 API、Store 与基础组件

**Files:**
- Create: `D:\subtrack\frontend\src\api\request.ts`
- Create: `D:\subtrack\frontend\src\api\auth.ts`
- Create: `D:\subtrack\frontend\src\api\category.ts`
- Create: `D:\subtrack\frontend\src\api\payment.ts`
- Create: `D:\subtrack\frontend\src\api\subscription.ts`
- Create: `D:\subtrack\frontend\src\api\bill.ts`
- Create: `D:\subtrack\frontend\src\api\statistics.ts`
- Create: `D:\subtrack\frontend\src\api\notification.ts`
- Create: `D:\subtrack\frontend\src\store\auth.ts`
- Create: `D:\subtrack\frontend\src\components\StatusBadge.vue`
- Create: `D:\subtrack\frontend\src\components\SummaryCard.vue`
- Create: `D:\subtrack\frontend\src\components\EmptyState.vue`
- Create: `D:\subtrack\frontend\src\components\ConfirmSheet.vue`
- Create: `D:\subtrack\frontend\src\types\models.ts`

- [ ] **Step 1: Define shared API types**

Create `models.ts` with types:

```ts
export type BillStatus = 'PENDING' | 'PAID' | 'OVERDUE' | 'CANCELLED'
export type SubscriptionStatus = 'ACTIVE' | 'PAUSED' | 'CANCELLED'
export type CycleType = 'MONTHLY' | 'QUARTERLY' | 'HALF_YEARLY' | 'YEARLY' | 'CUSTOM_DAYS' | 'ONCE'

export interface ApiResponse<T> {
  code: string
  message: string
  data: T
}

export interface PageResponse<T> {
  pageNo: number
  pageSize: number
  total: number
  records: T[]
}

export interface UserProfile {
  id: number
  username: string
  nickname: string
  avatar?: string
}
```

- [ ] **Step 2: Implement request wrapper**

`request.ts` must:

- Prefix URLs with `/api`.
- Read token from auth store or local storage.
- Attach `Authorization: Bearer <token>`.
- Reject non-OK API responses with `message`.
- Redirect to login on `UNAUTHORIZED`.

- [ ] **Step 3: Implement typed API modules**

Each API module must export functions matching backend endpoints. Example:

```ts
export function login(payload: { username: string; password: string }) {
  return request<LoginResponse>({
    url: '/auth/login',
    method: 'POST',
    data: payload
  })
}
```

- [ ] **Step 4: Implement auth store**

The auth store must expose:

- `token`
- `user`
- `isLoggedIn`
- `login`
- `logout`
- `loadFromStorage`

- [ ] **Step 5: Implement base components**

Base components must use theme tokens and support these props:

- `StatusBadge`: `type`, `text`
- `SummaryCard`: `title`, `value`, `subText`, `tone`
- `EmptyState`: `title`, `description`, `actionText`
- `ConfirmSheet`: `visible`, `title`, `message`, `confirmText`, `danger`

- [ ] **Step 6: Typecheck**

Run:

```powershell
cd frontend
npm run typecheck
```

Expected:

```text
No TypeScript errors.
```

- [ ] **Step 7: Commit**

```powershell
cd D:\subtrack
git add frontend\src\api frontend\src\store frontend\src\components frontend\src\types
git commit -m "feat: add frontend api store and base components"
```

Expected:

```text
[main ...] feat: add frontend api store and base components
```

---

## Phase 6: 前端页面

### Task 16: 登录页与鉴权跳转

**Files:**
- Create: `D:\subtrack\frontend\src\pages\login\index.vue`
- Modify: `D:\subtrack\frontend\src\App.vue`
- Modify: `D:\subtrack\frontend\src\store\auth.ts`

- [ ] **Step 1: Implement login page**

Login page fields:

- username
- password

Actions:

- Submit calls `authStore.login`.
- Success redirects to `/pages/home/index`.
- Failure shows toast with API message.

- [ ] **Step 2: Implement app auth bootstrap**

In `App.vue`, call `authStore.loadFromStorage()` during launch.

- [ ] **Step 3: Manual verification**

Run:

```powershell
cd frontend
npm run dev:h5
```

Expected:

```text
H5 dev server starts and login page renders.
```

- [ ] **Step 4: Commit**

```powershell
cd D:\subtrack
git add frontend\src\pages\login frontend\src\App.vue frontend\src\store\auth.ts
git commit -m "feat: add login page"
```

Expected:

```text
[main ...] feat: add login page
```

### Task 17: 首页 Dashboard

**Files:**
- Create: `D:\subtrack\frontend\src\pages\home\index.vue`
- Create: `D:\subtrack\frontend\src\components\QuickActionGrid.vue`
- Create: `D:\subtrack\frontend\src\components\BudgetProgress.vue`
- Create: `D:\subtrack\frontend\src\components\UpcomingSubscriptionList.vue`
- Create: `D:\subtrack\frontend\src\components\RecentBillList.vue`

- [ ] **Step 1: Implement home data load**

On page show:

- Call `getDashboard({ month })`.
- Render loading state.
- Render four summary cards.
- Render budget progress.
- Render upcoming subscriptions.
- Render recent bills.

- [ ] **Step 2: Implement quick actions**

Quick actions:

- 添加订阅 -> `/pages/subscription/edit`
- 添加账单 -> `/pages/bill/edit`
- 查看日历 -> show toast `日历将在后续版本提供`
- 查看统计 -> `/pages/statistics/index`

- [ ] **Step 3: Manual verification**

Run:

```powershell
cd frontend
npm run typecheck
```

Expected:

```text
No TypeScript errors.
```

- [ ] **Step 4: Commit**

```powershell
cd D:\subtrack
git add frontend\src\pages\home frontend\src\components\QuickActionGrid.vue frontend\src\components\BudgetProgress.vue frontend\src\components\UpcomingSubscriptionList.vue frontend\src\components\RecentBillList.vue
git commit -m "feat: add home dashboard page"
```

Expected:

```text
[main ...] feat: add home dashboard page
```

### Task 18: 订阅页面

**Files:**
- Create: `D:\subtrack\frontend\src\pages\subscription\index.vue`
- Create: `D:\subtrack\frontend\src\pages\subscription\edit.vue`
- Create: `D:\subtrack\frontend\src\pages\subscription\detail.vue`
- Create: `D:\subtrack\frontend\src\components\SubscriptionCard.vue`
- Create: `D:\subtrack\frontend\src\components\FilterPills.vue`

- [ ] **Step 1: Implement subscription list**

List features:

- Search by name.
- Filter by status and auto-renew.
- Category selector.
- Subscription cards.
- Inline actions: edit, view bills, pause/resume, cancel.
- Floating add button.

- [ ] **Step 2: Implement add/edit form**

Fields:

- name
- categoryId
- amount
- currency
- cycleType
- customDays
- startDate
- nextBillingDate
- billingDay
- paymentMethodId
- autoRenew
- remindDays
- remark

- [ ] **Step 3: Implement detail page**

Show:

- Core subscription fields.
- Status actions.
- Bill history list from `/bills?subscriptionId=`.

- [ ] **Step 4: Typecheck**

Run:

```powershell
cd frontend
npm run typecheck
```

Expected:

```text
No TypeScript errors.
```

- [ ] **Step 5: Commit**

```powershell
cd D:\subtrack
git add frontend\src\pages\subscription frontend\src\components\SubscriptionCard.vue frontend\src\components\FilterPills.vue
git commit -m "feat: add subscription pages"
```

Expected:

```text
[main ...] feat: add subscription pages
```

### Task 19: 账单页面

**Files:**
- Create: `D:\subtrack\frontend\src\pages\bill\index.vue`
- Create: `D:\subtrack\frontend\src\pages\bill\detail.vue`
- Create: `D:\subtrack\frontend\src\components\BillCard.vue`
- Create: `D:\subtrack\frontend\src\components\MarkPaidSheet.vue`

- [ ] **Step 1: Implement bill list**

List features:

- Month selector.
- Status tabs: 待支付、已支付、全部。
- Quick filters: 即将到期、自动扣费、大额优先。
- Summary strip: 待支付汇总、已支付、本月总账单。

- [ ] **Step 2: Implement mark-paid sheet**

Fields:

- paidDate
- amount
- paymentMethodId

Confirm calls `/bills/{id}/mark-paid`, then refreshes list.

- [ ] **Step 3: Implement bill detail page**

Show:

- billName
- amount
- dueDate
- paidDate
- status
- payment method
- remark

- [ ] **Step 4: Typecheck**

Run:

```powershell
cd frontend
npm run typecheck
```

Expected:

```text
No TypeScript errors.
```

- [ ] **Step 5: Commit**

```powershell
cd D:\subtrack
git add frontend\src\pages\bill frontend\src\components\BillCard.vue frontend\src\components\MarkPaidSheet.vue
git commit -m "feat: add bill pages"
```

Expected:

```text
[main ...] feat: add bill pages
```

### Task 20: 统计页面

**Files:**
- Create: `D:\subtrack\frontend\src\pages\statistics\index.vue`
- Create: `D:\subtrack\frontend\src\components\CategoryDonutChart.vue`
- Create: `D:\subtrack\frontend\src\components\MonthlyTrendChart.vue`
- Create: `D:\subtrack\frontend\src\components\TopSpendingList.vue`

- [ ] **Step 1: Implement statistics page**

Page sections:

- 本月/本年 switch.
- Summary cards.
- Category share chart.
- 12-month trend chart.
- TOP spending ranking.

- [ ] **Step 2: Implement empty chart states**

If chart data is empty:

- Render `EmptyState`.
- Do not render a blank canvas.

- [ ] **Step 3: Typecheck**

Run:

```powershell
cd frontend
npm run typecheck
```

Expected:

```text
No TypeScript errors.
```

- [ ] **Step 4: Commit**

```powershell
cd D:\subtrack
git add frontend\src\pages\statistics frontend\src\components\CategoryDonutChart.vue frontend\src\components\MonthlyTrendChart.vue frontend\src\components\TopSpendingList.vue
git commit -m "feat: add statistics page"
```

Expected:

```text
[main ...] feat: add statistics page
```

### Task 21: 我的页与设置页面

**Files:**
- Create: `D:\subtrack\frontend\src\pages\profile\index.vue`
- Create: `D:\subtrack\frontend\src\pages\settings\category.vue`
- Create: `D:\subtrack\frontend\src\pages\settings\category-edit.vue`
- Create: `D:\subtrack\frontend\src\pages\settings\payment.vue`
- Create: `D:\subtrack\frontend\src\pages\settings\payment-edit.vue`
- Create: `D:\subtrack\frontend\src\pages\settings\budget.vue`
- Create: `D:\subtrack\frontend\src\pages\settings\reminder.vue`
- Create: `D:\subtrack\frontend\src\pages\settings\notifications.vue`
- Create: `D:\subtrack\frontend\src\components\SettingsCell.vue`

- [ ] **Step 1: Implement profile page**

Profile sections:

- User header.
- Managed subscription count.
- Monthly expected expense.
- Common functions.
- Data and reports.
- Security and privacy.
- System settings.

Future-only entries show toast `将在后续版本提供`.

- [ ] **Step 2: Implement category settings**

Features:

- List categories.
- Add/edit category.
- Delete with confirmation.
- Show API error if category is in use.

- [ ] **Step 3: Implement payment settings**

Features:

- List payment methods.
- Add/edit payment method.
- Set default.
- Delete with confirmation.
- Show API error if method is in use.

- [ ] **Step 4: Implement budget and reminder settings**

Budget:

- Load current budget.
- Save monthly total budget.

Reminder:

- Manage default remind days: 7, 3, 0.

- [ ] **Step 5: Implement notification center**

Features:

- List notifications.
- Show unread state.
- Mark one as read.
- Mark all as read.

- [ ] **Step 6: Typecheck**

Run:

```powershell
cd frontend
npm run typecheck
```

Expected:

```text
No TypeScript errors.
```

- [ ] **Step 7: Commit**

```powershell
cd D:\subtrack
git add frontend\src\pages\profile frontend\src\pages\settings frontend\src\components\SettingsCell.vue
git commit -m "feat: add profile and settings pages"
```

Expected:

```text
[main ...] feat: add profile and settings pages
```

---

## Phase 7: 联调、验收与发布准备

### Task 22: 后端集成测试与测试数据

**Files:**
- Create: `D:\subtrack\backend\src\test\java\com\subtrack\integration\MvpFlowIntegrationTest.java`
- Create: `D:\subtrack\docs\test\mvp-acceptance.md`

- [ ] **Step 1: Write MVP integration test**

Test flow:

1. Login as demo.
2. Create category.
3. Create payment method.
4. Create subscription due today.
5. Run bill generation service.
6. Query pending bills.
7. Mark bill as paid.
8. Query dashboard.
9. Assert paid amount changed.
10. Query statistics overview.
11. Query notifications.

- [ ] **Step 2: Run integration test**

Run:

```powershell
cd backend
mvn -q -Dtest=MvpFlowIntegrationTest test
```

Expected:

```text
Tests run: 1, Failures: 0, Errors: 0
```

- [ ] **Step 3: Write acceptance checklist**

Create `D:\subtrack\docs\test\mvp-acceptance.md` with checklist:

```markdown
# MVP Acceptance Checklist

- [ ] User can log in with demo/password123.
- [ ] User can create a category.
- [ ] User can create a payment method.
- [ ] User can create a subscription.
- [ ] Backend generates a pending bill for a due subscription.
- [ ] User can view bills by month and status.
- [ ] User can mark a bill as paid.
- [ ] Home dashboard updates after payment.
- [ ] Statistics updates after payment.
- [ ] Upcoming subscriptions show records due in 7 days.
- [ ] Notifications can be viewed and marked read.
- [ ] User data is isolated by token.
- [ ] Re-running scheduler does not create duplicate bills.
```

- [ ] **Step 4: Commit**

```powershell
cd D:\subtrack
git add backend\src\test\java\com\subtrack\integration docs\test\mvp-acceptance.md
git commit -m "test: add mvp integration acceptance flow"
```

Expected:

```text
[main ...] test: add mvp integration acceptance flow
```

### Task 23: 前后端联调配置

**Files:**
- Create: `D:\subtrack\docker-compose.yml`
- Create: `D:\subtrack\.env.example`
- Modify: `D:\subtrack\frontend\src\api\request.ts`
- Modify: `D:\subtrack\README.md`

- [ ] **Step 1: Create docker-compose for local dependencies**

Create `D:\subtrack\docker-compose.yml`:

```yaml
services:
  mysql:
    image: mysql:8.0
    container_name: subtrack-mysql
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: subtrack
    ports:
      - "3306:3306"
    command: --default-authentication-plugin=mysql_native_password
  redis:
    image: redis:7
    container_name: subtrack-redis
    ports:
      - "6379:6379"
```

- [ ] **Step 2: Create env example**

Create `D:\subtrack\.env.example`:

```env
MYSQL_ROOT_PASSWORD=root
MYSQL_DATABASE=subtrack
BACKEND_PORT=8080
REDIS_PORT=6379
```

- [ ] **Step 3: Document local startup**

Append to `README.md`:

```markdown
## Local Development

Start dependencies:

```powershell
docker compose up -d
```

Start backend:

```powershell
cd backend
mvn spring-boot:run
```

Start frontend H5:

```powershell
cd frontend
npm run dev:h5
```

Demo login:

- username: `demo`
- password: `password123`
```

- [ ] **Step 4: Verify local dependency startup**

Run:

```powershell
docker compose up -d
docker ps --filter "name=subtrack"
```

Expected includes:

```text
subtrack-mysql
subtrack-redis
```

- [ ] **Step 5: Commit**

```powershell
cd D:\subtrack
git add docker-compose.yml .env.example README.md frontend\src\api\request.ts
git commit -m "chore: add local development setup"
```

Expected:

```text
[main ...] chore: add local development setup
```

### Task 24: 全量验证与收尾

**Files:**
- Modify: `D:\subtrack\docs\test\mvp-acceptance.md`
- Modify: `D:\subtrack\README.md`

- [ ] **Step 1: Run backend test suite**

Run:

```powershell
cd backend
mvn test
```

Expected:

```text
BUILD SUCCESS
```

- [ ] **Step 2: Run frontend typecheck**

Run:

```powershell
cd frontend
npm run typecheck
```

Expected:

```text
No TypeScript errors.
```

- [ ] **Step 3: Build frontend H5**

Run:

```powershell
cd frontend
npm run build:h5
```

Expected:

```text
Build completes with exit code 0.
```

- [ ] **Step 4: Run backend app locally**

Run:

```powershell
cd backend
mvn spring-boot:run
```

Expected includes:

```text
Started SubTrackApplication
```

- [ ] **Step 5: Smoke test API**

Run in a second terminal:

```powershell
$body = @{ username = "demo"; password = "password123" } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/auth/login" -ContentType "application/json" -Body $body
```

Expected includes:

```text
token
user
```

- [ ] **Step 6: Update acceptance checklist**

Mark each completed item in `D:\subtrack\docs\test\mvp-acceptance.md` with evidence notes, for example:

```markdown
- [x] User can log in with demo/password123. Evidence: `POST /api/auth/login` returned token on 2026-05-04.
```

- [ ] **Step 7: Commit final verification notes**

```powershell
cd D:\subtrack
git add docs\test\mvp-acceptance.md README.md
git commit -m "docs: record mvp verification steps"
```

Expected:

```text
[main ...] docs: record mvp verification steps
```

---

## 2. Coverage Matrix

| Spec requirement | Covered by tasks |
|---|---|
| 账号密码登录、退出、当前用户信息、Token 鉴权 | Task 6, Task 16 |
| 用户级数据隔离 | Task 5, Task 6, Task 7, Task 8, Task 9, Task 10, Task 22 |
| 首页 Dashboard | Task 13, Task 17 |
| 订阅新增、编辑、删除、暂停、恢复、取消、列表、详情 | Task 9, Task 18 |
| 账单列表、按月查看、状态筛选、标记支付、取消 | Task 10, Task 19 |
| 自动生成周期账单 | Task 11, Task 22 |
| 分类管理 | Task 7, Task 21 |
| 支付方式管理 | Task 8, Task 21 |
| 站内通知、未读数、标记已读 | Task 12, Task 21 |
| 统计分析 | Task 13, Task 20 |
| 预算设置和预算使用率 | Task 13, Task 21 |
| 我的页面 | Task 21 |
| 本地运行和验收 | Task 23, Task 24 |

## 3. Implementation Notes

- 不引入微服务。
- 不实现真实支付。
- 不实现微信登录、短信登录或第三方登录。
- 不实现 OCR、短信解析、邮件解析、Excel 导入导出、年度报告和后台管理端。
- 所有删除行为使用软删除。
- 所有金额使用 `BigDecimal` 和数据库 `DECIMAL(12,2)`。
- 所有业务接口必须从 token 中解析用户，并按 `user_id` 限制查询和写入。
- 前端页面必须优先匹配 UI 图的结构：白底、青绿色主色、橙色强调、卡片式信息、底部五 Tab。

## 4. Final Verification Commands

Run these commands before claiming MVP complete:

```powershell
cd D:\subtrack
docker compose up -d
cd backend
mvn test
cd ..\frontend
npm run typecheck
npm run build:h5
```

Expected:

```text
Backend tests pass.
Frontend typecheck passes.
Frontend H5 build passes.
```
