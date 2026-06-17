# R15 任务：pharmacy-service 骨架 + 发药

## 目标

创建 `pharmacy-service`（端口 `8110`，schema `his_pharmacy`），实现处方支付后经 `PrescriptionPaidEvent` 创建待发药记录，并支持药房待发药队列、配药、发药和发药完成事件。

## 范围

- 新增 Maven 子模块 `backend-services/pharmacy-service/`。
- 沿用 Spring MVC + Spring Data JPA + Flyway + Knife4j + common-lib 模式。
- 提供药房端入口：
  - `GET /api/pharmacy/dispense-orders`
  - `GET /api/pharmacy/queue`
  - `GET /api/pharmacy/dispense-orders/{orderId}`
  - `GET /api/pharmacy/dispense-orders/mine`
  - `POST /api/pharmacy/dispense-orders/{orderId}/prepare`
  - `POST /api/pharmacy/dispense-orders/{orderId}/dispense`
- 内部入口 `POST /api/internal/pharmacy/prescription-paid-events` 使用 service token guard。
- 仅通过 `PrescriptionPaidEvent` 等价 apply 创建待发药记录；不直接消费 `PaymentSucceededEvent(PRESCRIPTION)` 建单。
- 发药完成后写入 Outbox `DispenseCompletedEvent`。

## 非目标

- 本轮不实现退药；退药归属 R19。
- 本轮不实现真实消息中间件消费器，只提供可由 outbox relay 或内部调用触发的幂等 apply 边界。
