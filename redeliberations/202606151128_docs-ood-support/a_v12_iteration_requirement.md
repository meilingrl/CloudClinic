根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件 B 诊断报告已经由质询报告确认为 `LOCATED`，诊断结论可信。本轮必须在上一轮组件 A 产出基础上定向修改，继续满足用户新增硬约束：整个项目必须以微服务作为实际落地架构，而不是模块化单体，也不能只写未来拆分说明。

### 问题 1：跨服务事件目录、关键事件表和状态机仍不一致，违背文档自身的事件契约约束

- 严重程度：严重
- 所在位置：上一轮产出的“异步事件边界”全系统跨服务事件目录；“核心状态机”；“事件契约/关键事件表”。
- 问题描述：文档明确要求状态机中列为跨服务发布事件的名称必须出现在关键事件表，但实际仍有不一致。全系统事件目录包含 `RegistrationCancelledEvent`、`CaseArchivedEvent`、`NotificationRequestedEvent` 等，关键事件表有对应契约；但状态机或 API 又使用“发布诊断更新事件”“发布退款状态通知”“发布员工状态事件并触发权限缓存失效”“通知收费读模型取消待缴”等未命名或未进入关键事件表的事件副作用。相反，状态机将 `AiHighRiskDetectedEvent` 列为 `AiStreamSession` 发布事件，但处方审核、医技 AI 初步报告、影像分析等高风险场景的 API 只写“可触发高风险通知”，没有明确由 `ai-service` 统一发布 `AiHighRiskDetectedEvent`，还是业务服务发布 `NotificationRequestedEvent`。
- 改进建议：逐项核对“事件目录、状态机发布事件、API 副作用、关键事件表”。凡是跨服务事件都必须落入关键事件表并给出 producer、consumer、topic、payload、幂等键、失败处理和读模型副作用；凡是服务内读模型刷新或通知快捷描述，应改名为 `Local...Event` 或明确为同步内部副作用。特别需要补齐或改写诊断更新、员工停用/账号变更、处方撤回对收费读模型、AI 高风险通知、退款状态通知等事件路径。

### 问题 2：挂号收费单创建路径存在同步返回与事件创建的逻辑矛盾

- 严重程度：严重
- 所在位置：上一轮产出的“挂号、收费与候诊”；“收费、发票和日结闭环”；`POST /api/registrations` API；关键事件表 `RegistrationCreatedEvent` 与 `ChargeBillCreatedEvent`。
- 问题描述：挂号创建接口响应要求直接返回 `chargeBillId`，但同一接口副作用又写“发布 `RegistrationCreatedEvent`，同步或异步创建挂号收费单”；关键事件表中 `RegistrationCreatedEvent` 的消费者包含 `billing-service`，说明收费单可能异步创建。如果采用异步创建，挂号接口无法可靠返回 `chargeBillId`；如果采用同步创建，则 `RegistrationCreatedEvent` 再被 `billing-service` 消费创建费用可能造成重复创建或金额冲突。
- 改进建议：固定挂号收费的唯一默认落地路径。建议选择“同步创建费用并返回 `chargeBillId`”，则 `RegistrationCreatedEvent` 不再由 `billing-service` 消费创建挂号费用，只用于患者/通知读模型；或选择“异步事件创建费用”，则挂号接口响应改为 `chargeBillPending=true`，补充 `GET /api/registrations/{id}` 或费用查询轮询规则、事件失败重放和支付入口可用条件。两种模式不要同时作为默认实现。

### 问题 3：状态枚举仍有多处不闭合，归档映射与状态机、API 返回值不一致

- 严重程度：一般
- 所在位置：上一轮产出的“核心状态机”；“病案归档边界状态映射”；挂号、门诊、医嘱、药房和病历相关 API 表。
- 问题描述：部分归档状态口径仍有可编码歧义。例如 `Registration` 状态机定义 `VISITING`、`COMPLETED`，`QueueTicket` 定义 `IN_VISIT`、`FINISHED`，归档映射对挂号 requiredStatus 写 `QUEUED`、`COMPLETED` 或 `CANCELLED`，但 `QUEUED` 是挂号状态、不是候诊完成状态，容易让实现误把已入队但未接诊的挂号视为可归档。退药状态中 `DispenseRecord`、`PharmacyReturnRecord` 和 API 返回值也存在 `RETURN_CANCELLED`、`CANCELLED`、恢复 `DISPENSED` 等口径不清。正式病历 `ARCHIVED_READONLY` 与归档映射中 `CONFIRMED` 的关系也需闭合。
- 改进建议：为每个核心对象补一张“唯一状态枚举表”，并让状态机、API 响应、归档映射、前端筛选字段完全引用同一组状态。挂号归档应区分 `Registration.status` 与 `QueueTicket.status` 的组合条件。退药应统一 `PharmacyReturnRecord.status` 与 `DispenseRecord.dispenseReturnStatus` 的映射。正式病历应明确归档后是否从 `CONFIRMED` 转为 `ARCHIVED_READONLY`，以及归档检查接受哪些病历状态。

