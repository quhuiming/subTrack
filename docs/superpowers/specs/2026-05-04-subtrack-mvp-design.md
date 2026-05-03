# SubTrack MVP Design

Date: 2026-05-04
Status: Approved design draft
Source inputs:
- `prd/SubTrack_PRD_产品需求文档.docx`
- `ui/ChatGPT Image 2026年5月4日 00_21_08.png`
- `ui/ChatGPT Image 2026年5月4日 00_21_19.png`
- `ui/ChatGPT Image 2026年5月4日 00_21_21.png`
- `ui/ChatGPT Image 2026年5月4日 00_21_26.png`
- `ui/ChatGPT Image 2026年5月4日 00_26_57.png`

## 1. Product Goal

SubTrack is a personal subscription and recurring bill management app. The MVP must deliver the full core loop:

Add subscription -> generate recurring bills -> remind before due date -> mark paid -> update dashboard and statistics.

The first implementation target is a full frontend and backend loop:

- Frontend: App / WeChat Mini Program with uni-app.
- Backend: Spring Boot monolith.
- Database: MySQL.
- Optional infrastructure: Redis for scheduler locking and future cache extension.

The MVP should be truly usable, but not broad. It should prefer complete core behavior over advanced financial features.

## 2. Recommended MVP Approach

Use the complete but controlled core-loop approach.

This means all five primary tabs from the UI mockups are implemented:

- Home
- Subscriptions
- Bills
- Statistics
- Profile

Each tab should be functional, backed by real APIs and persisted data. Non-core settings and future report features can appear as disabled or simple placeholder entries only when they are needed to match the navigation structure.

Rejected alternatives:

- Bill-first version: faster, but misses much of the intended product experience.
- Frontend-first prototype: visually impressive, but weakens the core business correctness and causes backend rework later.

## 3. MVP Scope

### 3.1 P0 Features

P0 features are required for the MVP to be accepted.

1. Account authentication
   - Username/password login.
   - Logout.
   - Current user profile.
   - Token-based authentication.
   - User-level data isolation for every business API.

2. Home dashboard
   - Monthly expected expense.
   - Monthly paid amount.
   - Pending bill count.
   - Upcoming subscription count.
   - Budget usage rate.
   - Upcoming subscriptions, limited to 3 by default.
   - Recent bills, limited to 3 by default.

3. Subscription management
   - Create, edit, list, detail, pause, resume, cancel, and delete where appropriate.
   - Search by keyword.
   - Filter by category, status, auto-renew, and due state.
   - Record amount, cycle, next billing date, payment method, auto-renew flag, reminder rule, and notes.

4. Bill management
   - Monthly bill list.
   - Tabs for pending, paid, and all.
   - Mark bill as paid.
   - Cancel bill.
   - Bill detail.
   - Optional one-time bill creation if it can be implemented without slowing core subscription billing.

5. Recurring bill generation
   - Daily scheduled scan.
   - Generate pending bills for active subscriptions whose `next_billing_date <= today`.
   - Update subscription `next_billing_date` after generation.
   - Idempotent generation by `subscription_id + due_date`.

6. In-app notification
   - Notification list.
   - Unread count.
   - Mark one as read.
   - Mark all as read.
   - Due-date reminder notifications.

7. Statistics
   - Monthly total expense.
   - Annual cumulative expense.
   - Budget usage rate.
   - Category spending share.
   - Recent 12-month spending trend.
   - Top 5 subscriptions or bills by spending.

8. Basic configuration
   - Category management.
   - Payment method management.
   - Monthly budget setting.
   - Reminder setting.

### 3.2 P1 Features

P1 features should be included if they are cheap after the P0 foundation is in place.

- Category budget.
- Default payment method.
- Basic notification preference.
- Basic user profile editing.
- Lightweight subscription detail with bill history.
- Budget warning at 80 percent and 100 percent.

### 3.3 Out of Scope For MVP

The MVP will not implement:

- WeChat login.
- SMS login.
- Third-party OAuth.
- Real payment, payment collection, or bank deduction.
- Alipay, WeChat Pay, or bank card integrations.
- Real-time multi-currency exchange rates.
- OCR invoice recognition.
- SMS, email, or receipt parsing.
- Full personal finance bookkeeping.
- Microservices.
- Admin backend.
- MinIO attachments.
- Excel import/export.
- Annual report generation.
- Data backup and restore.
- App local push notification.
- WeChat subscription messages.
- AI subscription review.

