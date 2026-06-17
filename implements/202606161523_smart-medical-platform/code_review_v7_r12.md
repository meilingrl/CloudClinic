# 代码审查报告（v7 r12）

## 审查结果
REJECTED

## 发现

- **[一般]** `backend-services/patient-service/src/test/java` — 详细设计将 patient-service 的 controller、service、repository/Flyway、auth/catalog/ai 降级、安全、Knife4j/health、依赖隔离和 Maven 模块测试列为本轮源码交付范围，但当前目录不存在，`patient-service` 没有任何测试源码覆盖这些新增业务和集成边界。
- **[一般]** `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/**/*Patient*Login*.java` — 详细设计要求新增内部患者登录 Controller/Application/Security/DTO 专用测试，当前仅发现 `InternalAuthControllerTest.java`，未发现患者内部登录专用测试文件，无法验证 `/api/auth/internal/patient/login` 的 service token guard、JWT filter 放行、账号状态/患者身份/角色启用校验和 refresh token 签发语义。

## 修改要求（仅 REJECTED 时）

1. 在 `backend-services/patient-service/src/test/java` 补齐详细设计要求的测试源码，覆盖患者注册/登录兼容入口、正式 profile、预问诊会话、多轮追问、分诊持久化、绑定读模型、本地 outbox、repository/Flyway、安全链、Knife4j/health、下游 client 降级和依赖隔离等关键路径。
2. 在 `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/` 下补齐内部患者登录专用测试，至少覆盖 controller/service/security/DTO 成功、拒绝和错误映射场景，验证内部端点不被用户 JWT 初筛拦截且只能由具备正确 audience/scope 的 service token 调用。
