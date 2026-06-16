# OOD 设计质量审查报告（第 17 轮，v2）

## 问题 1：患者登录和患者信息接口未按需求保留兼容入口，前端/验收对接存在断点

- 问题描述：需求文档明确要求后端患者管理提供 `api/patient/register`、`api/patient/login` 和 `api/patient/info`。当前设计只保留了 `POST /api/patient/register`，把登录统一收敛到 `POST /api/auth/login`，把患者资料读取改为 `GET /api/patient/profile`，但没有说明是否提供 `/api/patient/login`、`/api/patient/info` 的兼容转发、废弃策略或前端替换规则。由于本项目是教学交付，需求中给出的接口名很可能直接进入前端代码、Knife4j 验收或作业检查清单；设计直接改名而无兼容说明，会导致下游消费者无法判断应按需求接口实现，还是按架构设计接口实现。
- 所在位置：`a_v17_copy_from_v16.md` 的“患者资料与预问诊 API”中 `POST /api/patient/register`、`GET /api/patient/profile`；“基础资料、账号与权限 API”中 `POST /api/auth/login`；需求文件“核心任务二：传统业务模块开发”中明确列出患者注册、登录、信息获取接口。
- 严重程度：一般
- 改进建议：补充“需求接口兼容与统一认证入口”说明。可选择两种之一：一是保留 `POST /api/patient/login` 作为网关或 patient-service BFF，内部转发 `auth-service` 登录，并保留 `GET /api/patient/info` 作为 `GET /api/patient/profile` 的兼容别名；二是明确需求接口已被统一认证接口替代，并在接口映射表中列出旧接口、新接口、调用方迁移方式、Knife4j 展示位置和前端 API client 命名。无论选择哪种，都应保证需求中的接口名不会和最终实现/验收口径脱节。

## 问题 2：全系统事件目录缺少覆盖矩阵和裁剪口径，后续维护时仍容易再次漂移

- 问题描述：设计已经为全系统事件目录中的主要事件提供了关键事件表条目，例如 `ChargeBillCreatedEvent`、`PromptTemplatePublishedEvent`、`KnowledgeIndexReadyEvent`、`SettlementGeneratedEvent` 和 `NotificationRequestedEvent` 均能在关键事件表中找到 producer、topic、consumer、payload、幂等和失败处理字段。因此当前不宜认定这些事件“缺少契约”。但文档仍存在一个落地治理缺口：它同时定义“全系统跨服务事件目录”“医嘱链路最小依赖事件”和“关键事件表”，却没有一个可核对的覆盖矩阵说明全系统目录中每个事件的实现等级、是否属于最小联调必需、是否允许教学环境裁剪、是否必须配置 Outbox/Inbox 和死信重放。当前尾部约束只说状态机、Saga 或 API 副作用新增跨服务事件时必须同步补关键事件表，不能帮助实现者或验收者快速判断“全系统目录事件是否都要在本轮完成”和“哪些事件只影响管理通知/缓存刷新”。在后续编码或继续迭代时，目录、状态机、API 副作用和关键事件表仍可能再次出现口径漂移。
- 所在位置：`a_v17_copy_from_v16.md` 的“异步事件边界”全系统跨服务事件目录、医嘱链路最小依赖事件说明，以及“事件契约/关键事件表”后的同步约束说明。
- 严重程度：轻微
- 改进建议：新增“事件目录覆盖矩阵”，逐项列出全系统事件目录中的事件名称、是否已进入关键事件表、是否属于 P0 最小联调、是否属于医嘱链路最小依赖、是否需要 Outbox/Inbox、是否需要通知投递、是否允许教学环境裁剪、对应状态机/API 副作用位置。对非 P0 事件应明确“不是最小验收阻塞项”；对 P0 事件应明确必须在关键事件表、状态机和最小验收脚本中一致出现。该问题的定位应是可维护性和防漂移增强，而不是当前事件字段不可编码。