The profile page may show entries for some future features as non-blocking navigation placeholders, but they must not be required for MVP acceptance.

## 4. Information Architecture

### 4.1 Bottom Tabs

1. Home
   - Overview and quick actions.
   - Monthly spending summary.
   - Budget usage.
   - Upcoming subscriptions.
   - Recent bills.

2. Subscriptions
   - Search and filter.
   - Subscription cards.
   - Status and auto-renew badges.
   - Inline actions: edit, bill history, pause/resume, cancel.
   - Floating add button.

3. Bills
   - Month selector.
   - Status tabs.
   - Type and quick filters.
   - Bill cards.
   - Mark as paid action.
   - Monthly bill summary.

4. Statistics
   - Month/year switch.
   - Total and annual summary cards.
   - Budget usage card.
   - Category share chart.
   - 12-month trend.
   - Top spending ranking.

5. Profile
   - User summary.
   - Managed subscription count.
   - Monthly expected expense.
   - Configuration entries.
   - Data/security/system entries.

### 4.2 MVP Page List

Required pages:

1. Login page.
2. Home dashboard.
3. Subscription list.
4. Add subscription.
5. Edit subscription.
6. Subscription detail.
7. Bill list.
8. Bill detail.
9. Mark paid confirmation page or modal.
10. Statistics page.
11. Profile page.
12. Category management.
13. Add/edit category.
14. Payment method management.
15. Add/edit payment method.
16. Budget setting.
17. Reminder setting.
18. Notification center.

Simplification allowed:

- Subscription detail may only show core fields and bill history.
- Bill detail may only show bill fields, status, payment info, and notes.
- Reminder setting may only manage default reminder days.
- Data/report/security entries in Profile may be visible but not functional.

## 5. Frontend Design

### 5.1 Stack

- uni-app.
- Vue 3.
- TypeScript.
- Pinia or a small store module for auth and dictionary data.
- Request wrapper around `uni.request`.
- Chart library compatible with WeChat Mini Program and App, preferably uCharts or equivalent.

### 5.2 Frontend Modules

- `pages/login`: authentication.
- `pages/home`: dashboard.
- `pages/subscription`: list, create, edit, detail.
- `pages/bill`: list, detail, mark paid.
- `pages/statistics`: charts and rankings.
- `pages/profile`: profile and settings entry.
- `pages/settings`: category, payment method, budget, reminder, notification center.
- `api`: typed API client modules.
- `store`: auth state, user info, category/payment dictionaries.
- `components`: summary card, quick action, subscription card, bill card, filter bar, status badge, empty state, confirm modal, chart panel.

### 5.3 Frontend UX Rules

- Preserve the visual direction in the provided UI mockups: clean white background, teal primary color, orange warning/accent, card-based summaries, large monetary figures, and bottom tab navigation.
- Do not overbuild landing or marketing screens. The app should open directly into login or the authenticated product.
- Keep controls mobile-first and thumb-friendly.
- Every destructive action requires confirmation.
- Every save action must show loading and success/failure feedback.
- Empty states should explain what the user can do next, with one primary action.
- All list APIs should support pagination even if the first UI only loads one page.

## 6. Backend Design

### 6.1 Stack

- Java 17.
- Spring Boot 3.
- Spring Security or lightweight JWT interceptor.
- MyBatis-Plus.
- MySQL 8.
- Redis for scheduler lock and future caching.
- Spring Scheduler for MVP scheduled jobs.
- BCrypt for password hashing.

### 6.2 Backend Modules

1. `auth`
   - Login.
   - Logout.
   - Token creation and validation.
   - Current user context.

2. `user`
   - Current user info.
   - Profile summary.

3. `category`
   - Category CRUD.
   - Sort order.
   - Icon, color, and optional monthly budget.

4. `payment`
   - Payment method CRUD.
   - Default payment method invariant.

5. `subscription`
   - Subscription CRUD.
   - Status transitions: ACTIVE, PAUSED, CANCELLED.
   - Cycle and next billing date calculation.

6. `bill`
   - Bill query.
   - Mark paid.
   - Cancel.
   - Detail.
   - Optional one-time bill creation.

7. `scheduler`
   - Daily bill generation.
   - Overdue refresh.
   - Reminder trigger.
   - Budget warning trigger.

