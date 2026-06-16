# OOD 设计质量审查报告（第 2 轮）

## 问题 1：目录/管理端基础资料接口缺失，无法支撑必做管理能力落地

- 问题描述：需求要求管理员维护医生、科室、药品、处方药模板、处置项目、检查项目、检验项目、权限、基础数据等；待审查设计虽然设置了 `catalog-service` 并声明其拥有这些主数据，但 API 契约中没有给出对应的 CRUD、启停、查询、版本或引用校验接口。处方模板也只在领域对象中出现，缺少公共/科室/个人模板查询、创建、更新、套用、保存为个人模板等接口。后续编码人员无法仅凭当前 OOD 明确管理端页面、服务边界和接口契约。
- 所在位置：`a_v2_design_v1.md` 的“微服务划分”中 `catalog-service` 描述；“核心抽象”中的 `Department`、`StaffProfile`、`DoctorSchedule`、`PrescriptionTemplate`；“API 契约”章节。
- 严重程度：严重
- 改进建议：补充 `catalog-service` 的管理端 API 分组，至少覆盖科室、员工/医生、排班、药品、检查项目、检验项目、处置项目、处方模板、角色/权限基础配置的增删改查、启停和列表筛选；明确处方模板归属、可见范围、套用接口、历史快照和与处方审核的衔接。

## 问题 2：收费、发票和日结设计没有形成完整接口闭环

- 问题描述：需求明确要求费用查询、模拟支付、退费、发票信息查看与重打补打、门诊收费日结记录和日结查询。设计中定义了 `PaymentRecord`、`RefundRecord`、`InvoiceRecord`、`SettlementRecord`，但 API 契约只列出支付和退款相关接口，没有发票查看、补打/重打、日结生成、日结查询、费用明细按患者/就诊/业务类型查询等接口；也未说明检查、检验、处置、处方、挂号等不同费用来源如何请求 `billing-service` 创建费用。该缺口会导致收费员端和费用驱动业务状态无法直接实现。
- 所在位置：`a_v2_design_v1.md` 的“微服务划分”中 `billing-service`；“核心抽象”中的 `PaymentRecord`、`InvoiceRecord`、`SettlementRecord`；“关键行为契约”的挂号/医嘱/处方收费描述；“API 契约”的处方、收费和药房接口列表。
- 严重程度：严重
- 改进建议：补充收费服务用例和 API，包括创建费用、费用明细查询、支付、退款申请/确认/处理、发票详情、发票补打/重打记录、日结生成、日结查询、日结明细导出或查看；明确各业务服务通过同步接口还是事件触发费用创建，以及支付成功事件 payload 如何区分挂号、检查、检验、处置和处方。

## 问题 3：处置订单的数据归属和流程职责存在边界不清

- 问题描述：设计将 `outpatient-service` 描述为负责处置申请，将 `treatment-service` 描述为负责处置执行任务和执行事实；但核心抽象又把 `TreatmentOrder` 与 `ExaminationOrder`、`LabTestOrder` 并列称为医嘱实体，并未明确该实体归属哪个服务。API 契约中 `/api/orders/treatments` 与 `/api/treatment/tasks/*` 也没有标明由哪个服务承载、何时由处置申请转换为执行任务、支付状态如何进入 `treatment-service`。这会造成 JPA 实体归属、事务边界、事件消费和读模型更新方式不明确。
- 所在位置：`a_v2_design_v1.md` 的“微服务划分”中 `outpatient-service`、`treatment-service`；“核心抽象”中的 `ExaminationOrder`、`LabTestOrder`、`TreatmentOrder`、`TreatmentExecutionTask`；“关键行为契约”的医生坐诊和处置流程；“API 契约”的医嘱和处置接口。
- 严重程度：一般
- 改进建议：明确 `TreatmentOrder` 的事实源。如果由 `outpatient-service` 拥有，应定义 `TreatmentOrderConfirmedEvent` 或统一医嘱确认事件，由 `treatment-service` 在支付成功后创建执行任务；如果由 `treatment-service` 拥有，则 `outpatient-service` 只保存引用和快照。同步补充状态机：草稿、医生确认、待缴费、已缴费、待执行、执行中、已完成、取消/退费。

## 问题 4：AI 排班草案模型被流程引用，但领域对象和返回契约不足

