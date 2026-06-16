根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件B诊断报告结论已被质询报告确认，质询结果为 LOCATED。本轮应将以下质量问题作为可信反馈处理。

1. **API 契约多数停留在端点清单，缺少下游实现所需的请求/响应模型**
   - 所在位置：`a_v3_design_v1.md` 的“API 契约”章节，集中在“身份与权限接口”“Catalog 管理端基础资料接口”“患者、预问诊与挂号接口”“门诊、医嘱与处置接口”“处方、收费、发票、日结和药房接口”“病历病案接口”。
   - 严重程度：严重
   - 改进建议：为核心 API 补充最小可编码 DTO。至少覆盖请求体字段、响应 data 结构、关键枚举、分页参数、排序筛选参数、幂等头使用方式、错误码业务含义、事件副作用和调用方角色。优先补齐挂号创建、叫号接诊、医嘱确认、支付、退款、发票补打/作废、日结生成、处方确认、发药确认、病案检查/归档、AI 流式会话创建等会驱动跨服务状态的接口。

2. **多个核心领域对象缺少完整状态机，难以支撑跨服务一致性和异常分支实现**
   - 所在位置：`a_v3_design_v1.md` 的“核心抽象”“Saga 与补偿”“关键行为契约”“错误处理策略”“并发设计”。
   - 严重程度：严重
   - 改进建议：为跨服务流程中的事实源对象补充状态机表。每个状态机应至少包含当前状态、允许动作、前置条件、写入服务、发布事件、消费方反应、幂等键、补偿动作和终态。优先补齐 `Registration`、`QueueTicket`、`ExaminationOrder`、`LabTestOrder`、`MedicalTechTask`、`Prescription`、`ChargeBill`、`RefundRecord`、`DispenseRecord`、`CaseArchive` 和 `AiStreamSession`。

3. **事件契约仍偏概念化，不能直接支撑微服务间异步联调**
   - 所在位置：`a_v3_design_v1.md` 的“异步事件边界”“Saga 与补偿”“关键行为契约”“WebSocket 通知设计”。
   - 严重程度：严重
   - 改进建议：新增事件契约表，按事件列出 producer、consumer、topic、payload 字段、业务版本号、幂等键、乱序处理、失败重试、死信处理和读模型更新规则。优先定义 `PaymentSucceededEvent`、`MedicalOrderConfirmedEvent`、`MedicalTechTaskCompletedEvent`、`TreatmentCompletedEvent`、`PrescriptionConfirmedEvent`、`PrescriptionPaidEvent`、`DispenseCompletedEvent`、`CaseArchivedEvent`、`AiHighRiskDetectedEvent`、`NotificationRequestedEvent`。

4. **AI 流式会话与具体业务场景接口的绑定关系不清**
   - 所在位置：`a_v3_design_v1.md` 的“AI 流式响应”“API 契约”中的“病历病案接口”“AI、Prompt、RAG、流式和排班接口”“Spring AI 集成设计”“前端结构设计”。
   - 严重程度：一般
   - 改进建议：按场景补充流式调用矩阵。明确预问诊/分诊、辅助诊断、医嘱建议、处方审核、病历生成、检查/检验初步报告等场景是否支持流式；定义 `POST /api/ai/stream-sessions` 创建请求中的 `scene`、`businessObjectType`、`businessObjectId`、`inputRef` 或内联输入；说明 `final` 事件如何转为业务草稿、审核记录或建议记录，以及业务确认接口如何引用最终结果。

5. **微服务部署与本地联调设计仍缺少可执行的工程约束**
   - 所在位置：`a_v3_design_v1.md` 的“部署设计”“认证授权与文档”“API 契约”“通信、一致性与可靠性”。
   - 严重程度：一般
   - 改进建议：补充最小可运行微服务工程蓝图。包括 Docker Compose 服务清单、每个服务的 profile/env 样例、数据库 schema 与初始化脚本约定、网关 routes 示例、Feign/base-url 配置方式、Outbox 轮询或消息队列的默认实现、Knife4j 聚合入口、前端 Vite/Nginx 代理路径，以及本地联调启动和健康检查步骤。

6. **病案归档聚合方式尚不足以指导跨服务资料归集实现**
   - 所在位置：`a_v3_design_v1.md` 的“medical-record-service”服务职责、“病历病案”核心抽象、“病历病案”关键行为契约、“病历病案接口”。
   - 严重程度：一般
   - 改进建议：补充 `CaseArchive` 资料清单和来源映射表。按资料项列出来源服务、来源对象、读取方式、完成判定、blocking/warning 规则、快照字段、归档后补充规则和接口返回结构。归档检查接口应返回可展示的缺项列表，而不仅是允许或阻止归档。

## 历史迭代回顾

- 已解决的问题：第 1 轮提出的 Spring AI 替换旧 HTTP Client 抽象、WebSocket 通知缺失、AI 医生排班、影像 AI 分析展示、Prompt 模板工程与 RAG、拓展功能范围收敛不足等问题，在第 3 轮诊断中未再作为主要缺失出现，说明功能覆盖与技术选型方向已基本补齐；第 2 轮提出的 Catalog 管理端接口、收费发票日结接口闭环、处置订单归属、AI 排班草案、预问诊绑定、检查/检验 AI 初步报告等问题，也已从“能力缺失”转为“契约细节不足”。
- 持续存在的问题：微服务作为实际落地架构的约束仍需继续强化，尤其是服务间 API DTO、异步事件 payload、跨服务状态机、幂等补偿、本地联调、网关路由、Feign 地址、Outbox/消息队列实现、Knife4j 聚合和前端代理配置。AI 流式能力也仍需从通用说明推进到具体业务场景绑定。
- 新发现的问题：第 3 轮新增关注下游编码和联调的可执行性，要求补齐最小可编码 DTO、关键对象状态机、事件契约表、病案归档资料来源映射，以及微服务工程蓝图。第 4 轮设计必须把这些内容落实为可直接指导编码的架构设计，而不是只保留概念性说明。

## 迭代硬约束

用户新增硬约束仍然有效：整个项目必须使用微服务，而不是模块化单体。组件A后续设计必须以微服务作为实际落地架构，不允许仅给出未来拆分说明。第 4 轮产出应保持并强化微服务服务边界、数据所有权、网关、服务间通信、事件协作、部署联调和文档聚合等落地约束。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v3_design_v1.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md
