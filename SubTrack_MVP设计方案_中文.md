# SubTrack MVP 设计方案

日期：2026-05-04
状态：已认可的设计草案

输入来源：
- `prd/SubTrack_PRD_产品需求文档.docx`
- `ui/ChatGPT Image 2026年5月4日 00_21_08.png`
- `ui/ChatGPT Image 2026年5月4日 00_21_19.png`
- `ui/ChatGPT Image 2026年5月4日 00_21_21.png`
- `ui/ChatGPT Image 2026年5月4日 00_21_26.png`
- `ui/ChatGPT Image 2026年5月4日 00_26_57.png`

## 1. 产品目标

SubTrack 是一款个人订阅与周期账单管理应用。MVP 必须交付完整核心闭环：

添加订阅 -> 生成周期账单 -> 到期前提醒 -> 标记已支付 -> 更新首页和统计数据。

第一版实现目标是完整前后端闭环：

- 前端：基于 uni-app 的 App / 微信小程序。
- 后端：Spring Boot 单体应用。
- 数据库：MySQL。
- 可选基础设施：Redis，用于定时任务锁和后续缓存扩展。

MVP 应该做到真实可用，但不追求功能宽度。第一版优先保证核心行为完整，而不是加入复杂金融能力。

## 2. 推荐 MVP 方案

采用“完整但克制的核心闭环”方案。

这意味着 UI 图中的五个主 Tab 都需要实现：

- 首页
- 订阅
- 账单
- 统计
- 我的

每个 Tab 都应具备真实功能，由真实 API 和持久化数据支撑。非核心设置和未来报表功能只有在匹配导航结构需要时，才以禁用项或简单占位入口出现。

不采用的方案：

- 账单优先版：开发更快，但会缺失大量预期产品体验。
- 前端优先原型版：视觉效果更快成型，但核心业务正确性较弱，后续容易造成后端返工。

## 3. MVP 范围

### 3.1 P0 功能

P0 功能是 MVP 验收必须具备的能力。

1. 账号认证
   - 账号密码登录。
   - 退出登录。
   - 获取当前用户信息。
   - 基于 Token 的认证。
   - 所有业务 API 按用户隔离数据。

2. 首页 Dashboard
   - 本月预计支出。
   - 本月已支付金额。
   - 待支付账单数。
   - 即将到期订阅数。
   - 预算使用率。
   - 即将到期订阅，默认最多 3 条。
   - 最近账单，默认最多 3 条。

3. 订阅管理
   - 新增、编辑、列表、详情、暂停、恢复、取消，以及合适场景下的删除。
   - 按关键词搜索。
   - 按分类、状态、自动续费、到期状态筛选。
   - 记录金额、周期、下次扣费日、支付方式、自动续费、提醒规则和备注。

4. 账单管理
   - 按月查看账单列表。
   - 待支付、已支付、全部 Tab。
   - 标记账单已支付。
   - 取消账单。
   - 账单详情。
   - 如不影响核心订阅账单进度，可支持一次性账单创建。

5. 周期账单生成
   - 每日定时扫描。
   - 为 `next_billing_date <= today` 的 active 订阅生成待支付账单。
   - 生成后更新订阅的 `next_billing_date`。
   - 通过 `subscription_id + due_date` 保证幂等。

6. 站内通知
   - 通知列表。
   - 未读数量。
   - 标记单条已读。
   - 全部标记已读。
   - 到期提醒通知。

7. 统计分析
   - 本月总支出。
   - 年度累计支出。
   - 预算使用率。
   - 分类支出占比。
   - 近 12 个月支出趋势。
   - 支出最高的订阅或账单 TOP 5。

8. 基础配置
   - 分类管理。
   - 支付方式管理。
   - 月度预算设置。
   - 提醒设置。

### 3.2 P1 功能

P1 功能可在 P0 基础稳固后，如果实现成本较低则纳入。

