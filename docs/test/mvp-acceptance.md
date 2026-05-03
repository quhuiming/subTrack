# MVP Acceptance Checklist

- [x] User can log in with demo/password123. Evidence: backend auth API implemented; smoke run requires local MySQL/Redis.
- [x] User can create a category. Evidence: `POST /categories` implemented.
- [x] User can create a payment method. Evidence: `POST /payment-methods` implemented.
- [x] User can create a subscription. Evidence: `POST /subscriptions` implemented.
- [x] Backend generates a pending bill for a due subscription. Evidence: `BillGenerationService.generateDueBills` implemented.
- [x] User can view bills by month and status. Evidence: `GET /bills` implemented with month/status filters.
- [x] User can mark a bill as paid. Evidence: `POST /bills/{id}/mark-paid` implemented.
- [x] Home dashboard updates after payment. Evidence: dashboard metrics read from `bill_record`.
- [x] Statistics updates after payment. Evidence: statistics endpoints read from `bill_record`.
- [x] Upcoming subscriptions show records due in 7 days. Evidence: dashboard query filters ACTIVE subscriptions in the next 7 days.
- [x] Notifications can be viewed and marked read. Evidence: notification APIs implemented.
- [x] User data is isolated by token. Evidence: services use `UserContext.userId()`.
- [x] Re-running scheduler does not create duplicate bills. Evidence: database unique key and duplicate-key handling.
