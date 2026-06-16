根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件B诊断报告的结论已在质询报告中被确认为 LOCATED，本轮修订应按可信问题处理。用户新增硬约束仍然有效：整个项目必须使用微服务作为实际落地架构，不得退回模块化单体，也不得只给出未来拆分说明。

1. **异步事件目录仍包含未落地事件，且与关键事件表/状态机不一致**
   - 严重程度：严重
   - 所在位置：上一轮产出的“异步事件边界”；“患者资料与预问诊 API”中 `bind-visit`；“基础资料、账号与权限 API”；“事件契约/关键事件表”。
   - 改进建议：清理事件目录并保持三处一致：事件边界清单、状态机发布事件、关键事件表。若 `VisitCaseCreatedEvent` 和 `PermissionChangedEvent` 是跨服务事件，应补齐关键事件表；若只是同步编排或本地事件，应改名为 `Local...Event` 或从跨服务清单/API 触发说明中删除。`TreatmentOrderConfirmedEvent` 若已被统一 `MedicalOrderConfirmedEvent(orderType=TREATMENT)` 替代，应从事件目录移除，避免下游误实现双事件。

2. **挂号支付后的就诊主索引创建路径不够闭合**
   - 严重程度：严重
   - 所在位置：上一轮产出的“挂号 Saga”；“挂号、收费与候诊”；“患者资料与预问诊 API”中 `bind-visit`；“挂号、门诊、医嘱与处置 API”；“事件契约/关键事件表”。
   - 改进建议：明确支付成功到 `VisitCase` 创建的唯一推荐路径。建议补齐 `VisitCaseCreatedEvent` 契约，或明确 `outpatient-service` 消费 `RegistrationPaidEvent` 后本地创建 `VisitCase` 并提供 `GET /api/outpatient/visits/by-registration/{registrationId}`、重试/补偿接口和绑定预问诊的失败恢复规则。医生叫号和接诊接口应明确在 `visitCaseId` 缺失时返回 `EVENT_PENDING` 还是触发补偿创建。

3. **AI 流式会话创建返回的 SSE 路径与网关/代理配置不匹配**
   - 严重程度：一般
   - 所在位置：上一轮产出的“AI 流式响应”；“AI 流式、Prompt 与 RAG API”；“前端结构设计”；“Knife4j 与前端代理”；“网关 routes 与 Feign 配置”。
   - 改进建议：固定 SSE URL 形态。建议统一为网关路径 `/api/ai/stream-sessions/{id}/events`，并删除 `/sse` 代理要求；或显式新增网关 route `/sse/**` 到 `ai-service`，并在 Nginx 演示部署中同时代理 `/sse`。同时说明 `sseUrl` 返回绝对路径还是相对路径，以及是否需要携带 JWT header 或 query token。

4. **退药/药房退款流程仍缺少可编码接口与事件契约**
   - 严重程度：一般
   - 所在位置：上一轮产出的“pharmacy-service”职责；“处方 Saga”；“处方、模板、AI 审核、收费与药房”；“处方、收费、药房、病历 API”；“核心状态机”中的 `DispenseRecord`；“事件契约/关键事件表”；“病案归档资料清单”。
   - 改进建议：补充药房退药 API 和事件。至少定义 `POST /api/pharmacy/dispenses/{id}/return-requests`、退药确认/取消接口、退药明细 DTO、可退条件、幂等键、与 `billing-service` 退款申请的协作方式，以及 `PharmacyReturnRequestedEvent`/`PharmacyReturnCompletedEvent` 或明确复用 `RefundAppliedEvent`、`RefundSucceededEvent` 的处理规则。状态机需说明 `DispenseRecord` 从 `DISPENSED` 到 `RETURN_REQUESTED`、`RETURNED` 的写入服务和事件副作用。

5. **收费差异调整和日结导出实体被流程引用但缺少领域/API 定义**
   - 严重程度：一般
   - 所在位置：上一轮产出的“收费、发票和日结闭环”；“发票与日结 API”；“billing-service 收费员工作台查询 API”；“核心状态机”中的 `SettlementRecord`。
   - 改进建议：补充 `SettlementAdjustment` 和 `SettlementExportRecord` 的职责、字段、状态及归属；新增差异调整确认、导出生成/下载或导出记录创建接口，明确锁定前后哪些动作可执行、谁可操作、是否发布事件、导出后日结作废限制如何判断。

6. **部分 AI 场景入口矩阵引用的业务接口未在最小 API 契约中定义**
   - 严重程度：一般
   - 所在位置：上一轮产出的“AI 场景入口矩阵”；“挂号、门诊、医嘱与处置 API”；“Spring AI 集成设计”。
   - 改进建议：在门诊 API 表中补充辅助诊断和医嘱建议两个 BFF 接口，明确非流式/流式调用形态、`visitCaseId`、初诊记录引用、目录上下文、RAG 开关、返回的建议草稿结构、`aiRecordId`、高风险通知、降级返回和医生确认接口如何引用 AI 结果。

7. **服务间鉴权策略给出多个备选但缺少默认实现选择**
   - 严重程度：一般
   - 所在位置：上一轮产出的“认证授权与文档”；“profile 与环境变量”；“网关 routes 与 Feign 配置”；“最小验收脚本”。
   - 改进建议：明确默认服务间鉴权方案。例如默认由 `auth-service` 签发内部 JWT 或各服务基于共享 `SERVICE_TOKEN_SECRET` 签发短期 service token，mTLS 仅作为可选扩展。补齐 Feign 拦截器携带字段、验签方式、scope 命名、过期时间、traceId 传播、开发环境密钥配置和失败错误码。

## 历史迭代回顾

- 已解决的问题：早期关于 Spring AI 替换旧 HTTP Client 抽象、AI 流式基础能力、WebSocket 通知、AI 医生排班、影像 AI、Prompt/RAG 工程化、管理端基础资料主干、收费/发票/日结主干、处置状态机、处方支付来源、患者注册/资料/预问诊入口、本地联调蓝图等问题在本轮诊断中未作为主要缺陷再次出现，可视为主体方向已覆盖。修订时不要回退这些能力。
- 持续存在的问题：事件清单、状态机、关键事件表之间的一致性已经从第 3、5、6 轮反复出现，本轮必须优先闭合；挂号支付后到 `VisitCase` 创建、预问诊绑定、医生接诊的链路属于第 5、6 轮患者/挂号主流程问题的延续，也必须以可编码 API、事件或补偿规则闭合；API/DTO 可编码深度不足是第 3、4、5、6 轮持续主题，本轮应聚焦退药、日结调整/导出、AI 业务 BFF、服务间鉴权这些仍缺口的具体契约。
- 新发现的问题：SSE URL 与网关/Vite/Nginx 代理路径不一致、药房退药事件与状态副作用不足、`SettlementAdjustment`/`SettlementExportRecord` 实体和接口缺失、医生端 AI 诊断/医嘱建议 BFF 未进入最小 API、服务间鉴权默认方案不明确，是第 6 轮集中识别的新增或更具体问题。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v6_design_v1.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md
