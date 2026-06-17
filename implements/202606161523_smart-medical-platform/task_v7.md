# 任务指令（v7）

## 动作
NEW

## 任务描述
创建 `backend-services/patient-service/` Maven 子模块，端口 `8103`，独立 schema `his_patient`，实现患者档案、患者注册/登录兼容入口、当前患者资料摘要、预问诊会话、多轮 AI 追问、智能分诊结果持久化，以及预问诊与后续挂号/就诊绑定读模型基础。

预期文件路径：`backend-services/patient-service/`

必须包含：

- Maven 模块接入父工程，业务服务使用 Spring MVC + Spring Data JPA + Flyway + Validation + Actuator + Knife4j/OpenAPI + MySQL，依赖 `common-lib-core` 与 `common-lib`，不得引入 WebFlux/Gateway 依赖。
- `PatientServiceApplication`、`application.yml`、Flyway schema 与演示 seed。
- 患者档案实体与接口：患者基础资料、联系方式、证件号、状态、资料版本、账号绑定状态。
- 预问诊实体与接口：`PreConsultationSession`、消息/摘要、分诊结果、推荐科室/医生快照、AI 调用状态、Prompt 版本、RAG 命中摘要字段、绑定 registrationId/visitCaseId 的读模型字段。
- 兼容入口：`POST /api/patient/register`、`POST /api/patient/login`、`GET /api/patient/info`、`POST /api/triage/consult`，并出现在 patient-service Knife4j “患者入口兼容接口/智能分诊兼容接口”分组。
- 正式接口：`GET /api/patient/profile`、`PUT /api/patient/profile`、预问诊会话创建/追加消息/查询/分诊接口，字段可与兼容入口共享 DTO 核心字段。
- `POST /api/patient/login` 作为 BFF：只校验患者档案可登录和账号绑定状态，再以 service token 调用 `auth-service` 登录/患者账号认证能力；JWT、refresh token、activeRole、roles、permissionsVersion、tokenVersion 仍只能由 `auth-service` 生成，patient-service 不得签发第二套 token。
- `GET /api/patient/info` 读取当前 JWT 中 `patientId`，返回本人患者资料摘要、账号绑定状态、最近预问诊/挂号提示和资料版本；不得替代 `GET /api/auth/me`。
- `POST /api/triage/consult` 支持无会话时隐式创建临时预问诊会话；非流式返回推荐科室、推荐医生、理由、紧急程度、摘要和 aiRecordId；若 ai-service 未就绪，提供可测试的 mock/degraded 结果并持久化降级状态。
- 内部 service-token 边界：预留/实现用于后续 registration-service/outpatient-service 绑定预问诊到挂号/就诊、读取医生初诊摘要的内部接口，audience 为 `patient-service`，scope 至少覆盖 `patient.preconsultation.bind` 与 `patient.summary.read`。
- Outbox/Inbox 公共表扫描与本服务业务表同 schema；必要时发布/记录患者注册、预问诊创建、分诊完成、绑定更新等本地或跨服务事件占位。
- 覆盖 security：用户 JWT 解析写入 `CurrentUserHolder`，内部 `/api/internal/patient/**` 跳过用户 JWT 并由 service token guard 校验，所有请求结束清理 `CurrentUserHolder` 与 `SecurityContextHolder`。
- 单元/切片测试覆盖 controller、application service、repository/Flyway、auth client、catalog/ai 降级边界、security 跳过规则、service token guard、Knife4j/health、依赖隔离和 Maven 模块接入。

## 选择理由
`patient-service` 是门诊流程的患者侧起点，后续挂号服务依赖患者身份、预问诊分诊结果和挂号绑定能力。当前已完成 `auth-service`、`api-gateway` 和 `catalog-service`，具备实现患者 BFF 登录、目录推荐查询和网关路由的前置条件。

## 任务上下文
需求要求患者完成登录或基础信息填写、AI 问诊、症状描述、科室和医生推荐，并自然进入挂号流程。智能分诊接口 `api/triage/consult` 接收主诉、症状描述、病史和就诊诉求，分诊结果应包含推荐科室、可挂号医生列表、推荐理由、紧急程度或建议就诊方式；预问诊原始对话或摘要必须保存，供医生初诊查看。

兼容入口必须保留：

- `POST /api/patient/register`
- `POST /api/patient/login`
- `GET /api/patient/info`
- `POST /api/triage/consult`

患者登录兼容入口响应 DTO 必须与 `POST /api/auth/login(loginType=PATIENT)` 同构，可额外返回 `patientId`、`profileStatus`、`profileCompletionHints`。患者资料和认证状态必须分离：`/api/patient/info` 回答当前患者业务资料，`/api/auth/me` 回答当前登录账号和权限。

预问诊状态至少覆盖：

- `CREATED`
- `COLLECTING`
- `AI_CHAT_RUNNING`
- `TRIAGE_READY`
- `TRIAGE_RUNNING`
- `TRIAGE_COMPLETED`
- `DEGRADED_COMPLETED`
- `BOUND_REGISTRATION`
- `BOUND_VISIT`
- `CLOSED`

AI 能力最终必须经 `ai-service` 统一封装；本轮可在 ai-service 未实现时通过 patient-service 内部 mock/degraded adapter 保持接口和持久化状态可测试，但需保留后续替换为 service-token REST 调用 `ai-service` 的边界。

## 已有代码上下文
`backend-services/` 已存在父工程、`common-lib-core`、`common-lib`、`auth-service`、`api-gateway`、`catalog-service`。

- `common-lib-core` 提供统一响应、错误码、JWT、service token、`CurrentUserInfo`、`CurrentUserHolder` 等基础能力。
- `common-lib` 提供 `BaseEntity`、Outbox/Inbox/Idempotency/Audit 公共实体与 repository，需要在业务服务启动类中扫描 common domain/repository。
- `auth-service` 已提供账号、JWT 登录/refresh/me/permissions、内部账号绑定能力和演示 PATIENT 角色数据。
- `api-gateway` 已配置 `/api/patient/**`、`/api/triage/**` 路由到 `http://patient-service:8103`，并聚合 patient-service OpenAPI 地址。
- `catalog-service` 已提供科室、医生、排班和内部排班预校验能力；patient-service 分诊结果可保存推荐科室/医生快照，必要时查询 catalog-service 的公开目录接口。

实现风格应参考 `catalog-service`：Spring MVC 安全链、用户 JWT filter、全请求 cleanup filter、内部路径 service token guard、Knife4j 配置、Flyway schema/seed、Controller/Application/Domain/Repository/Infrastructure 分层和依赖隔离测试。

## 修订说明（v7 r1）
| 审查意见 | 修改措施 |
|---------|---------|
| 计划未纳入 `CurrentUserHolder` 清理、`/api/internal/patient/**` service token guard、`patient.preconsultation.bind` / `patient.summary.read` scope、以及 patient-service 作为 BFF 调 auth-service 且不自签 token 的约束 | 在任务描述中补充用户 JWT 解析与请求结束清理、内部接口的 service token 边界与 scope、BFF 登录不签发第二套 token 的约束 |
| 计划对 `GET /api/patient/profile`、`PUT /api/patient/profile`、内部绑定/摘要读取接口和 ai-service 未就绪时的 mock/degraded 分支覆盖不足 | 在任务描述与任务上下文中补充 profile 正式接口、内部接口预留、`POST /api/triage/consult` 的 degraded 持久化分支，以及 controller/application service/repository/Flyway/auth client/catalog-ai 降级/security/health/Knife4j 的测试范围 |
