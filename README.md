# Open API Sign Demo

一个基于 `Spring Boot + MySQL + Redis` 的开放平台接口签名防重放示例项目。

它演示了开放平台里最常见的一套安全校验链路：

- `appKey`：识别接入方
- `token`：确认调用身份
- `timestamp`：校验请求时效
- `nonce`：防止重放攻击
- `sign`：防止参数或请求体被篡改
- `partnerRequestNo`：业务幂等

## Features

- 提供真实 HTTP 接口：`POST /open-api/refund`
- MySQL 存储接入方配置和退款记录
- Redis 存储 `nonce`，防止重复请求
- 支持 `local` profile，在 Redis 未启动时切换为内存版防重放
- 提供完整学习文档
- 提供 Postman collection 和 environment
- 提供客户端签名示例代码

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Spring Data Redis
- MySQL 8

## Default Local Config

项目默认本地配置如下：

- MySQL: `127.0.0.1:13306`
- username: `root`
- password: `password`
- database: `open_api_sign_demo`
- Redis: `127.0.0.1:6379`
- App URL: `http://127.0.0.1:8080`

默认初始化的演示接入方：

- `appKey`: `demo-app`
- `appSecret`: `demo-secret-123456`
- `token`: `token-partner-A`

## Signature Rule

签名串规则：

```text
HTTP_METHOD
PATH
APP_KEY
TOKEN
TIMESTAMP
NONCE
BODY_SHA256
```

然后使用：

```text
HmacSHA256(appSecret, canonicalString)
```

请求体会先做稳定化，再计算 `BODY_SHA256`，避免 JSON 字段顺序变化导致验签失败。

## API Example

请求头：

```http
POST /open-api/refund
Content-Type: application/json
appKey: demo-app
token: token-partner-A
timestamp: 1713772800000
nonce: 7be3dca3-2194-4d91-8c75-e795ebf8a6d7
sign: xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
```

请求体：

```json
{
  "orderNo": "ORDER-20260422-1001",
  "partnerRequestNo": "PARTNER-REQ-1001",
  "refundAmountFen": 1999,
  "reason": "user cancel"
}
```

成功响应：

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "Refund request accepted",
  "data": {
    "refundNo": "RF20260422093000123456",
    "orderNo": "ORDER-20260422-1001",
    "partnerRequestNo": "PARTNER-REQ-1001",
    "refundAmountFen": 1999,
    "status": "ACCEPTED"
  }
}
```

## Run

Redis 已启动时：

```bash
mvn spring-boot:run
```

Redis 未启动时：

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

运行测试：

```bash
mvn test
```

## Docs

学习文档：

- [docs/学习文档.md](./docs/%E5%AD%A6%E4%B9%A0%E6%96%87%E6%A1%A3.md)

Postman：

- [postman/OpenAPI-Sign-Demo.postman_collection.json](./postman/OpenAPI-Sign-Demo.postman_collection.json)
- [postman/OpenAPI-Sign-Demo.postman_environment.json](./postman/OpenAPI-Sign-Demo.postman_environment.json)

## Important Files

- `src/main/java/com/example/openapi/demo/OpenApiSignDemoApplication.java`
- `src/main/java/com/example/openapi/demo/controller/OpenApiRefundController.java`
- `src/main/java/com/example/openapi/demo/service/OpenApiSecurityService.java`
- `src/main/java/com/example/openapi/demo/service/RefundApplicationService.java`
- `src/main/java/com/example/openapi/demo/security/RedisNonceStore.java`
- `src/main/java/com/example/openapi/demo/client/OpenApiClientSigner.java`
- `src/main/resources/application.yml`
- `src/main/resources/schema.sql`
- `src/main/resources/data.sql`
