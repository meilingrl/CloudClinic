# v19 OOD 设计质量审查报告

## 问题 1：P0 事件清单与最小验收脚本仍不一致，`CaseArchivedEvent`、`PermissionChangedEvent`、`NotificationRequestedEvent` 缺少确定触发步骤

- 问题描述：设计在事件覆盖矩阵中要求 P0 最小验收覆盖 `CaseArchivedEvent`、`PermissionChangedEvent` 和 `NotificationRequestedEvent`，并声明 P0 事件必须同时出现在关键事件表、状态机和最小验收脚本中。但后文“微服务最小独立部署清单”和“最小验收脚本”只要求病案归档检查返回 ready 或 blocking，并未要求执行正式归档动作，也没有要求保存正式病历后调用归档接口，因此不会必然产生 `CaseArchivedEvent`。同一脚本只要求登录、刷新、角色切换、退出和权限读取，未要求修改角色权限或员工账号绑定，因此不会必然产生 `PermissionChangedEvent`。通知验收也只要求能看到候诊、支付、医技结果、处置完成或发药通知，而这些通知在通知触发矩阵中大多由 `notification-service` 直接消费业务事件生成，不会必然产生 `NotificationRequestedEvent`。这使 P0 验收口径自相矛盾：按事件清单判定应失败，按脚本执行又可能通过。
- 所在位置：`a_v19_design_v2.md` 的“事件目录覆盖矩阵”；“微服务最小独立部署清单”；“联调工程约定/最小验收脚本”；“通知触发矩阵”。
- 严重程度：严重。
- 改进建议：统一 P0 验收口径。若这三个事件确实是 P0 必测事件，应在最小脚本中增加确定触发动作：保存正式病历并调用 `POST /api/case-archives/archive` 断言 `CaseArchivedEvent`；执行角色权限变更或员工账号绑定/停用断言 `PermissionChangedEvent`；执行一个矩阵中规定显式发布通知请求的动作，例如 AI 高风险、病案可归档提醒或 AI 排班生成完成，断言 `NotificationRequestedEvent`。若不希望 P0 覆盖这些事件，则应从 P0 事件清单中移除，并改为 P1/完整交付必测项。

## 问题 2：原需求显式接口路径只保留了患者入口兼容，其他关键接口缺少兼容映射，可能导致验收和前端联调断点

- 问题描述：需求文档明确列出多个后端接口路径，包括医生列表/详情、挂号创建/列表/取消、智能分诊、处方创建/列表/审核、病历生成等。v19 只专门补充了 `POST /api/patient/login`、`GET /api/patient/info`、`POST /api/patient/register` 的兼容入口；其余显式路径在设计中被替换为 RESTful 新路径或业务 BFF 路径，但没有提供旧路径到新路径的兼容转发、废弃策略、Knife4j 展示位置和前端 API client 命名。若课程验收脚本、已有前端 TODO 或学生实现按需求中的路径对接，会出现路径级断点。
- 所在位置：`a_v19_design_v2.md` 的“需求接口兼容与统一认证入口”；“患者资料与预问诊 API”；“基础资料、账号与权限 API”；“挂号、门诊、医嘱与处置 API”；“处方、收费、药房、病历 API”。对应用户需求位于 `requirement.md` 的传统业务接口、智能分诊接口、处方接口和病历生成接口要求。
- 严重程度：严重。
- 改进建议：新增“需求接口兼容矩阵”，逐项覆盖需求中显式列出的接口。例如将 `api/doctor/list`、`api/doctor/detail` 映射到 `catalog-service` 医生/员工查询；将 `api/registration/create/list/cancel` 映射到 `/api/registrations` 及取消接口；将 `api/triage/consult` 映射到预问诊分诊 BFF；将 `api/prescription/create/list/check` 映射到处方创建、列表和 AI 审核接口；将 `api/medical-record/generate` 映射到病历草稿生成接口。每项应说明是否保留网关转发、响应 DTO 是否同构、Knife4j 分组、前端 client 命名和未来废弃策略。

