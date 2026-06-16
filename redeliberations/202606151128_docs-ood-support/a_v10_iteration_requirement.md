根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件 B 诊断报告经质询确认，质询结果为 `LOCATED`。第 10 轮修订应在保持“微服务作为实际落地架构”的前提下，集中修复以下质量问题：

1. **事件契约约束与关键事件表不一致**
   - 严重程度：严重
   - 问题：事件目录、状态机发布事件和关键事件表纳入了大量跨服务事件，但后文又声明跨服务只依赖少数医嘱链路事件和退款/支付事实，范围说明互相冲突。
   - 改进建议：区分“医嘱链路跨服务最小依赖事件”和“全系统跨服务事件”；逐项核对跨服务事件的 producer、consumer、topic、payload、幂等键、失败处理和读模型副作用；本地事件统一用 `Local...Event` 标识并从跨服务事件目录移除。

2. **`TreatmentManualReviewResolvedEvent` 发布规则不唯一**
   - 严重程度：一般
   - 问题：处置人工处理闭合接口写成发布 `TreatmentManualReviewResolvedEvent` 或读模型更新事件，但事件目录、状态机和关键事件表均将该事件作为跨服务事件。
   - 改进建议：固定人工处理闭合必须发布 `TreatmentManualReviewResolvedEvent`；服务内读模型更新只能作为额外本地事件，不得替代跨服务事件；补充 `allowArchive=false`、`financialAdjustmentRef` 缺失和结论变更时的消费规则。

3. **处方退药后的处方状态口径不闭合**
   - 严重程度：一般
   - 问题：药房退药流程设计了发药记录退回和退药完成事件，但处方主状态、子状态、详情 DTO 和病案归档映射没有明确退药完成后的统一口径。
   - 改进建议：补齐处方服务对退药事件的状态模型。可以新增处方级 `RETURN_REQUESTED`、`RETURNED`、`PARTIAL_RETURNED`，也可以明确主状态保持 `DISPENSED` 并以 `dispenseReturnStatus` 子状态表达；无论选择哪种，都必须同步更新归档资料清单、归档边界映射、`PharmacyReturnCompletedEvent` 消费规则和处方详情 DTO。

4. **多个核心业务资源缺少详情或列表查询 API**
   - 严重程度：严重
   - 问题：处方、药房发药/退药、正式病历、病案、医技任务/结果/影像附件、处置任务/执行记录/人工处理等核心资源缺少最小查询契约，前端工作台和病案资料归集仍需自行推断。
   - 改进建议：补充最小查询矩阵，至少覆盖 `GET /api/prescriptions`、`GET /api/prescriptions/{id}`、处方 AI 审核记录查询、`GET /api/pharmacy/dispenses`、`GET /api/pharmacy/dispenses/{id}`、`GET /api/pharmacy/returns/{id}`、`GET /api/medical-records`、`GET /api/medical-records/{id}`、`GET /api/case-archives/{id}`、`GET /api/case-archives/{id}/materials`、`GET /api/medical-tech/tasks/{taskId}`、`GET /api/medical-tech/results/{resultId}`、影像附件详情、`GET /api/treatment/tasks/{taskId}`、`GET /api/treatment/execution-records/{recordId}`、`GET /api/treatment/manual-reviews/{id}`。每个查询接口需给出调用角色、筛选字段、响应 DTO、权限范围、归档或已锁定后的只读规则。

5. **医嘱订单缺少列表、详情、取消和退款入口**
   - 严重程度：一般
   - 问题：检查、检验、处置订单状态机包含取消、退款、任务创建、结果完成等动作，但 API 契约只有创建和确认，和状态机动作不匹配。
   - 改进建议：补充 `GET /api/outpatient/orders`、`GET /api/outpatient/orders/{id}`、`POST /api/outpatient/orders/{id}/cancel`、`POST /api/outpatient/orders/{id}/refund-requests`，或明确退款统一从 billing 发起但订单服务提供状态校验接口。响应中应包含 `orderType`、支付引用、任务引用、结果引用、退款引用、当前状态、版本和可执行动作。

6. **患者注册/登录职责边界仍有歧义**
   - 严重程度：一般
   - 问题：`auth-service` 负责账号、登录和 JWT 签发，`patient-service` 负责患者档案，但患者注册 API 放在 `patient-service` 且可直接返回 `accessToken`，容易导致账号与患者档案双写或补偿不清。
   - 改进建议：明确患者注册默认编排方、事务边界、失败补偿、幂等业务键、账号绑定失败重试 API、手机号/身份证冲突错误码、accessToken 签发服务和返回链路。

