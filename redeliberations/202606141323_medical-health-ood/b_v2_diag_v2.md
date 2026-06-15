# 质量审查诊断报告（第 2 次迭代）

## 问题 1：病案归档与就诊概览缺少明确接口契约，前端长流程恢复和病案管理无法直接实现

**所在位置**：`a_v2_design_v1.md` 第 137 行 `CaseArchive`，第 203 行 `CaseArchiveApplicationService`，第 267-271 行病历接口，第 321-331 行前端路由与长流程恢复规则。

**严重程度**：严重。

**问题描述**：设计已经定义了 `CaseArchive`、`CaseArchiveApplicationService`，并在前端部分要求“病案归档页调用病历生成、保存和归档”“页面进入时以 `visitCaseId` 拉取就诊概览、子流程状态和可执行动作”。但接口契约章节没有提供任何病案归档、归档检查、病案详情、归档后补充、就诊概览或可执行动作查询接口。需求明确要求病案管理要把挂号、预问诊、初诊、检查 / 检验、处置、诊断、处方、支付、发药和电子病历关联到同一就诊记录，并支撑医生端病案查看和答辩说明。当前设计只有病历生成 / 保存 / 列表 / 详情接口，不能替代病案归档和就诊概览读模型，前端 `doctor/cases`、病案归档页和刷新恢复逻辑缺少可调用后端入口。

**改进建议**：补充病案与就诊读模型接口，例如 `GET /api/visit/{visitCaseId}/overview`、`GET /api/visit/{visitCaseId}/actions`、`GET /api/case-archive/{visitCaseId}`、`POST /api/case-archive/check`、`POST /api/case-archive/archive`、`POST /api/case-archive/supplement`。每个接口应明确调用角色、返回的子流程摘要、资料完整性标记、缺失项列表、可执行动作、归档状态和状态冲突错误。

## 问题 2：处置管理只有申请入口，缺少执行记录入口，无法闭合“申请-收费-执行-记录-归档”链路

**所在位置**：`a_v2_design_v1.md` 第 43 行处置模块，第 105-109 行 `TreatmentOrder` 与 `TreatmentExecutionRecord`，第 153-159 行检查 / 检验和处置状态，第 253 行 `POST /api/orders/treatment/create`，第 275-283 行医技端接口。

**严重程度**：严重。

**问题描述**：需求要求处置管理支撑门诊治疗或护理项目的申请、确认、收费、执行和记录，简化实现也至少需要项目维护、处置申请、支付状态和执行状态。设计中虽然有 `TreatmentExecutionRecord` 实体和处置状态机，但接口契约只提供医生创建处置申请的入口，没有提供处置执行、执行记录保存、执行状态变更、撤回或执行结果查询的接口。医技端接口只覆盖检查 / 检验任务、检查结果和检验结果保存，也没有说明处置任务是否复用 `/api/medical-tech/tasks` 或由医生端/简化执行页完成。因此下游实现会在“患者支付处置费之后由谁、通过哪个接口、把 `TreatmentOrder` 推进到完成并生成 `TreatmentExecutionRecord`”这个关键节点上无法落地。

**改进建议**：明确处置执行归属。如果处置由独立执行页处理，应补充 `GET /api/treatment/tasks`、`POST /api/treatment/tasks/accept`、`POST /api/treatment/execution/save`、`POST /api/treatment/cancel-or-refund` 等接口；如果处置由医生端简化记录，应在医生端接口中补充 `POST /api/orders/treatment/execute` 或 `POST /api/treatment/execution/save`。同时补充支付成功后处置订单如何进入待执行、执行完成后如何回写 `TreatmentOrder`、如何进入病案归档的状态规则。

## 问题 3：处方列表与详情接口缺失，未充分响应需求中点名的传统处方管理接口

**所在位置**：`a_v2_design_v1.md` 第 119-121 行 `Prescription` 和 `PrescriptionItem`，第 259-265 行医生端处方接口，第 239 行患者处方接口。

**严重程度**：一般。

**问题描述**：需求明确要求传统处方管理接口包括 `api/prescription/create` 和 `api/prescription/list`，并要求医生端展示历史处方列表及其 AI 审核结果。当前设计提供了处方模板查询、处方创建、AI 审核和处方确认，也提供了患者侧 `GET /api/patient/prescriptions`，但没有定义医生端或通用的处方列表 / 详情接口，也没有说明列表返回如何包含 AI 审核风险等级、检测项、支付状态和发药状态。这样会导致医生处方页、历史处方查看、病案汇总和患者处方详情各自推断查询方式，接口契约不足以支撑下游消费者。

**改进建议**：补充 `GET /api/prescription/list` 和 `GET /api/prescription/detail`，明确支持按 `visitCaseId`、`patientId`、`doctorId`、状态和日期范围查询；响应中包含处方主信息、药品明细快照、AI 审核摘要、风险等级、支付记录、发药记录和可执行动作。若患者侧继续使用独立接口，也应说明它是该列表能力的授权过滤视图。

## 问题 4：医技 AI 初步报告有接口但缺少 AI 能力模型，契约前后不一致

**所在位置**：`a_v2_design_v1.md` 第 279 行 `POST /api/ai/tech-report`，第 303 行 AI 能力接口列表，第 307-315 行 AI 请求响应模型。

**严重程度**：一般。