## 问题 3：通知系统缺少 NotificationRequestedEvent 的生产规则矩阵，业务动作到通知的落地映射仍需实现者自行推断

- 问题描述：文档已统一通知事件名为 `NotificationRequestedEvent`，并定义了通知 API、WebSocket topic 和通知类型。但哪些业务事件由通知服务直接订阅生成通知，哪些业务服务需要显式发布 `NotificationRequestedEvent`，缺少逐场景映射。正文同时出现“业务服务发布 `NotificationRequestedEvent` 或被通知服务订阅的业务事件”两种路径，如果不为候诊叫号、支付成功、检查/检验结果完成、处置完成、AI 高风险、处方待支付、发药完成、退药退款、病案可归档、AI 排班草案完成、日结生成完成等类型固定 producer 和来源事件，实现时容易出现重复通知或漏通知。
- 所在位置：`a_v17_copy_from_v16.md` 的“通知”核心抽象、“通知 API”、“WebSocket 通知设计”、`NotificationRequestedEvent` 关键事件表项。
- 严重程度：一般
- 改进建议：补充通知触发矩阵，按通知类型列出 source event、是否由 `notification-service` 直接消费业务事件生成、是否由业务服务显式发布 `NotificationRequestedEvent`、目标用户/角色计算规则、幂等键、落表要求、是否需要 WebSocket 推送、REST 补拉展示字段。对同一业务事件应固定唯一通知生成路径，避免“业务事件订阅”和“NotificationRequestedEvent”双路径并存。

## 问题 4：AI 流式 completion 的最终结果回写路径仍存在双入口，缺少冲突优先级和幂等仲裁

- 问题描述：病历生成设计允许流式 final “由 `medical-record-service` 消费 `AiStreamCompletedEvent(scene=MEDICAL_RECORD_DRAFT)` 或调用 final 回写接口幂等落入同一草稿”。这保留了事件消费和显式接口回写两个入口，但文档没有说明两者同时到达、先后乱序、内容版本不一致、接口写入后事件重放、事件写入后接口重试时如何仲裁。虽然草稿回写接口定义了 `draftId + streamSessionId + finalVersion` 幂等键，并列出 `FINAL_VERSION_CONFLICT`，但没有定义不同 `finalVersion`、不同 `parseStatus` 或不同 `finalResultRef` 的冲突处理。下游编码时仍需自行决定是拒绝、覆盖、保留首个结果，还是生成新草稿版本。
- 所在位置：`a_v17_copy_from_v16.md` 的“AI 病历自动生成、病历草稿与正式病历”；病历 API 中 `POST /api/medical-records/drafts/{draftId}/ai-final`；`AiStreamCompletedEvent` 关键事件表项。
- 严重程度：一般
- 改进建议：固定 final 回写的主路径和仲裁规则。例如规定事件消费为默认路径，`/ai-final` 仅作为 ai-service 或补偿任务的内部命令；同一 `draftId + streamSessionId` 只接受单调递增且唯一的 `finalVersion`；同版本不同内容返回 `FINAL_VERSION_CONFLICT` 并进入运维审计；更高版本只在上一版本 parse failed 或人工重试时允许替代，并生成草稿版本记录。同步补充接口错误码、状态机转移和运维重放规则。

## 问题 5：AI 排班草案的生成/应用状态未纳入唯一状态枚举表，API 与领域对象状态口径不够闭合