8. `notification`
   - List.
   - Unread count.
   - Mark read.
   - Mark all read.

9. `budget`
   - Monthly total budget.
   - Optional category budget.

10. `statistics`
   - Dashboard summary.
   - Statistics page datasets.

### 6.3 Layering

Use a conventional single-service backend structure:

- `controller`: HTTP boundary.
- `service`: business logic.
- `mapper`: database access.
- `entity`: persistence models.
- `dto`: request objects.
- `vo`: response objects.
- `enums`: shared state and type definitions.
- `config`: security, web, scheduler, MyBatis configuration.
- `common`: response wrapper, error codes, exception handling, pagination, user context.

## 7. Data Model

Core tables:

1. `sys_user`
   - `id`, `username`, `password`, `nickname`, `avatar`, `email`, `mobile`, `status`, `created_at`, `updated_at`, `deleted`.

2. `subscription_category`
   - `id`, `user_id`, `name`, `icon`, `color`, `monthly_budget`, `sort_order`, `created_at`, `updated_at`, `deleted`.

3. `payment_method`
   - `id`, `user_id`, `name`, `type`, `is_default`, `remark`, `created_at`, `updated_at`, `deleted`.

4. `subscription`
   - `id`, `user_id`, `name`, `category_id`, `amount`, `currency`, `cycle_type`, `custom_days`, `start_date`, `next_billing_date`, `billing_day`, `payment_method_id`, `auto_renew`, `status`, `remark`, `created_at`, `updated_at`, `deleted`.

5. `bill_record`
   - `id`, `user_id`, `subscription_id`, `bill_name`, `amount`, `currency`, `due_date`, `paid_date`, `payment_method_id`, `status`, `remark`, `created_at`, `updated_at`, `deleted`.

6. `reminder_rule`
   - `id`, `user_id`, `target_type`, `target_id`, `remind_days_before`, `channel`, `enabled`, `created_at`, `updated_at`, `deleted`.

7. `notification_record`
   - `id`, `user_id`, `type`, `target_type`, `target_id`, `title`, `content`, `read_status`, `send_status`, `remind_date`, `created_at`, `updated_at`, `deleted`.

8. `budget`
   - `id`, `user_id`, `budget_type`, `category_id`, `amount`, `period`, `start_date`, `end_date`, `enabled`, `created_at`, `updated_at`, `deleted`.

Recommended constraints:

- `bill_record`: unique `subscription_id + due_date` for subscription bills.
- `notification_record`: unique `user_id + target_type + target_id + type + remind_date`.
- `payment_method`: only one default method per user. Enforce in service transaction.
- All business queries must include `user_id`.

## 8. Core Business Rules

### 8.1 Amount Metrics

- Monthly expected expense: all current-month bills, including PENDING and PAID, excluding CANCELLED.
- Monthly paid: current-month PAID bills.
- Monthly pending: current-month PENDING bills.
- Annual cumulative expense: current-year PAID bills.
- Budget usage rate: monthly paid amount / monthly budget amount * 100.
- Upcoming subscriptions: ACTIVE subscriptions with `next_billing_date` within the next 7 days.

### 8.2 Cycle Calculation

Supported cycles:

- MONTHLY: add 1 month.
- QUARTERLY: add 3 months.
- HALF_YEARLY: add 6 months.
- YEARLY: add 1 year.
- CUSTOM_DAYS: add configured custom days.
- ONCE: does not generate another cycle.

Month-end rule:

If a user chooses day 31 and the target month has no day 31, use the target month's last day. Keep `billing_day = 31` to preserve the user's original intent for future months.

### 8.3 Status Rules

Subscription statuses:

- ACTIVE: participates in bill generation.
- PAUSED: does not generate new bills, keeps history.
- CANCELLED: does not generate new bills, keeps history.

Bill statuses:

- PENDING: waiting for payment.
- PAID: paid by user.
- OVERDUE: past due and unpaid.
- CANCELLED: cancelled and excluded from spending metrics.

### 8.4 Idempotency

Recurring bill generation must be safe to run repeatedly.

Rules:

- Use a daily Redis lock such as `bill_generate_lock:yyyy-MM-dd`.
- Also rely on database uniqueness for `subscription_id + due_date`.
- If the scheduler crashes after generating a bill but before updating `next_billing_date`, the next run must not create a duplicate bill.
- Notification generation must be unique per target and remind date.

