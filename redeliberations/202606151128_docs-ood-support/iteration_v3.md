# 再审议判定报告（v3）

## 判定结果

RETRY

## 判定理由

组件B质询报告结论为 LOCATED，说明诊断报告中的质量问题已被确认。组件B内部循环实际轮次为 1，小于最大轮次 12，属于提前定位并确认问题，而非循环耗尽后未能定位明确问题。

诊断报告包含 3 个严重问题和 3 个一般问题。严重问题集中在 API 请求/响应 DTO 契约不足、核心领域对象状态机缺失、异步事件契约缺少可联调 schema；一般问题集中在 AI 流式会话与业务场景绑定不清、微服务本地联调工程约束不足、病案归档资料聚合方式不足。这些问题会影响 OOD 对后续编码、跨服务一致性、异步协作、本地部署和病案闭环实现的指导能力。

根据判定标准，审查报告包含严重或一般等级的问题时应判定为 RETRY，因此需要重新运行组件A。

## 需要解决的问题（仅 RETRY 时存在）

- **问题描述**：API 契约多数停留在端点清单，缺少下游实现所需的请求/响应模型，包括请求字段、响应字段、必填约束、枚举值、分页结构、权限差异、幂等键语义和状态冲突返回体等。
- **所在位置**：`a_v3_design_v1.md` 的“API 契约”章节，集中在“身份与权限接口”“Catalog 管理端基础资料接口”“患者、预问诊与挂号接口”“门诊、医嘱与处置接口”“处方、收费、发票、日结和药房接口”“病历病案接口”。
- **严重程度**：严重
- **改进建议**：为核心 API 补充最小可编码 DTO。至少覆盖请求体字段、响应 data 结构、关键枚举、分页参数、排序筛选参数、幂等头使用方式、错误码业务含义、事件副作用和调用方角色。优先补齐挂号创建、叫号接诊、医嘱确认、支付、退款、发票补打/作废、日结生成、处方确认、发药确认、病案检查/归档、AI 流式会话创建等跨服务状态驱动接口。

- **问题描述**：多个核心领域对象缺少完整状态机，难以支撑跨服务一致性和异常分支实现。
- **所在位置**：`a_v3_design_v1.md` 的“核心抽象”“Saga 与补偿”“关键行为契约”“错误处理策略”“并发设计”。
- **严重程度**：严重
- **改进建议**：为跨服务流程中的事实源对象补充状态机表。每个状态机至少包含当前状态、允许动作、前置条件、写入服务、发布事件、消费方反应、幂等键、补偿动作和终态。优先补齐 `Registration`、`QueueTicket`、`ExaminationOrder`、`LabTestOrder`、`MedicalTechTask`、`Prescription`、`ChargeBill`、`RefundRecord`、`DispenseRecord`、`CaseArchive` 和 `AiStreamSession`。

- **问题描述**：事件契约仍偏概念化，不能直接支撑微服务间异步联调。
- **所在位置**：`a_v3_design_v1.md` 的“异步事件边界”“Saga 与补偿”“关键行为契约”“WebSocket 通知设计”。
- **严重程度**：严重
- **改进建议**：新增事件契约表，按事件列出 producer、consumer、topic、payload 字段、业务版本号、幂等键、乱序处理、失败重试、死信处理和读模型更新规则。优先定义 `PaymentSucceededEvent`、`MedicalOrderConfirmedEvent`、`MedicalTechTaskCompletedEvent`、`TreatmentCompletedEvent`、`PrescriptionConfirmedEvent`、`PrescriptionPaidEvent`、`DispenseCompletedEvent`、`CaseArchivedEvent`、`AiHighRiskDetectedEvent`、`NotificationRequestedEvent`。

- **问题描述**：AI 流式会话与具体业务场景接口的绑定关系不清，前端和业务服务无法稳定判断流式/非流式入口及最终结果回写方式。
- **所在位置**：`a_v3_design_v1.md` 的“AI 流式响应”“API 契约”中的“病历病案接口”“AI、Prompt、RAG、流式和排班接口”“Spring AI 集成设计”“前端结构设计”。
- **严重程度**：一般
- **改进建议**：按场景补充流式调用矩阵。明确预问诊/分诊、辅助诊断、医嘱建议、处方审核、病历生成、检查/检验初步报告等场景是否支持流式；定义 `stream-sessions` 创建请求中的 `scene`、`businessObjectType`、`businessObjectId`、`inputRef` 或内联输入；说明 `final` 事件如何转为业务草稿、审核记录或建议记录，以及业务确认接口如何引用最终结果。

- **问题描述**：微服务部署与本地联调设计仍缺少可执行的工程约束。
- **所在位置**：`a_v3_design_v1.md` 的“部署设计”“认证授权与文档”“API 契约”“通信、一致性与可靠性”。
- **严重程度**：一般
- **改进建议**：补充最小可运行微服务工程蓝图。包括 Docker Compose 服务清单、每个服务的 profile/env 样例、数据库 schema 与初始化脚本约定、网关 routes 示例、Feign/base-url 配置方式、Outbox 轮询或消息队列的默认实现、Knife4j 聚合入口、前端 Vite/Nginx 代理路径，以及本地联调启动和健康检查步骤。

- **问题描述**：病案归档聚合方式尚不足以指导跨服务资料归集实现。
- **所在位置**：`a_v3_design_v1.md` 的“medical-record-service”服务职责、“病历病案”核心抽象、“病历病案”关键行为契约、“病历病案接口”。
- **严重程度**：一般
- **改进建议**：补充 `CaseArchive` 资料清单和来源映射表。按资料项列出来源服务、来源对象、读取方式、完成判定、blocking/warning 规则、快照字段、归档后补充规则和接口返回结构。归档检查接口应返回可展示的缺项列表，而不仅是允许或阻止归档。
