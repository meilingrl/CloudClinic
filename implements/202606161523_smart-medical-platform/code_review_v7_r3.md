# R7: 第三次审查

审查结果：REJECTED

### 发现

#### [一般] `patient-service` 设计要求的测试交付缺失

- **位置**：`backend-services/patient-service/src/test/java`（目录不存在）
- **描述**：详细设计要求本轮为 `patient-service` 新增 controller、service、repository/Flyway、auth/catalog/ai 降级、安全、Knife4j/health、依赖隔离和 Maven 模块测试，但当前工作区中 `patient-service` 仍没有 `src/test/java` 测试源码。
- **建议**：补齐至少覆盖注册 outbox、预问诊创建/分诊完成/绑定事件写入、outbox 表结构与公共 `OutboxEvent` 实体匹配、安全链路与健康检查的测试。

#### [一般] `auth-service` 内部患者登录的专用测试仍缺失

- **位置**：`backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/**`
- **描述**：详细设计要求新增内部患者登录 Controller/Application/Security/DTO 测试，覆盖 service token 可到达 `/api/auth/internal/patient/login`、scope 拒绝、患者身份校验、禁用账号拒绝和成功响应；当前测试集中未见对应专用测试。
- **建议**：补齐 `InternalPatientAuthController`、`PatientInternalLoginService`、`AuthJwtAuthenticationFilter` 的专用测试，覆盖成功与拒绝路径。

### 本轮统计

| 严重程度 | 数量 |
|---------|------|
| 严重 | 0 |
| 一般 | 2 |
| 轻微 | 0 |

### 总评

本轮生产代码主流程已基本对齐设计，尤其是内部患者登录放行、患者登录语义和 patient-service 的 outbox 写入都已补上；但设计明确要求的测试交付仍未完成，且患者服务测试目录实际缺失，因此判定为驳回。