- 问题描述：设计正文和 AI 排班 API 多次使用 `ScheduleSuggestionDraft` 的 `status/generationStatus`，包括 `GENERATING`、`COMPLETED`、`DEGRADED_EDITABLE`、`GENERATE_FAILED_EDITABLE`、`CANCELLED`、只读、已应用等语义。但“唯一状态枚举表”没有列出 `ScheduleSuggestionDraft`，导致草案生成状态、采纳/应用状态、取消状态是否是一个字段还是多个字段不明确。AI 排班是需求明确的必做能力，管理端需要据此恢复流式中断、继续编辑、部分应用和只读展示；状态口径缺失会影响前端按钮、后端校验和接口返回一致性。
- 所在位置：`a_v17_copy_from_v16.md` 的“AI 排班草案”、“AI 医生排班”行为契约、“AI 排班 API”、“唯一状态枚举表”。
- 严重程度：一般
- 改进建议：将 `ScheduleSuggestionDraft` 和必要的 `ScheduleSuggestionItem` 纳入状态枚举或状态机表。明确 `generationStatus`、`draftStatus`、`applyStatus` 是否拆分；列出允许状态、动作、前置条件、写入服务、事件副作用、幂等键和终态。尤其需要定义 `GENERATE_FAILED_EDITABLE`、`DEGRADED_EDITABLE`、`CANCELLED`、`APPLIED/PARTIALLY_APPLIED`、`READONLY` 的关系，保证管理端恢复和应用逻辑可直接编码。

## 问题 6：微服务数量和工程蓝图过重，缺少教学项目的最小可运行服务裁剪边界

- 问题描述：需求明确补充“整体采用微服务架构”，当前设计响应了这一点，但服务拆分达到 14 个后端业务/支撑服务加网关、前端、基础设施，并要求独立 schema、Outbox/Inbox、服务级 Knife4j、ops 聚合、service token、RabbitMQ 或 HTTP poller。这在真实落地上可行，但对教学项目来说实现成本极高。文档给了最小验收脚本，却没有定义“最小可运行微服务集”和“可合并但仍满足微服务约束的服务边界”。如果学生团队直接按当前拆分编码，可能无法在课程周期内完成；如果自行合并服务，又会违反“微服务作为实际落地形态”的补充约束。
- 所在位置：`a_v17_copy_from_v16.md` 的“微服务划分/服务总览”、“Docker Compose 服务清单”、“最小验收脚本”。
- 严重程度：一般
- 改进建议：补充“教学最小微服务落地档位”。例如固定 P0 必须独立部署的服务：`api-gateway`、`auth-service`、`catalog-service`、`outpatient/registration` 边界、`billing-service`、`ai-service`、`notification-service`、`medical-record-service`，并说明哪些服务可以在教学实现中合并为同一部署单元但保持独立 schema/API/包边界，哪些必须独立。或者坚持全部独立部署，则需要给出每个服务的 P0/P1 API 清单、可延期能力和端到端演示最短路径，降低实现者对 14 个服务同时完备实现的误解。

## 修订说明（v2）

| 质询意见 | 回应 |
|---------|------|
| 上一版问题 2 证据不足，点名的 `PromptTemplatePublishedEvent`、`KnowledgeIndexReadyEvent`、`SettlementGeneratedEvent` 等已在关键事件表中覆盖。 | 接受。已重新核对待审查文档的全系统事件目录和关键事件表，确认上述事件以及 `ChargeBillCreatedEvent`、`NotificationRequestedEvent` 等均有关键事件表条目。已将问题 2 从“关键事件表未覆盖全部事件/当前契约缺失”改写为“缺少覆盖矩阵和裁剪口径的治理性缺口”。 |
| 上一版问题 2 混用了“事件契约缺失”和“缺少覆盖校验清单”两个结论，建议拆分或收敛。 | 接受。v2 将该问题收敛为可维护性和防漂移问题，严重程度从“一般”调整为“轻微”，并明确其影响不是当前事件字段不可编码，而是后续实现等级、最小联调范围和裁剪口径不易核对。 |
| 修订版应明确每个问题是当前实现不可编码的缺口还是文档可维护性增强建议。 | 已处理。问题 1、3、4、5、6 均影响接口消费、通知落地、流式回写仲裁、排班状态闭合或教学落地边界，属于下游实现可编码性/可执行性问题；问题 2 明确标注为治理性和防漂移增强建议。 |