**问题描述**：医技端接口中定义了 `POST /api/ai/tech-report`，用于生成检查或检验初步报告；需求也要求检查医生 / 检验医生查看 AI 初步检查报告或 AI 初步检验报告后录入最终结果。但 AI 能力接口列表只列出 triage、diagnostic-assist、order-suggestion、prescription-review、medical-record-draft，没有包含 tech-report；AI 请求响应模型也没有定义 `TechReportRequest` / `TechReportResult` 或分别定义检查报告、检验报告模型。该不一致会影响 AI Service、DTO、前端展示和 `AiInteractionRecord` 场景枚举实现：医技 AI 到底归入哪个能力、输入是否包含影像附件/结构化指标、输出如何区分检查报告和检验报告都没有落定。

**改进建议**：在 AI 能力接口和 AI 请求响应模型中补充医技报告能力。可定义统一的 `TechReportGenerateRequest/Result`，包含 `taskId`、`orderType`、检查观察文本、检验指标草稿、附件引用、项目目录约束等字段；也可拆分为 `ExaminationReportAssistRequest/Result` 与 `LabReportAssistRequest/Result`。同时明确 `AiInteractionRecord.scene` 的取值、人工确认角色和解析失败降级形态。

## 问题 5：患者端处置记录、发票查看/补打等需求只有数据对象，缺少面向页面的接口落点

**所在位置**：`a_v2_design_v1.md` 第 123-127 行 `PaymentRecord`、`InvoiceRecord`、`SettlementRecord`，第 235-239 行患者端支付和患者记录接口，第 295-299 行管理端收费与质量接口，第 321-329 行前端路由和页面映射。

**严重程度**：一般。

**问题描述**：需求要求患者端查看处置记录或治疗项目、缴费或支付状态、处方、取药状态和电子病历；支付收费能力还包括费用查询、发票查看、补打重打和日结查询，实训中可简化为费用记录列表、支付状态、模拟发票号和日结查询页面。设计定义了 `InvoiceRecord`，支付成功响应也包含“发票信息”，但没有发票详情、发票列表、补打接口；患者端接口也没有处置记录 / 治疗项目查询接口。`GET /api/payment/list` 只能覆盖费用记录，不足以让患者查看处置执行状态和历史治疗项目；`GET /api/patient/prescriptions`、`dispenses`、`medical-records` 也没有覆盖处置记录。结果是患者端演示闭环中的“处置记录查看”和“发票查看/补打”无法从接口契约直接实现。

**改进建议**：补充患者侧查询接口，例如 `GET /api/patient/treatments`、`GET /api/patient/visit-records` 或在 `GET /api/visit/{visitCaseId}/overview` 中明确返回处置申请、支付状态和执行记录。补充收费发票接口，例如 `GET /api/invoices`、`GET /api/invoices/{invoiceId}`、`POST /api/invoices/{invoiceId}/reprint`；若决定不实现补打，只保留模拟发票号，也应在范围边界和接口契约中明确裁剪，避免与需求中的收费管理能力产生落差。

## 问题 6：多角色认证与当前用户接口缺失，医生端、医技端、药房端和管理端缺少身份入口

**所在位置**：`a_v2_design_v1.md` 第 31 行身份权限模块，第 63-67 行 `UserAccount` 与 `StaffProfile`，第 217-221 行患者注册 / 登录 / 信息接口，第 321-327 行前端路由、`authStore`、`authApi` 和角色守卫规则。

**严重程度**：严重。

**问题描述**：需求要求患者、门诊医生、检查医生、检验医生、药房人员、管理员等角色能够进入对应页面并识别角色身份；设计自身也声明身份权限模块负责统一登录、JWT、角色、账号状态和当前操作者上下文，并在前端设计中安排 `/login`、`authStore`、`authApi`、多角色工作台选择和后端二次角色校验。但接口契约只定义了 `POST /api/patient/login` 和 `GET /api/patient/info`，没有定义统一登录、员工/管理员登录、当前用户信息、角色工作台选择、JWT claims 或角色授权失败规则。由于医生端、医技端、药房端和管理端接口均依赖“当前角色”和“当前操作者”，缺少认证契约会阻断这些端侧页面获得 token、恢复登录状态、选择工作台、执行路由守卫和调用后端授权接口。

**改进建议**：补充身份权限接口契约，例如 `POST /api/auth/login`、`GET /api/auth/me`、可选 `POST /api/auth/switch-role`、`POST /api/auth/logout`，或明确 `POST /api/patient/login` 被扩展为全角色统一登录但需改名和调整响应。响应应包含 token、accountId、profileId、角色列表、当前角色、工作台入口、过期时间和账号状态；JWT claims 至少明确 subject、roles、activeRole、patientId/staffId、departmentId。还应补充无角色访问、账号停用、多角色选择、跨端越权、token 过期后的 401/403 行为，并将这些规则映射到前端 `authStore`、`authApi` 和路由守卫。

## 修订说明（v2）

| 质询意见 | 回应 |
|---------|------|
| 上一轮质询指出诊断报告遗漏多角色认证登录契约缺失。 | 质询成立。已新增“问题 6：多角色认证与当前用户接口缺失”，补充其位置、严重程度、影响和改进建议。该问题不是技术可行性重复验证，而是接口契约和多端落地入口缺失，会直接影响医生端、医技端、药房端和管理端实现。 |
