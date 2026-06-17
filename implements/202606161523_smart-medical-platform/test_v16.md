# R16 测试记录

## 单元与上下文测试

新增 `medical-record-service` 测试：

- `MedicalRecordApplicationServiceTest`
  - 创建/更新 AI 病历草稿
  - AI final 写回草稿但不创建正式病历
  - 医生确认保存正式病历
  - 兼容 list/detail 与正式病历模型共用服务逻辑
  - 病案完整性检查返回 blocking/warning
  - blocking 存在时拒绝归档
  - 无 blocking 时归档并发布 `CaseArchivedEvent`
- `ServiceTokenGuardTest`
  - service token guard 校验 audience/scope
  - 内部路径、health 路径跳过 JWT，外部路径不跳过
- `MedicalRecordServiceApplicationTest`
  - Spring Boot context、Flyway、JPA repository、common Outbox repository 可加载

## 覆盖说明

R16 要求的兼容入口由 Controller 直接映射到同一 Application Service；行为测试聚焦共享服务逻辑，避免复制两套业务流程。