- 分类预算。
- 默认支付方式。
- 基础通知偏好。
- 基础用户资料编辑。
- 带账单历史的轻量订阅详情。
- 预算达到 80% 和 100% 时预警。

### 3.3 MVP 不做范围

MVP 不实现：

- 微信登录。
- 短信登录。
- 第三方 OAuth。
- 真实支付、收款或银行卡扣款。
- 支付宝、微信支付或银行卡集成。
- 实时多币种汇率。
- OCR 发票识别。
- 短信、邮件或票据解析。
- 完整个人财务记账。
- 微服务架构。
- 后台管理端。
- MinIO 附件。
- Excel 导入导出。
- 年度报告生成。
- 数据备份与恢复。
- App 本地推送。
- 微信订阅消息。
- AI 订阅复盘。

我的页面可以展示部分未来功能入口，但这些入口不能作为 MVP 验收条件。

## 4. 信息架构

### 4.1 底部 Tab

1. 首页
   - 总览和快捷操作。
   - 本月支出摘要。
   - 预算使用情况。
   - 即将到期订阅。
   - 最近账单。

2. 订阅
   - 搜索和筛选。
   - 订阅卡片。
   - 状态和自动续费标签。
   - 行内操作：编辑、账单历史、暂停/恢复、取消。
   - 悬浮添加按钮。

3. 账单
   - 月份选择器。
   - 状态 Tab。
   - 类型和快捷筛选。
   - 账单卡片。
   - 标记已支付操作。
   - 月度账单汇总。

4. 统计
   - 本月/本年切换。
   - 总支出和年度摘要卡片。
   - 预算使用卡片。
   - 分类占比图。
   - 12 个月趋势。
   - 支出排行。

5. 我的
   - 用户摘要。
   - 已管理订阅数。
   - 本月预计支出。
   - 配置入口。
   - 数据、安全、系统入口。

### 4.2 MVP 页面清单

必须实现页面：

1. 登录页。
2. 首页 Dashboard。
3. 订阅列表页。
4. 添加订阅页。
5. 编辑订阅页。
6. 订阅详情页。
7. 账单列表页。
8. 账单详情页。
9. 标记支付确认页或弹层。
10. 统计页。
11. 我的页。
12. 分类管理页。
13. 添加/编辑分类页。
14. 支付方式管理页。
15. 添加/编辑支付方式页。
16. 预算设置页。
17. 提醒设置页。
18. 通知中心页。

允许简化：

- 订阅详情页只展示核心字段和账单历史。
- 账单详情页只展示账单字段、状态、支付信息和备注。
- 提醒设置页只管理默认提前提醒天数。
- 我的页中的数据、报表、安全类入口可以可见但不实现功能。

## 5. 前端设计

### 5.1 技术栈

- uni-app。
- Vue 3。
- TypeScript。
- Pinia 或轻量 store，用于认证态和字典数据。
- 基于 `uni.request` 的统一请求封装。
- 兼容微信小程序和 App 的图表库，优先选择 uCharts 或同类方案。

### 5.2 前端模块

- `pages/login`：认证。
- `pages/home`：首页 Dashboard。
- `pages/subscription`：列表、新增、编辑、详情。
- `pages/bill`：列表、详情、标记已支付。
- `pages/statistics`：图表和排行。
- `pages/profile`：我的页和设置入口。
- `pages/settings`：分类、支付方式、预算、提醒、通知中心。
- `api`：带类型的 API 客户端模块。
- `store`：认证状态、用户信息、分类/支付方式字典。
- `components`：摘要卡片、快捷操作、订阅卡片、账单卡片、筛选栏、状态标签、空状态、确认弹层、图表面板。

### 5.3 前端 UX 规则

- 延续 UI 图的视觉方向：干净白底、青绿色主色、橙色提醒/强调色、卡片式摘要、大金额数字、底部 Tab 导航。
- 不做过度营销页或落地页。应用应直接进入登录页或已登录产品页面。
- 控件移动优先，适合拇指操作。
- 所有破坏性操作必须二次确认。
- 所有保存操作必须展示 loading、成功和失败反馈。
- 空状态需要说明下一步可做什么，并提供一个主操作。
- 所有列表 API 都应支持分页，即使第一版 UI 只加载一页。