- 问题描述：设计在关键行为和修订说明中引用 `ScheduleSuggestionDraft`、`ScheduleSuggestionItem`，但核心抽象章节没有定义这两个对象的字段、状态、归属服务、与 `AiInteractionRecord` 的关系、冲突校验结果、部分采纳结构和应用后的正式排班映射。API 只给出草案查看、更新和应用路径，没有说明请求/响应数据结构。该功能已从拓展变为必做，当前深度不足以指导管理端和后端实现。
- 所在位置：`a_v2_design_v1.md` 的“关键行为契约”中 AI 医生排班流程；“API 契约”中 AI 排班接口；“修订说明”中 AI 排班相关修改说明。
- 严重程度：一般
- 改进建议：在核心抽象中补充 `ScheduleSuggestionDraft` 和 `ScheduleSuggestionItem`，定义建议日期、时段、医生、科室、号源、依据、冲突列表、采纳状态、人工修改字段、aiRecordId、应用结果等；明确草案归属 `catalog-service` 还是 `ai-service`，建议由 `ai-service` 生成结果、`catalog-service` 保存草案并负责冲突校验与正式应用。

## 问题 5：AI 流式响应声明支持取消和重连，但缺少对应服务端接口

- 问题描述：设计定义了 SSE 事件模型和 `AiStreamSession`，前端结构中也要求 `aiStore` 支持取消、重连后补齐最终结果；但 API 契约只列出 `GET/POST /api/ai/{scene}/stream`，没有取消流式会话、查询最终结果、查询分段历史、按 `lastEventId` 续传或获取 `AiInteractionRecord` 详情的接口。实现时只能关闭浏览器连接，无法让服务端可靠停止模型调用、标记取消状态或支持页面恢复。
- 所在位置：`a_v2_design_v1.md` 的“核心抽象”中 `AiStreamSession`；“API 契约”的 AI 场景接口和流式事件；“Spring AI 集成设计”；“前端结构设计”中 `aiStore`。
- 严重程度：一般
- 改进建议：补充流式会话管理 API，例如创建会话、取消会话、查询会话状态、查询最终结果、按 sequence 或 lastEventId 补拉片段；明确 SSE 断线、用户取消、模型完成、解析失败、降级完成在 `AiStreamSession` 与 `AiInteractionRecord` 中的状态转换。

## 问题 6：预问诊/分诊接口存在职责重复，缺少会话创建和绑定契约

- 问题描述：关键行为中要求前端先调用 `patient-service` 创建或更新预问诊会话，再调用 `ai-service` 的分诊场景，并在挂号成功后把会话绑定到 `VisitCase`；但 API 契约中同时出现 `POST /api/triage/consult` 和 `POST /api/ai/triage`，没有定义预问诊会话的创建、更新、详情、绑定或医生端查看摘要接口。编码人员无法判断哪个接口是面向患者流程的编排接口、哪个是内部 AI 场景接口，也无法实现“预问诊原始对话或摘要供医生初诊查看”的需求闭环。
- 所在位置：`a_v2_design_v1.md` 的“核心抽象”中 `PreConsultationSession`；“关键行为契约”的患者预问诊流程；“API 契约”的患者与挂号接口、AI 场景接口。
- 严重程度：一般
- 改进建议：区分 BFF/业务编排接口和 AI 场景接口：例如由 `patient-service` 暴露预问诊会话创建、追加消息、调用分诊、查询摘要、绑定挂号/就诊接口；`/api/ai/triage` 仅作为服务间或网关受控的 AI 场景接口。同步定义医生端读取预问诊摘要的接口和授权规则。

## 问题 7：检查/检验 AI 初步报告的接口没有覆盖，影响必做 AI 场景落地

- 问题描述：需求要求检查医生和检验医生查看 AI 初步检查报告或初步检验报告，并录入最终结果。设计的 `AiScene` 包含 `EXAMINATION_REPORT_ASSIST` 和 `LAB_REPORT_ASSIST`，但 API 契约的 AI 场景接口没有列出对应的检查报告辅助、检验报告辅助接口；医技接口也只有结果保存和影像分析读取。这样会导致非影像类检查、检验报告辅助无法按文档直接实现。
- 所在位置：`a_v2_design_v1.md` 的“核心抽象”中 `AiScene`；“关键行为契约”的医技流程；“API 契约”的医技和影像接口、AI 场景接口。
- 严重程度：一般
- 改进建议：补充 `POST /api/ai/examination-report-assist`、`POST /api/ai/lab-report-assist` 或对应医技服务编排接口，明确输入为检查/检验订单、任务、结构化指标或附件摘要，输出为初步报告、风险等级、引用知识片段、aiRecordId 和人工复核状态。

## 总体结论

待审查 OOD 已经基本响应“必须采用微服务架构”和“AI 集成改为 Spring AI”的方向性变化，也补充了通知、流式、RAG、影像 AI 和 AI 排班等上一轮主要缺口。但从实际落地视角看，若直接交给开发团队编码，管理端主数据、收费发票日结、预问诊会话、处置订单边界、AI 排班草案、流式会话管理和检查/检验 AI 报告辅助仍存在接口或领域契约不足。建议下一版优先补齐这些必做功能的服务归属、状态机、API 请求/响应和事件协作规则。
