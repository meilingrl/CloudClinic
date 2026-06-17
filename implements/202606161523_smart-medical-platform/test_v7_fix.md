# 测试报告（v7_fix）

## 输入

- 详细设计：`/root/work/implements/202606161523_smart-medical-platform/detail_v7_fix.md`
- 实现报告：`/root/work/implements/202606161523_smart-medical-platform/code_v7_fix.md`
- 项目根目录：`/root/work`

## 测试交付

已确认 v7_fix 详细设计规划的测试文件已写入项目测试目录，覆盖 `patient-service` 与 `auth-service` 的 controller、application service、infrastructure client、security、config、DTO 行为契约。

首个测试文件：

- `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/PatientServiceApplicationTest.java`

## 文件清单

### patient-service

- `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/PatientServiceApplicationTest.java`
- `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/controller/PatientCompatControllerTest.java`
- `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/controller/PatientProfileControllerTest.java`
- `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/controller/PreConsultationControllerTest.java`
- `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/controller/TriageCompatControllerTest.java`
- `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/controller/InternalPatientControllerTest.java`
- `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/application/PatientApplicationServiceTest.java`
- `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/application/PatientLoginApplicationServiceTest.java`
- `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/application/PreConsultationApplicationServiceTest.java`
- `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/infrastructure/auth/AuthServiceClientTest.java`
- `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/infrastructure/catalog/CatalogClientTest.java`
- `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/infrastructure/ai/MockDegradedPreConsultationAiClientTest.java`
- `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/security/PatientJwtAuthenticationFilterTest.java`
- `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/security/ServiceTokenGuardTest.java`
- `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/security/CurrentUserHolderCleanupFilterTest.java`
- `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/security/JsonAuthenticationEntryPointTest.java`
- `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/security/PatientAuthenticationTokenTest.java`
- `backend-services/patient-service/src/test/java/com/neusoft/cloudclinic/patient/config/PatientSecurityConfigTest.java`

### auth-service

- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/controller/InternalPatientAuthControllerTest.java`
- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/application/PatientInternalLoginServiceTest.java`
- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/dto/InternalPatientLoginRequestTest.java`
- `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/dto/InternalPatientLoginResponseTest.java`

## 覆盖说明

- Controller 测试覆盖公开 HTTP 路径绑定、参数校验、`Result` 包装、缺失当前用户和内部 service token guard 路径。
- Application service 测试覆盖患者注册唯一性、未绑定状态、资料版本冲突、患者登录委托 auth-service、预问诊状态流转、分诊降级与绑定读模型。
- Infrastructure client 测试覆盖 auth-service 请求体、URL、service token、trace id、下游错误映射，以及 catalog-service 响应解析与异常降级。
- Security 测试覆盖 JWT 过滤、service token scope、CurrentUserHolder 清理、认证入口 JSON、认证 token authority 映射。
- DTO/config 测试覆盖内部患者登录 DTO 读写和 patient-service OpenAPI 分组及健康端点匿名访问。

## 执行说明

根据 Verifier 指令，本环节只负责编写测试，不负责运行测试。本报告未新增生产代码改动，未执行 Maven 测试命令。