7. **日结差异调整归属和汇总规则语义冲突**
   - 严重程度：一般
   - 问题：`SettlementAdjustment` 被描述为绑定某个日结的解释性调整项，但又规定确认后的调整项参与下一次未锁定日结汇总，导致调整项所属日结和生效日结不明确。
   - 改进建议：明确 `SettlementAdjustment` 的 `sourceSettlementId`、`effectiveSettlementId`、`businessDate`、`adjustmentApplyMode` 等归属字段和汇总规则；规定锁定前调整是否回写当前日结、锁定后调整是否进入下一发生日日结、作废时如何处理已确认调整；同步更新日结详情 DTO、导出 DTO 和 `SettlementAdjustmentConfirmedEvent` payload。

8. **`medical-record-service` 对跨服务资料读取依赖不够明确**
   - 严重程度：一般
   - 问题：病案归档资料清单要求从多个服务读取或消费资料，但没有明确同步查询、读模型订阅或混合策略的优先级，也缺少服务间查询接口、超时和降级规则。
   - 改进建议：补充病案归档资料来源映射的实现策略列：事实源服务、推荐读取方式、服务间 API、读模型事件、允许最大滞后、读取失败时 blocking/warning 规则、重试策略。正式归档动作建议对关键 blocking 资料实时校验，非关键 warning 资料可使用读模型校验并记录滞后风险。

9. **AI 场景接口引用 `/api/ai/scenes/*` 但缺少最小契约**
   - 严重程度：一般
   - 问题：AI 场景入口矩阵引用多个 `/api/ai/scenes/*` URL，但 API 契约只定义了流式会话、Prompt 和 RAG 管理接口，没有定义非流式场景调用契约。
   - 改进建议：补充统一非流式场景接口，例如 `POST /api/ai/scenes/{scene}/invoke`，定义 `scene`、`businessObjectType`、`businessObjectId`、`inputRef/inlineInput`、`ragEnabled`、`promptVersion`、`clientRequestId`、调用方 scope、返回 `aiRecordId`、`parsedResult`、`rawTextRef`、`ragRefs`、`degraded`、`riskLevel`、`parseStatus`。若不暴露通用 scenes API，则删除矩阵中的 URL 形态，改为业务服务内部 Feign client 契约并列出接口。

10. **影像附件上传/读取缺少接口**
    - 严重程度：一般
    - 问题：影像 AI 分析展示已建模 `ImageAttachment` 和 `ImageAiAnalysisRecord`，但缺少影像或示例图片如何上传、选择、绑定任务、读取缩略图/原图/overlay 资源的接口。
    - 改进建议：补充 `POST /api/medical-tech/tasks/{taskId}/attachments`、`GET /api/medical-tech/images/{imageId}`、`GET /api/medical-tech/images/{imageId}/content` 或预签名 URL、`GET /api/medical-tech/tasks/{taskId}/images` 等最小接口；明确示例图片来源、存储引用、缩略图、访问权限、overlay 坐标系和归档快照引用。

## 历史迭代回顾

- 已解决的问题：第 1 轮至第 8 轮中关于 Spring AI 替代旧 HTTP Client、AI 流式响应、WebSocket 通知、AI 排班、影像 AI 独立建模、Prompt/RAG 工程化、费用/发票/日结、处置管理、处方模板、病案归档、微服务实际落地、服务间鉴权、部署联调、退款闭环、医技 AI 初步报告复核、处置人工闭合、Outbox/Inbox 运维接口等问题，在第 9 轮诊断中已不再作为主要缺陷出现，说明总体能力覆盖已经基本完成。第 10 轮不得退回模块化单体，也不得把微服务仅写成未来拆分说明。
- 持续存在的问题：事件契约一致性、核心查询 API 覆盖、病案归档资料来源、状态机动作与 API 对齐、处方/药房退药闭环、日结调整语义仍在多轮反馈中反复出现，应作为本轮重点修复对象。
- 新发现的问题：第 9 轮新增或进一步明确了患者注册与账号职责边界、AI 非流式 scenes 入口契约、影像附件上传/读取闭环、医嘱订单列表/详情/取消/退款入口等可编码性缺口，应纳入第 10 轮统一修订。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v9_design_v1.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md

