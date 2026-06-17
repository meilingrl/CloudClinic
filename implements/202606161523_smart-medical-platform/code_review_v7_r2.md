# 代码审查报告（v7 r2）

## 审查结果
REJECTED

## 发现

- **[一般]** `backend-services/patient-service/src/test/java` — 详细设计要求 patient-service 新增 controller、service、repository/Flyway、auth/catalog/ai 降级、安全、Knife4j/health、依赖隔离和 Maven 模块测试；当前 `patient-service` 没有 `src/test/java` 测试源码目录，无法覆盖本轮新增的 outbox 事件写入、内部绑定、登录 BFF、预问诊和安全链路。
- **[一般]** `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/**` — 详细设计要求新增内部患者登录 Controller/Application/Security/DTO 测试，覆盖成功、拒绝和错误映射；当前 auth-service 测试集中没有 `PatientInternalLoginService` 或 `InternalPatientAuthController` 的专用测试，也没有覆盖 `/api/auth/internal/patient/**` 跳过用户 JWT filter 后由 service token guard 接管的链路。

## 修改要求（仅 REJECTED 时）

1. 在 `backend-services/patient-service/src/test/java` 补齐本轮设计要求的 patient-service 测试，至少覆盖患者注册写入 `PatientRegistered` outbox、预问诊创建写入 `PatientPreConsultationCreated` outbox、分诊完成写入 `PatientTriageCompleted` outbox、挂号/就诊绑定写入 `PatientPreConsultationBound` outbox，以及 outbox 表结构与公共 `OutboxEvent` JPA 实体匹配。
2. 在 `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/**` 补齐内部患者登录测试，至少覆盖 service token 可到达 `/api/auth/internal/patient/login`、缺失/错误 scope 被拒绝、非患者账号或 patientId 不一致被拒绝、禁用账号被拒绝、成功响应包含非空 access token 和 refresh token。

## 总评

r1 中的主流程缺陷已在当前源码中修正：auth JWT filter 已跳过内部患者登录路径，内部患者登录已补齐账号状态、患者身份、角色启用和 refresh token 签发，patient-service 业务事务也已写入本地 outbox 事件。当前剩余问题是测试交付未达到详细设计要求，属于明确设计偏离，因此本轮驳回。
