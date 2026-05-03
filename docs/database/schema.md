# SubTrack Database Schema

## 公共约定

- 主键：`BIGINT`，后端使用 MyBatis-Plus `ASSIGN_ID`。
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