## 6. 后端设计

### 6.1 技术栈

- Java 17。
- Spring Boot 3。
- Spring Security 或轻量 JWT 拦截器。
- MyBatis-Plus。
- MySQL 8。
- Redis，用于定时任务锁和未来缓存。
- Spring Scheduler，用于 MVP 定时任务。
- BCrypt，用于密码哈希。

### 6.2 后端模块

1. `auth`
   - 登录。
   - 退出。
   - Token 创建和校验。
   - 当前用户上下文。

2. `user`
   - 当前用户信息。
   - 我的页摘要。

3. `category`
   - 分类 CRUD。
   - 排序。
   - 图标、颜色和可选月预算。

4. `payment`
   - 支付方式 CRUD。
   - 默认支付方式唯一性。

5. `subscription`
   - 订阅 CRUD。
   - 状态流转：ACTIVE、PAUSED、CANCELLED。
   - 周期和下次扣费日期计算。

6. `bill`
   - 账单查询。
   - 标记已支付。
   - 取消。
   - 详情。
   - 可选一次性账单创建。

7. `scheduler`
   - 每日账单生成。
   - 逾期状态刷新。
   - 提醒触发。
   - 预算预警触发。

8. `notification`
   - 列表。
   - 未读数量。
   - 标记已读。
   - 全部标记已读。

9. `budget`
   - 月度总预算。
   - 可选分类预算。

10. `statistics`
   - 首页摘要。
   - 统计页数据集。

### 6.3 分层结构

采用常规单体后端结构：

- `controller`：HTTP 边界。
- `service`：业务逻辑。
- `mapper`：数据库访问。
- `entity`：持久化模型。
- `dto`：请求对象。
- `vo`：响应对象。
- `enums`：通用状态和类型定义。
- `config`：安全、Web、定时任务、MyBatis 配置。
- `common`：统一响应、错误码、异常处理、分页、用户上下文。

## 7. 数据模型

核心表：

1. `sys_user`
   - `id`、`username`、`password`、`nickname`、`avatar`、`email`、`mobile`、`status`、`created_at`、`updated_at`、`deleted`。

2. `subscription_category`
   - `id`、`user_id`、`name`、`icon`、`color`、`monthly_budget`、`sort_order`、`created_at`、`updated_at`、`deleted`。

3. `payment_method`
   - `id`、`user_id`、`name`、`type`、`is_default`、`remark`、`created_at`、`updated_at`、`deleted`。

4. `subscription`
   - `id`、`user_id`、`name`、`category_id`、`amount`、`currency`、`cycle_type`、`custom_days`、`start_date`、`next_billing_date`、`billing_day`、`payment_method_id`、`auto_renew`、`status`、`remark`、`created_at`、`updated_at`、`deleted`。

5. `bill_record`
   - `id`、`user_id`、`subscription_id`、`bill_name`、`amount`、`currency`、`due_date`、`paid_date`、`payment_method_id`、`status`、`remark`、`created_at`、`updated_at`、`deleted`。

6. `reminder_rule`
   - `id`、`user_id`、`target_type`、`target_id`、`remind_days_before`、`channel`、`enabled`、`created_at`、`updated_at`、`deleted`。

7. `notification_record`
   - `id`、`user_id`、`type`、`target_type`、`target_id`、`title`、`content`、`read_status`、`send_status`、`remind_date`、`created_at`、`updated_at`、`deleted`。

8. `budget`
   - `id`、`user_id`、`budget_type`、`category_id`、`amount`、`period`、`start_date`、`end_date`、`enabled`、`created_at`、`updated_at`、`deleted`。

推荐约束：

