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

## Verification

```powershell
cd backend
mvn test
cd ..\frontend
npm run typecheck
npm run build:h5
```
