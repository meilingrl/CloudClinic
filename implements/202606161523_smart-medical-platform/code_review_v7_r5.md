# 代码审查报告（v7 r5）

## 审查结果
REJECTED

## 审查依据
- 详细设计：`/root/work/implements/202606161523_smart-medical-platform/detail_v7.md`
- 实现报告：`/root/work/implements/202606161523_smart-medical-platform/code_v7.md`
- 项目根目录：`/root/work`

## 发现

### [一般] `patient-service` 设计要求的测试交付仍缺失

- **位置**：`backend-services/patient-service/src/test`
- **描述**：详细设计明确要求 `patient-service` 新增 controller、service、repository/Flyway、auth/catalog/ai 降级、安全、Knife4j/health、依赖隔离和 Maven 模块测试。本轮复核当前工作区，`backend-services/patient-service/src/test` 下没有任何测试源码，无法覆盖患者注册/profile、登录 BFF、预问诊、分诊、绑定读模型、outbox 写入、迁移脚本与安全链路等本轮核心设计契约。
- **建议**：补齐 `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient` 测试集合，至少覆盖注册写入 `PatientRegistered`、预问诊创建写入 `PatientPreConsultationCreated`、分诊完成写入 `PatientTriageCompleted`、挂号/就诊绑定写入 `PatientPreConsultationBound`、outbox 表结构与公共实体匹配、安全配置、健康检查、下游 client 降级和父 Maven 模块装配。

### [一般] `auth-service` 内部患者登录专用测试仍缺失

- **位置**：`backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth`
- **描述**：详细设计要求新增内部患者登录 Controller/Application/Security/DTO 测试，覆盖成功、拒绝和错误映射。当前测试列表中仍未见 `InternalPatientAuthController` 或 `PatientInternalLoginService` 的专用测试；已有 `AuthJwtAuthenticationFilterTest` 也不能替代 service token 放行、scope 拒绝、患者身份一致性、角色启用校验、账号状态拒绝和 refresh token 非空签发等内部患者登录链路测试。
- **建议**：补齐内部患者登录专用测试，覆盖 `/api/auth/internal/patient/login` 由 service token guard 接管、错误 scope/缺失 token 被拒绝、非患者账号或 patientId 不一致被拒绝、禁用账号被拒绝、成功响应包含非空 access token 与 refresh token，并覆盖 DTO validation 与错误映射。

## 本轮统计

| 严重程度 | 数量 |
|---------|------|
| 严重 | 0 |
| 一般 | 2 |
| 轻微 | 0 |

## 总评

r1 发现的生产主链路问题已在当前源码中体现修正：auth JWT filter 已跳过内部患者登录路径，`PatientInternalLoginService` 已补齐患者登录语义和 refresh token 签发，patient-service 的注册、预问诊创建、分诊完成、挂号/就诊绑定路径也已写入本地 outbox 事件。但详细设计把测试源码列为本轮交付范围，当前两项测试交付仍缺失，因此第五次审查仍判定为驳回。