### 问题 4：处方撤回、未发药退款和药房取消链路缺少跨服务事件闭环

- 严重程度：严重
- 所在位置：上一轮产出的“处方、模板、AI 审核、收费与药房”；处方/收费/药房 API 表；核心状态机 `Prescription`、`DispenseRecord`；关键事件表。
- 问题描述：处方确认后由 `PrescriptionConfirmedEvent` 创建费用，支付后由 `PrescriptionPaidEvent` 创建发药记录；但后续异常分支没有形成同等完整的事件闭环。`POST /api/prescriptions/{id}/withdraw` 只写“通知收费读模型取消待缴”，没有定义撤回事件、收费单取消事件或 `billing-service` 如何幂等取消已创建但未支付的处方费用。`POST /api/prescriptions/{id}/refund-requests` 写明未发药可退款，但退款成功后 `pharmacy-service` 的未发药取消接口只是“更新处方读模型”，没有对应跨服务事件进入关键事件表；`DispenseRecord` 状态机也未明确由哪个事件将未发药记录置为 `CANCELLED` 并同步 `Prescription.status=REFUNDED`。
- 改进建议：补齐处方异常分支事件和消费者。至少定义处方撤回事件或收费单取消命令的默认路径、未发药退款成功后的 `DispenseCancelledEvent` 或处方退款完成事件、对应 topic/payload/幂等键、`billing-service`/`pharmacy-service`/`prescription-service`/`medical-record-service` 的消费规则，并同步状态机和归档映射。

### 问题 5：AI 排班草案的流式生成与草案持久化顺序仍有实现缺口

- 严重程度：一般
- 所在位置：上一轮产出的“AI 排班草案”；“AI 医生排班”；AI 排班 API；AI 流式场景绑定矩阵。
- 问题描述：文档要求 `catalog-service` 创建草案后立即返回 `draftId`，并支持按 `streamSessionId` 恢复生成进度；但通用 `POST /api/ai/stream-sessions` 需要 `businessObjectType` 和 `businessObjectId`，AI 场景矩阵又把 AI 医生排班的业务对象写为 `SCHEDULE_SUGGESTION_DRAFT`。文档没有明确 `catalog-service` 是先创建空草案再以 draftId 调用 `ai-service` 创建流式会话，还是先调用 `ai-service` 再回写草案；也没有定义 AI final 的结构化结果如何幂等写入 `ScheduleSuggestionItem`、重复 final 或取消后的草案状态如何处理。
- 改进建议：补充 AI 排班生成时序。明确 `POST /api/catalog/schedule-suggestions` 在流式模式下先创建 `ScheduleSuggestionDraft(GENERATING)`，再以 `businessObjectId=draftId` 调用 `ai-service` 创建会话；定义 `AiStreamCompletedEvent` 或同步 final 回调由 `catalog-service` 幂等解析为明细的规则、重复 final 去重键、取消后的状态、降级后的可编辑状态和错误重试入口。

### 问题 6：影像 AI 分析的非流式与流式接口契约不一致，overlay 产出绑定不够明确

- 严重程度：一般
- 所在位置：上一轮产出的“检查、检验、AI 初步报告与影像分析”；`POST /api/medical-tech/images/{imageId}/analysis` API；AI 场景入口矩阵；Spring AI 集成设计。
- 问题描述：影像分析 API 请求包含 `streamMode`，响应直接返回 `analysisId`、`aiRecordId`、`findingText`、`overlayJson`；AI 场景矩阵则说影像 AI 分析支持文本说明流式、overlay final 返回。但 API 没有定义流式模式下是否返回 `sessionId/sseUrl`，也没有说明 overlay 是在 `AiStreamSession.final` 中产生后由哪个服务写入 `ImageAiAnalysisRecord`，或者由前端拿到 final 后再调用复核接口。
- 改进建议：为影像分析补充双模式契约。非流式返回完整 `analysisId/findingText/overlayJson`；流式返回 `analysisId/sessionId/aiRecordId/sseUrl`，并规定 final 事件中的 overlay payload 由 `medical-tech-service` 监听或回调后写入 `ImageAiAnalysisRecord`。同时定义 overlay schema、坐标系版本、final 解析失败时的降级记录和复核接口的前置状态。

### 问题 7：管理端基础资料接口仍以通用模式描述为主，缺少若干关键资源的可编码 DTO 和约束

