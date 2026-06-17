# R12 测试记录

## 覆盖项

- `PaymentSucceededEvent` / internal apply 幂等创建检查任务。
- `PaymentSucceededEvent` / internal apply 幂等创建检验任务。
- 检查任务 `accept/start/complete/final-result` 流转。
- 检验任务 `sample-collect/accept/start/complete/final-result` 流转。
- AI 初步报告保存与复核，不直接完成任务、不发布完成事件。
- 完成最终结果后写入 Outbox `MedicalTechTaskCompletedEvent`。
- service token guard 与 JWT 跳过规则。
- Spring Boot 上下文装配、Flyway 迁移、common Outbox repository 装配。

## 测试文件

- `MedicalTechApplicationServiceTest`
- `MedicalTechServiceApplicationTest`
- `ServiceTokenGuardTest`