## 9. API Boundary

The exact endpoint names can be refined during interface design. The MVP needs these API groups:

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

## 10. Data Flow

### 10.1 Add Subscription

1. User opens add subscription page.
2. Frontend loads categories and payment methods.
3. User submits subscription form.
4. Backend validates required fields, amount, cycle, dates, category ownership, and payment method ownership.
5. Backend saves subscription and reminder rule in one transaction.
6. Frontend returns to subscription list and refreshes data.

### 10.2 Generate Bills

1. Scheduler runs daily.
2. Backend obtains Redis lock.
3. Backend scans ACTIVE subscriptions with `next_billing_date <= today`.
4. Backend checks if bill already exists for `subscription_id + due_date`.
5. Backend creates PENDING bill if missing.
6. Backend calculates and updates next billing date.
7. Backend creates due reminder notification when applicable.

### 10.3 Mark Bill Paid

1. User taps mark paid.
2. Frontend shows confirmation or payment form.
3. User confirms payment date, amount, and payment method.
4. Backend validates bill ownership and status.
5. Backend updates bill to PAID.
6. Frontend refreshes bill list, dashboard, and statistics.

### 10.4 Budget Warning

1. User sets monthly budget.
2. Scheduler or bill-paid event calculates monthly paid amount.
3. If usage reaches 80 percent or 100 percent, backend creates a notification.
4. Same threshold in the same budget period can only generate one notification.

## 11. Error Handling

- Use a unified API response wrapper.
- Use global exception handling for validation, authentication, authorization, business errors, and server errors.
- Return business-friendly messages for mobile UI display.
- Prevent deleting categories or payment methods that are already used unless replacement behavior is implemented.
- Reject operations across users even if an ID exists.
- Reject invalid status transitions, such as marking CANCELLED bills as PAID.
- Reject negative or zero amounts unless a future refund feature explicitly allows them.

## 12. Testing Strategy

Backend tests:

- Cycle date calculation, especially month-end cases.
- Recurring bill generation idempotency.
- User data isolation.
- Mark paid status transition.
- Default payment method invariant.
- Dashboard metric calculation.
- Budget warning uniqueness.

Frontend tests/manual checks:

- Login and token persistence.
- Bottom tab navigation.
- Add subscription flow.
- Subscription pause/resume/cancel.
- Bill filtering and mark paid flow.
- Dashboard values after mark paid.
- Statistics charts render with empty and non-empty data.
- Notification read state.

Integration acceptance:

- A user can log in.
- A user can create category and payment method.
- A user can create a subscription.
- Backend can generate a pending bill.
- User can mark the bill paid.
- Home and statistics update accordingly.
- Upcoming subscriptions appear for the next 7 days.
- In-app notifications can be viewed and marked read.

## 13. Development Order

1. Database design and interface document.
2. Backend project skeleton and common infrastructure.
3. Authentication and user context.
4. Category and payment method modules.
5. Subscription module.
6. Bill module and recurring generation.
7. Home dashboard.
8. Notification and reminder module.
9. Statistics module.
10. Frontend project skeleton and shared UI components.
11. Frontend pages by tab: login, home, subscription, bill, statistics, profile.
12. Settings pages.
13. End-to-end integration and acceptance testing.

## 14. Open Decisions

The following decisions are fixed for MVP unless the product owner changes them before implementation:

- Default currency is CNY.
- The first auth method is username/password.
- The first notification channel is in-app notification.
- Scheduler uses Spring Scheduler, not XXL-JOB.
- Backend is a Spring Boot monolith.
- Frontend uses uni-app for App and WeChat Mini Program compatibility.
- Charts can use a Mini Program-compatible chart library.

## 15. Acceptance Criteria

The MVP is accepted when:

- The user can log in and enter the app.
- The five bottom tabs are accessible and visually aligned with the supplied UI mockups.
- The user can create category and payment method records.
- The user can create, edit, pause, resume, and cancel subscriptions.
- The backend can generate pending bills from subscriptions.
- The user can view bills by month and status.
- The user can mark a bill as paid.
- Dashboard and statistics data update after bill payment.
- Upcoming subscriptions for the next 7 days are shown.
- In-app notifications are generated, listed, and marked read.
- All business data is isolated by user.
- Duplicate bills and duplicate notifications are not created by repeated scheduler execution.