## 问题 3：AI 高风险通知的唯一生产路径仍不够可编码，业务接口副作用、事件表和通知矩阵存在职责漂移

- 问题描述：v19 试图收敛 AI 高风险通知，但不同位置仍给出不同的执行口径。处方审核行为契约写成高风险由 `ai-service` 统一发布 `AiHighRiskDetectedEvent` 并按矩阵显式发布 `NotificationRequestedEvent`；部分业务 API 表又写“高风险按矩阵显式发布 `NotificationRequestedEvent`”，容易理解为业务服务在接口处理时直接发布；关键事件表则写 `AiHighRiskDetectedEvent` 的消费者包括相关业务服务和 `ai-service` 内部通知请求生成器，且由 `ai-service` 或场景归属业务服务发布通知请求。通知触发矩阵却只写 `ai-service` 显式发布 `NotificationRequestedEvent`。这些描述没有固定每个场景到底由谁发布通知请求、使用哪个 `sourceEventId`、如何避免 ai-service 与业务服务同时发布、通知请求失败时由哪个服务重试。
- 所在位置：`a_v19_design_v2.md` 的“处方、模板、AI 审核、收费与药房”行为契约；“挂号、门诊、医嘱与处置 API”中的 AI 诊断接口；“医技、影像分析与结果 API”；“处方、收费、药房、病历 API”中的处方 AI 审核接口；“关键事件表”中 `AiHighRiskDetectedEvent` 与 `NotificationRequestedEvent`；“通知触发矩阵”的 AI 高风险提醒行。
- 严重程度：一般。
- 改进建议：为 AI 高风险增加按场景的生产者矩阵，固定唯一推荐路径。建议统一为：`ai-service` 在产生高风险 AI 记录的同一事务或 Outbox 中发布 `AiHighRiskDetectedEvent`，并由唯一的 `ai-service` 通知请求生成器派生 `NotificationRequestedEvent`；业务服务只消费高风险事件更新风险读模型或人工确认要求，不再直接发布同类通知请求。若某些场景必须由业务服务派生通知，则逐场景列明 producer、幂等键、`sourceEventId`、重试/死信归属，并删除“ai-service 统一发布通知请求”的泛化表述。

## 问题 4：完整交付能力和 P0 冒烟能力边界仍混在同一档位，容易误导实现优先级和验收范围

- 问题描述：设计在“微服务最小独立部署清单”中将 P0 定义为最短业务脚本联调，但同一 P0 行又要求 WebSocket、REST 补拉、AI 流式取消/补拉/状态/final、Prompt 模板编辑发布、知识文档导入或模拟索引、RAG 检索测试、影像 AI 分析、AI 排班草案生成和应用、发票、日结、退款、病案归档、运维死信入口均可运行。后文最小验收脚本又只覆盖其中一部分，例如未要求影像 AI 分析复核、发票/日结实际操作、退款路径、正式归档动作。这样 P0 同时承担“最短冒烟脚本”和“完整交付必过能力”两个口径，执行者无法判断 P0 失败边界：是脚本未覆盖可通过，还是能力不可运行即失败。
- 所在位置：`a_v19_design_v2.md` 的“微服务最小独立部署清单”；“联调工程约定/最小验收脚本”；“修订说明（v19）”关于 P0 可延期能力的修改说明。
- 严重程度：一般。
- 改进建议：将验收分层拆清楚：P0 行只保留独立部署前提和最短脚本必测能力；另设“完整交付必过能力清单”或 P1 必测矩阵，逐项列出 Prompt/RAG、影像 AI、AI 排班、发票日结、退款、归档、运维死信等能力的具体触发接口、断言事件和可接受 mock 范围。若某能力必须在 P0 可运行但不进入最短脚本，应明确它属于“环境健康检查/接口可用性断言”还是“业务流程断言”，避免实现团队按不同标准解读。
