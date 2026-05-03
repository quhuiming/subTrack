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
