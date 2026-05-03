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

INSERT INTO sys_user (id, username, password, nickname, avatar, email, mobile, status, created_at, updated_at, deleted)
VALUES (1, 'demo', '$2a$10$E4ioZ0F72rlgdOUxuamm1emae778go43LPwly/hUJfiMOtOcCAo0S', '林然', NULL, NULL, NULL, 'ACTIVE', NOW(), NOW(), 0);