- `bill_record`：订阅账单使用 `subscription_id + due_date` 唯一约束。
- `notification_record`：使用 `user_id + target_type + target_id + type + remind_date` 唯一约束。
- `payment_method`：同一用户只能有一个默认支付方式，在 service 事务中保证。
- 所有业务查询都必须包含 `user_id`。

## 8. 核心业务规则

### 8.1 金额指标

- 本月预计支出：当前月份所有账单，包含 PENDING 和 PAID，排除 CANCELLED。
- 本月已支付：当前月份 PAID 账单。
- 本月待支付：当前月份 PENDING 账单。
- 年度累计支出：当前年份 PAID 账单。
- 预算使用率：本月已支付金额 / 月度预算金额 * 100。
- 即将到期订阅：未来 7 天内 `next_billing_date` 到期的 ACTIVE 订阅。

### 8.2 周期计算

支持周期：

- MONTHLY：加 1 个月。
- QUARTERLY：加 3 个月。
- HALF_YEARLY：加 6 个月。
- YEARLY：加 1 年。
- CUSTOM_DAYS：加配置的自定义天数。
- ONCE：不再生成下一周期。

月末规则：

如果用户选择 31 日，而目标月份没有 31 日，则取目标月份最后一天。保留 `billing_day = 31`，用于保存用户的原始扣费日意图。

### 8.3 状态规则

订阅状态：

- ACTIVE：参与账单生成。
- PAUSED：不生成新账单，保留历史。
- CANCELLED：不生成新账单，保留历史。

账单状态：

- PENDING：待支付。
- PAID：用户已支付。
- OVERDUE：已逾期且未支付。
- CANCELLED：已取消，并从支出指标中排除。

### 8.4 幂等性

周期账单生成必须可以安全重复执行。

规则：

- 使用每日 Redis 锁，例如 `bill_generate_lock:yyyy-MM-dd`。
- 同时依赖数据库唯一约束 `subscription_id + due_date`。
- 如果定时任务在生成账单后、更新 `next_billing_date` 前崩溃，下次运行不得创建重复账单。
- 通知生成必须按目标和提醒日期唯一。

## 9. API 边界

具体接口命名可以在接口设计阶段细化。MVP 需要以下 API 组：

- `POST /auth/login`
- `POST /auth/logout`
- `GET /users/me`
- `GET /home/dashboard`
- `GET /categories`
- `POST /categories`
- `PUT /categories/{id}`
- `DELETE /categories/{id}`
- `GET /payment-methods`
- `POST /payment-methods`
- `PUT /payment-methods/{id}`
- `DELETE /payment-methods/{id}`
- `POST /payment-methods/{id}/default`
- `GET /subscriptions`
- `POST /subscriptions`
- `GET /subscriptions/{id}`
- `PUT /subscriptions/{id}`
- `POST /subscriptions/{id}/pause`
- `POST /subscriptions/{id}/resume`
- `POST /subscriptions/{id}/cancel`
- `DELETE /subscriptions/{id}`
- `GET /bills`
- `GET /bills/{id}`
- `POST /bills/{id}/mark-paid`
- `POST /bills/{id}/cancel`
- `GET /notifications`
- `GET /notifications/unread-count`
- `POST /notifications/{id}/read`
- `POST /notifications/read-all`
- `GET /budgets/current`
- `PUT /budgets/current`
- `GET /statistics/overview`
- `GET /statistics/category-share`
- `GET /statistics/monthly-trend`
- `GET /statistics/top-spending`

## 10. 数据流

### 10.1 添加订阅

1. 用户打开添加订阅页。
2. 前端加载分类和支付方式。
3. 用户提交订阅表单。
4. 后端校验必填字段、金额、周期、日期、分类归属和支付方式归属。
5. 后端在一个事务中保存订阅和提醒规则。
6. 前端返回订阅列表并刷新数据。

### 10.2 生成账单