- 严重程度：一般
- 所在位置：上一轮产出的“身份与基础资料 API”；“Catalog 管理端资源矩阵”；“管理端列表接口统一使用...”。
- 问题描述：文档对科室、员工、排班、药品、检查项目、检验项目、处置项目、处方模板等资源使用统一 CRUD 模式和资源矩阵说明，但没有为这些必做管理能力给出最小请求/响应 DTO。尤其是处方模板需要模板明细、药品快照、可见范围、个人/科室/公共归属、发布版本；检查/检验/处置项目需要价格、适用科室、启停版本、费用项映射；医生排班需要号源扣减、停诊、剩余号源和挂号服务快照字段。
- 改进建议：为目录资源补充最小 DTO 表，至少列出创建/编辑请求字段、列表项、详情字段、启停字段、版本快照字段和服务间快照查询字段。处方模板、排班、药品/项目价格、检查/检验/处置项目应优先补齐，因为它们直接影响处方、收费、挂号、医嘱和病案归档。

### 问题 8：微服务落地虽然已明确，但缺少 API 网关鉴权到下游授权的失败传播和前端处理契约

- 严重程度：一般
- 所在位置：上一轮产出的“认证授权与文档”；“网关 routes 与 Feign 配置”；“错误处理策略”；前端结构设计。
- 问题描述：文档定义了网关做 JWT 初步校验、业务服务做方法级授权、服务间 token scope 校验，但没有给出前端请求经网关到下游服务时的统一错误响应结构、权限版本过期后的刷新流程、角色切换后的旧 token 处理、网关与下游同时拒绝时的错误码优先级。需求要求统一登录、角色权限、前端路由守卫和多角色工作台；当前设计对服务间鉴权较完整，但对用户态授权失败在微服务链路中的传播还不够可编码。
- 改进建议：补充统一 `Result` 错误结构和鉴权错误码传播规则，明确网关拦截、下游业务服务拒绝、permissionsVersion 过期、角色切换、token 刷新或重新登录的前端处理。为 Axios 拦截器和路由守卫列出最小状态机，避免各页面自行处理 401/403/权限版本冲突。

## 历史迭代回顾

### 已解决的问题

- Spring AI 替换旧 HTTP Client 抽象、RAG/Prompt 模板、WebSocket 通知、AI 医生排班、影像 AI、微服务实际落地、患者预问诊、处置链路、医技 AI 初步报告复核、Outbox/Inbox 运维、日结导出语义等早期大块缺口已经不再作为本轮主要问题出现，说明总体功能覆盖已明显推进。本轮不要回退为模块化单体，也不要重新只写概念性扩展说明。
- 微服务服务边界、数据归属、网关 routes、Feign、服务间鉴权、部署联调、AI/RAG/流式能力和核心 API 面已基本展开；本轮重点不是“增加存在性说明”，而是修正微服务落地细节中的一致性、默认路径和可编码契约。

### 持续存在的问题

- 事件契约一致性是第 5、6、9、11 轮反复出现的严重问题。本轮必须作为最高优先级处理：跨服务事件目录、状态机发布事件、API 副作用、关键事件表必须逐项一致。凡是跨服务事件必须有完整契约；凡是本地副作用必须明确本地作用域，不能混入跨服务目录。
- API/DTO 可编码粒度是第 3、4、5、7、9、11 轮持续问题。本轮不需要无限扩展所有接口，但必须优先补齐当前指出的 Catalog 关键资源 DTO，以及与挂号收费、处方异常、AI 排班、影像分析、授权失败传播直接相关的请求/响应、状态、错误码和副作用。
- 状态机、状态枚举和归档映射不一致在第 3、7、8、10、11 轮多次出现。本轮必须建立或补强“唯一状态枚举表”，并确保状态机、API 返回、归档映射、前端筛选字段引用同一枚举，不要在 requiredStatus 中混写不存在或跨对象的状态。
- 跨服务异常分支闭环仍是反复风险，尤其是退款、退药、处方撤回、未发药取消、收费读模型、药房待办和病案归档之间的一致性。本轮必须把异常路径写成与主路径同等明确的 producer、consumer、状态流转和幂等规则。
- AI 流式入口与业务对象持久化的绑定从第 2、3、4、5、10、11 轮持续出现。本轮要具体闭合 AI 排班草案和影像 AI 分析两个场景：先创建哪个业务对象、如何创建流式会话、final 如何写库、重复 final/取消/降级如何处理。

### 新发现的问题

- 挂号创建接口同步返回 `chargeBillId` 与 `RegistrationCreatedEvent` 异步创建费用并存，是本轮明确指出的严重逻辑矛盾。必须固定唯一默认路径，不能继续保留“同步或异步均可”作为默认实现。
- 网关鉴权、下游授权失败、permissionsVersion 过期、角色切换和前端 Axios/路由守卫处理之间缺少统一错误传播契约，是本轮新增的微服务用户态授权链路问题。需要补齐可编码的错误结构、错误码优先级和前端状态机。
- 管理端基础资料虽已有矩阵，但处方模板、排班、药品/项目价格、检查/检验/处置项目等关键资源缺少最小 DTO，是本轮从“有资源矩阵”进一步推进到“能前后端并行编码”的新细化要求。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v11_copy_from_v10.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md
