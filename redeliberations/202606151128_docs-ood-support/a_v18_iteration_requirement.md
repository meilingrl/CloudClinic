根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

1. 问题描述：患者登录和患者信息接口未按需求保留兼容入口，前端/验收对接存在断点。
   - 严重程度：一般
   - 改进建议：补充“需求接口兼容与统一认证入口”说明。保留或明确映射 `POST /api/patient/login`、`GET /api/patient/info` 与统一认证/患者资料接口的关系，说明兼容转发、废弃策略、前端 API client 命名、Knife4j 展示位置和验收口径。

2. 问题描述：全系统事件目录缺少覆盖矩阵和裁剪口径，后续维护时仍容易再次漂移。
   - 严重程度：轻微
   - 改进建议：新增“事件目录覆盖矩阵”，逐项列出事件名称、是否进入关键事件表、是否属于 P0 最小联调、是否属于医嘱链路最小依赖、是否需要 Outbox/Inbox、是否需要通知投递、是否允许教学环境裁剪、对应状态机/API 副作用位置。明确非 P0 事件不是最小验收阻塞项，P0 事件必须在关键事件表、状态机和最小验收脚本中一致出现。

3. 问题描述：通知系统缺少 `NotificationRequestedEvent` 的生产规则矩阵，业务动作到通知的落地映射仍需实现者自行推断。
   - 严重程度：一般
   - 改进建议：补充通知触发矩阵，按通知类型列出 source event、是否由 `notification-service` 直接消费业务事件生成、是否由业务服务显式发布 `NotificationRequestedEvent`、目标用户/角色计算规则、幂等键、落表要求、是否需要 WebSocket 推送、REST 补拉展示字段。对同一业务事件固定唯一通知生成路径，避免重复通知或漏通知。

4. 问题描述：AI 流式 completion 的最终结果回写路径仍存在双入口，缺少冲突优先级和幂等仲裁。
   - 严重程度：一般
   - 改进建议：固定 final 回写主路径和仲裁规则。明确事件消费与 `/ai-final` 内部命令的优先级、同一 `draftId + streamSessionId` 的 `finalVersion` 单调与唯一规则、同版本不同内容冲突处理、更高版本替代条件、草稿版本记录、接口错误码、状态机转移和运维重放规则。

5. 问题描述：AI 排班草案的生成/应用状态未纳入唯一状态枚举表，API 与领域对象状态口径不够闭合。
   - 严重程度：一般
   - 改进建议：将 `ScheduleSuggestionDraft` 和必要的 `ScheduleSuggestionItem` 纳入状态枚举或状态机表。明确 `generationStatus`、`draftStatus`、`applyStatus` 是否拆分，列出允许状态、动作、前置条件、写入服务、事件副作用、幂等键和终态，尤其定义 `GENERATE_FAILED_EDITABLE`、`DEGRADED_EDITABLE`、`CANCELLED`、`APPLIED/PARTIALLY_APPLIED`、`READONLY` 的关系。

6. 问题描述：微服务数量和工程蓝图过重，缺少教学项目的最小可运行服务裁剪边界。
   - 严重程度：一般
   - 改进建议：补充“教学最小微服务落地档位”。固定 P0 必须独立部署的服务，并说明哪些服务可在教学实现中合并为同一部署单元但保持独立 schema/API/包边界，哪些必须独立；或坚持全部独立部署时，给出每个服务的 P0/P1 API 清单、可延期能力和端到端演示最短路径。

## 历史迭代回顾

- 已解决的问题：早期关于 Spring AI 替代旧 HTTP Client、AI 流式基础接口、WebSocket/REST 通知基础、AI 排班基础模型、影像 AI 分析、Prompt/RAG、微服务拆分、管理端基础资料、收费/发票/日结、跨服务状态机、关键事件表、退款/退药、医技复核、运维事件 API、病案归档边界等大类问题已逐步被当前设计吸收。第 17 轮质询确认当前诊断报告证据充分，且事件目录问题已收敛为治理性和防漂移增强，而不是当前事件字段不可编码。
- 持续存在的问题：接口名称与需求/验收口径对齐、事件目录与关键事件表/状态机/API 副作用之间的可核对关系、通知触发唯一生产路径、AI 流式 final 回写仲裁、AI 排班状态闭合、教学项目微服务落地裁剪边界仍是反复出现或与历史问题同源的收敛点，应重点一次性补齐。
- 新发现的问题：本轮新增或重新聚焦的问题包括患者登录/信息接口兼容入口、全系统事件目录覆盖矩阵、`NotificationRequestedEvent` 生产规则矩阵、AI completion final 双入口仲裁、`ScheduleSuggestionDraft` 状态枚举闭合，以及教学最小微服务落地档位。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v17_copy_from_v16.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md
