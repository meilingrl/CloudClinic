# R15 测试记录

## 覆盖范围

- `PharmacyApplicationServiceTest`
  - `PrescriptionPaidEvent` 等价 apply 创建 `WAITING` 待发药记录。
  - 重复 apply 按 `prescriptionId` 幂等返回既有记录，不重复保存。
  - 待发药队列默认返回活跃状态，并支持状态过滤。
  - 配药状态流转到 `PREPARED`。
  - 发药状态流转到 `DISPENSED`。
  - 发药完成后写入 Outbox `DispenseCompletedEvent`。
  - 非法状态流转拒绝。
  - 患者本人查询缺少患者身份时拒绝。
- `PharmacyServiceApplicationTest`
  - H2 + Flyway + JPA 装配启动。
  - 本服务 JPA Repository 与 common-lib Repository 扫描生效。
- `ServiceTokenGuardTest`
  - audience=`pharmacy-service` 且 scope=`pharmacy.prescription-paid.apply` 的 service token 通过。
  - 错误 audience 拒绝。
  - 内部接口、health、文档路径跳过 JWT，外部药房路径不跳过 JWT。
