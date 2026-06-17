# R15 设计细节

## 服务边界

`pharmacy-service` 是药房发药事实源。它不关心收费支付原始事实，只接受 `prescription-service` 派生出的 `PrescriptionPaidEvent`，据此创建待发药记录并保存处方药品快照。发药完成后通过 Outbox 发布 `DispenseCompletedEvent`，供后续病历归档完整性检查等服务使用。

## 核心模型

- `DispenseOrder`：发药单主表，包含 `prescriptionId`、`prescriptionNo`、就诊/患者/医生/科室快照、支付快照、配药人、发药人和状态。
- `DispenseItem`：发药药品明细，保存药品、用法用量、数量、单价、金额和备注快照。
- `DispenseStatus`：状态为 `WAITING`、`PREPARING`、`PREPARED`、`DISPENSED`。

## 关键规则

- 内部 `PrescriptionPaidEvent` apply 按 `prescriptionId` 幂等；已有发药单时直接返回既有记录，不重复建单或重复保存明细。
- 默认队列只返回 `WAITING`、`PREPARING`、`PREPARED`，可按指定状态过滤。
- 配药允许从 `WAITING` 或 `PREPARING` 进入 `PREPARED`，记录 `preparedByStaffId` 和 `preparedAt`。
- 发药只允许从 `PREPARED` 进入 `DISPENSED`，记录 `dispensedByStaffId` 和 `dispensedAt`。
- 非法状态流转以 `STATE_CONFLICT` 拒绝。
- 发药完成写入 Outbox：`eventType=DispenseCompletedEvent`、`aggregateType=DispenseOrder`、`routingKey=pharmacy.dispense.completed.v1`。

## API

- `GET /api/pharmacy/dispense-orders?status=WAITING`
- `GET /api/pharmacy/queue?status=PREPARED`
- `GET /api/pharmacy/dispense-orders/{orderId}`
- `GET /api/pharmacy/dispense-orders/mine`
- `POST /api/pharmacy/dispense-orders/{orderId}/prepare`
- `POST /api/pharmacy/dispense-orders/{orderId}/dispense`
- `POST /api/internal/pharmacy/prescription-paid-events`

## 安全

- 外部 `/api/pharmacy/**` 走 JWT 解析和 `CurrentUserHolder`。
- 内部 `/api/internal/pharmacy/**` 跳过 JWT，但必须携带 audience=`pharmacy-service` 且 scope=`pharmacy.prescription-paid.apply` 的 service token。
- health、Knife4j、OpenAPI 路径沿用现有 MVC 服务跳过规则。
