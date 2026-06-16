# OOD 设计质量审查报告（第 28 轮）

## 问题 1：P0 最小验收脚本仍保留旧的处方主链路，未强制处方 AI 审核前置

- 问题描述：文档在 P0 验收矩阵和 v28 修订说明中要求处方链路必须先创建处方草稿，再调用 `POST /api/prescriptions/{id}/ai-review` 生成与当前处方版本匹配的 `PrescriptionAiReviewRecord(reviewStatus=READY_FOR_CONFIRM)`，然后医生确认处方。但“最小验收脚本”段落仍只描述“创建一个处方”后由 `prescription-service` 消费支付事实并发布 `PrescriptionPaidEvent`，没有把 AI 审核接口、审核记录状态、确认接口绑定审核记录作为脚本步骤和断言条件。该处与处方确认 API 的 `AI_REVIEW_REQUIRED` 前置不一致，可能导致实现者或验收脚本跳过 AI 审核，形成能通过脚本文字但不满足核心接口契约的实现。
- 所在位置：`微服务最小独立部署清单` 的 P0 最短端到端演示、`P0 验收矩阵` 的“处方与药房发药”、`最小验收脚本` 段落，以及末尾 `修订说明（v28）` 中“P0 处方主链路与处方确认 AI 审核前置条件不一致”的修订项。
- 严重程度：高。
- 改进建议：同步修改“最小验收脚本”段落，明确 P0 处方链路的固定步骤为：创建处方草稿、调用处方 AI 审核接口、等待或直接获得 `READY_FOR_CONFIRM` 审核记录、确认处方时传入 `aiReviewRecordId`、再支付和发药。脚本断言应包含 `PrescriptionAiReviewRecord.reviewStatus=READY_FOR_CONFIRM`、审核记录处方版本与当前处方版本一致、确认后审核记录转为 `CONFIRMED_BOUND` 或等价绑定状态、未传审核记录时确认接口返回 `AI_REVIEW_REQUIRED`。

## 问题 2：`Prescription.status=AI_REVIEWED` 与独立 `PrescriptionAiReviewRecord` 状态模型存在双口径

- 问题描述：文档已将处方 AI 审核独立建模为 `PrescriptionAiReviewRecord`，并要求处方确认绑定当前版本且 `reviewStatus=READY_FOR_CONFIRM` 的审核记录。但 `Prescription.status` 仍保留 `AI_REVIEWED`，撤回前置也允许 `AI_REVIEWED`，归档边界把 `DRAFT/AI_REVIEWED` 视作处方草稿类状态。与此同时，处方 AI 审核接口只声明创建或更新审核记录，没有明确是否、何时、由谁把处方主状态推进为 `AI_REVIEWED`，也没有说明处方明细变更、审核记录 `SUPERSEDED`、审核记录 `CONFIRMED_BOUND` 后 `Prescription.status` 如何回退或转移。下游实现会面临两套状态源：前端按钮和列表筛选可能看 `Prescription.status`，确认接口又看 `PrescriptionAiReviewRecord.reviewStatus`，二者容易不一致。
- 所在位置：`核心状态机 / 唯一状态枚举表` 中 `Prescription.status`，`跨服务事实源状态表` 中 `Prescription` 与 `PrescriptionAiReviewRecord`，`处方、收费、药房、病历 API` 中 `POST /api/prescriptions/{id}/ai-review` 和 `POST /api/prescriptions/{id}/confirm`，`病案归档边界状态映射` 中“处方草稿”。
- 严重程度：高。
- 改进建议：二选一收敛口径。推荐移除 `Prescription.status=AI_REVIEWED`，处方主状态保持 `DRAFT` 直到确认，AI 审核完成度完全由 `PrescriptionAiReviewRecord.reviewStatus` 和处方详情中的 `currentAiReviewRecord` 表达；前端按钮、撤回前置和归档判断均改读审核记录。若保留 `AI_REVIEWED`，必须补充精确定义：哪个接口写入该状态、处方版本变更时如何回到 `DRAFT`、旧审核 `SUPERSEDED` 时主状态如何处理、确认成功后如何从 `AI_REVIEWED` 转到 `CONFIRMED`，以及列表/归档/撤回接口以哪个状态为准。

## 问题 3：AI completion 通知的幂等键口径在通知触发矩阵和子矩阵之间不一致

- 问题描述：AI completion 通知子矩阵明确要求 `MEDICAL_RECORD_DRAFT_COMPLETED`、`IMAGE_ANALYSIS_COMPLETED`、`AI_SCHEDULE_DRAFT_COMPLETED` 的 `dedupeKey` 由 `{sourceService}:{sourceActionId}:{notificationType}` 派生，并禁止使用无法区分 producer 和 notificationType 的旧模板。但通知触发矩阵中“AI 排班草案完成/应用”仍把生成完成幂等键写成 `draftId + finalVersion + target + AI_SCHEDULE_DRAFT_COMPLETED`，与子矩阵规则不一致。实现时如果不同团队分别按两处编码，会造成同一 AI 排班完成通知重复落表或去重失败，也会削弱 `NotificationRequestedEvent` 来源 XOR 和 producer 校验的可测性。
- 所在位置：`WebSocket 通知设计 / 通知触发矩阵` 中“AI 排班草案完成/应用”，以及紧随其后的 `AI completion 通知子矩阵` 与子矩阵后的规则说明。
- 严重程度：中。
- 改进建议：将通知触发矩阵中的 AI 排班生成完成行改为直接引用子矩阵的 `sourceActionId=schedule-draft-final:{draftId}:{finalVersion}` 和 `dedupeKey={sourceService}:{sourceActionId}:{notificationType}`。同时检查同一矩阵内其他显式 `NotificationRequestedEvent` 行，确保不再保留旧式 `{业务对象}:{版本}:{target}` 幂等键模板；若某一行只是摘要，应写明“以 AI completion 子矩阵为准”，不要再给出冲突示例。

## 问题 4：最终完整交付验收矩阵没有覆盖主流程基线，和“完整交付”表述不匹配

- 问题描述：文档说明最终完整交付验收矩阵用于表达需求声明的全部主流程和拓展能力，但该矩阵实际只列出 Prompt/RAG、医技 AI 初步报告、影像 AI、AI 排班、退款、退药、发票日结、病案归档、运维死信、通知等增强或补充能力，没有把 P0 中的患者登录、预问诊分诊、挂号收费候诊、接诊、检查/检验、处置、处方 AI 审核、支付发药、正式病历保存、权限刷新、全服务独立运行等主流程基线纳入最终验收项。虽然 P0 矩阵覆盖了这些内容，但“P0 是阶段能力口径，最终完整交付验收矩阵单独说明全部主流程和拓展能力”的文字会让最终验收范围出现歧义。
- 所在位置：`微服务最小独立部署清单` 后的“验收口径分为 P0 验收矩阵和最终完整交付验收矩阵”说明、`P0 验收矩阵`、`最终完整交付验收矩阵`。
- 严重程度：中。
- 改进建议：将最终完整交付验收矩阵改为完整闭包：要么显式增加“P0 主流程基线全部继承且必须持续通过”的首行，并列出关键断言；要么把 P0 的核心主流程能力复制为最终验收矩阵的基础项，再追加当前增强项。最终矩阵应清楚表达：最终交付不是只验收增强能力，而是在全服务独立运行、主流程闭环持续通过的基础上，再验收拓展能力。