1. 定时任务每日执行。
2. 后端获取 Redis 锁。
3. 后端扫描 `next_billing_date <= today` 的 ACTIVE 订阅。
4. 后端检查是否已存在 `subscription_id + due_date` 对应账单。
5. 如果不存在，则创建 PENDING 账单。
6. 后端计算并更新下次扣费日期。
7. 在适用情况下，后端创建到期提醒通知。

### 10.3 标记账单已支付

1. 用户点击标记已支付。
2. 前端展示确认弹层或支付表单。
3. 用户确认支付日期、金额和支付方式。
4. 后端校验账单归属和状态。
5. 后端将账单更新为 PAID。
6. 前端刷新账单列表、首页和统计数据。

### 10.4 预算预警

1. 用户设置月度预算。
2. 定时任务或账单支付事件计算本月已支付金额。
3. 如果使用率达到 80% 或 100%，后端创建通知。
4. 同一预算周期内的同一阈值只能生成一条通知。

## 11. 错误处理

- 使用统一 API 响应包装。
- 使用全局异常处理，覆盖参数校验、认证、授权、业务错误和服务端错误。
- 返回适合移动端展示的业务友好错误信息。
- 如果分类或支付方式已被使用，禁止删除，除非实现替换逻辑。
- 即使 ID 存在，也必须拒绝跨用户操作。
- 拒绝非法状态流转，例如将 CANCELLED 账单标记为 PAID。
- 拒绝负数或零金额，除非未来明确支持退款功能。

## 12. 测试策略

后端测试：

- 周期日期计算，尤其是月末场景。
- 周期账单生成幂等性。
- 用户数据隔离。
- 标记支付状态流转。
- 默认支付方式唯一性。
- 首页指标计算。
- 预算预警唯一性。

前端测试/人工检查：

- 登录和 Token 持久化。
- 底部 Tab 导航。
- 添加订阅流程。
- 订阅暂停、恢复、取消。
- 账单筛选和标记支付流程。
- 标记支付后首页数据变化。
- 统计图表在空数据和非空数据下都能渲染。
- 通知已读状态。

集成验收：

- 用户可以登录。
- 用户可以创建分类和支付方式。
- 用户可以创建订阅。
- 后端可以生成待支付账单。
- 用户可以标记账单已支付。
- 首页和统计随之更新。
- 未来 7 天即将到期订阅可以展示。
- 站内通知可以查看并标记已读。

## 13. 开发顺序

1. 数据库设计和接口文档。
2. 后端项目骨架和公共基础设施。
3. 认证和用户上下文。
4. 分类和支付方式模块。
5. 订阅模块。
6. 账单模块和周期生成。
7. 首页 Dashboard。
8. 通知和提醒模块。
9. 统计模块。
10. 前端项目骨架和共享 UI 组件。
11. 按 Tab 实现前端页面：登录、首页、订阅、账单、统计、我的。
12. 设置页面。
13. 端到端联调和验收测试。

## 14. 已确定决策

除非产品负责人在实现前调整，否则 MVP 固定以下决策：

- 默认币种是 CNY。
- 第一种认证方式是账号密码。
- 第一种通知渠道是站内通知。
- 定时任务使用 Spring Scheduler，不使用 XXL-JOB。
- 后端是 Spring Boot 单体应用。
- 前端使用 uni-app，兼容 App 和微信小程序。
- 图表使用兼容微信小程序的图表库。

## 15. 验收标准

满足以下条件时，MVP 可验收：

- 用户可以登录并进入应用。
- 五个底部 Tab 均可访问，并且视觉风格与提供的 UI 图一致。
- 用户可以创建分类和支付方式。
- 用户可以创建、编辑、暂停、恢复和取消订阅。
- 后端可以根据订阅生成待支付账单。
- 用户可以按月份和状态查看账单。
- 用户可以将账单标记为已支付。
- 账单支付后，首页和统计数据会更新。
- 可以展示未来 7 天即将到期的订阅。
- 可以生成、查看站内通知，并标记已读。
- 所有业务数据按用户隔离。
- 重复执行定时任务不会创建重复账单或重复通知。
