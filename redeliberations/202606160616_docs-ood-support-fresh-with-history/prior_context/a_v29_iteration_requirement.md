根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

1. P0 最小验收脚本仍保留旧的处方主链路，未强制处方 AI 审核前置。
   - 严重程度：高
   - 可信度：上一轮质询报告判定为 LOCATED。
   - 需要修改的位置：微服务最小独立部署清单中的 P0 最短端到端演示、P0 验收矩阵的“处方与药房发药”、最小验收脚本段落，以及修订说明中对应条目。
   - 改进要求：将 P0 处方链路固定为创建处方草稿、调用 `POST /api/prescriptions/{id}/ai-review`、获得当前处方版本匹配且 `reviewStatus=READY_FOR_CONFIRM` 的 `PrescriptionAiReviewRecord`、确认处方时传入 `aiReviewRecordId`、支付、发药。验收脚本必须断言审核记录版本匹配、确认后审核记录进入绑定或等价状态、未传或传入无效审核记录时确认接口返回 `AI_REVIEW_REQUIRED` 或等价业务错误。

2. `Prescription.status=AI_REVIEWED` 与独立 `PrescriptionAiReviewRecord` 状态模型存在双口径。
   - 严重程度：高
   - 可信度：上一轮质询报告判定为 LOCATED。
   - 需要修改的位置：核心状态机、唯一状态枚举表、跨服务事实源状态表、处方 AI 审核与确认 API、病案归档边界状态映射、处方撤回前置和前端列表/按钮口径。
   - 改进要求：收敛为单一事实源。推荐移除 `Prescription.status=AI_REVIEWED`，处方主状态保持 `DRAFT` 直到确认，AI 审核完成度仅由 `PrescriptionAiReviewRecord.reviewStatus` 与处方详情中的当前审核记录表达；同步改写撤回前置、归档判断、列表筛选、按钮可用状态和确认接口前置。若决定保留 `AI_REVIEWED`，必须完整补齐写入接口、版本变更回退、旧审核 `SUPERSEDED`、确认转移和各读取方优先级，不允许继续保留模糊双口径。

3. AI completion 通知幂等键口径在通知触发矩阵和 AI completion 子矩阵之间不一致。
   - 严重程度：中
   - 可信度：上一轮质询报告判定为 LOCATED。
   - 需要修改的位置：WebSocket 通知设计中的通知触发矩阵“AI 排班草案完成/应用”行、AI completion 通知子矩阵、`NotificationRequestedEvent` payload 示例和 producer 校验规则。
   - 改进要求：将 AI 排班生成完成通知统一为子矩阵口径：`sourceActionId=schedule-draft-final:{draftId}:{finalVersion}`，`dedupeKey={sourceService}:{sourceActionId}:{notificationType}`。清理矩阵中的旧式 `{业务对象}:{版本}:{target}` 模板；若矩阵行只是摘要，明确写“以 AI completion 通知子矩阵为准”，避免给出冲突示例。

4. 最终完整交付验收矩阵没有覆盖主流程基线，和“完整交付”表述不匹配。
   - 严重程度：中
   - 可信度：上一轮质询报告判定为 LOCATED。
   - 需要修改的位置：验收口径说明、P0 验收矩阵、最终完整交付验收矩阵。
   - 改进要求：将最终完整交付验收矩阵改成完整闭包。至少增加首行或基础分组，明确“P0 主流程基线全部继承且必须持续通过”，并列出关键断言：全服务独立运行、患者登录与预问诊分诊、挂号收费候诊、叫号接诊、检查/检验/处置、处方 AI 审核前置与确认、支付发药、正式病历保存、权限刷新、通知与归档基础闭环。然后再追加 Prompt/RAG、影像 AI、AI 排班、退款、退药、发票日结、运维死信等增强能力。

## 历史迭代回顾

- 已解决的问题：
  - 早期关于 Spring AI 替换旧 HTTP Client、AI 流式响应基础契约、WebSocket 通知基础模型、AI 排班、影像 AI、Prompt/RAG、微服务拆分、收费/发票/日结、病案归档资料来源、服务间鉴权、网关与联调工程约束等大范围缺口，当前反馈未再作为主要问题出现。
  - 第 27 轮提出的 `PrescriptionAiReviewRecord` 独立状态枚举与确认前置缺口已部分补入，但仍需在本轮解决与 `Prescription.status=AI_REVIEWED` 的双口径，以及 P0 脚本未同步的问题。
  - 第 24 轮指出的 AI 排班 completion `sourceActionId` 内部不一致已被推进到子矩阵层面，但通知触发矩阵仍残留旧模板，本轮需完成全局清理。

- 持续存在的问题：
  - P0、阶段里程碑和最终完整交付验收口径多轮反复出现。第 23 至第 25 轮已多次要求 P0 数据条件、P0 验收矩阵和最终验收矩阵闭合；第 28 轮仍指出最终完整交付矩阵未继承主流程基线。本轮必须将验收层级写成无歧义闭包。
  - 通知体系的幂等键、来源字段、producer 校验和触发矩阵闭合问题从第 20 轮后持续出现。第 23、24、26、28 轮均有相关反馈。本轮必须确保 `NotificationRequestedEvent`、AI completion 子矩阵、通知触发矩阵和示例使用同一套 `sourceService/sourceActionId/notificationType/dedupeKey` 口径。
  - 处方链路在第 26、27、28 轮连续出现 AI 审核、审核记录、P0 主链路和确认前置不一致问题。本轮必须同时修改 API、状态、验收矩阵和脚本，避免只改局部章节。

- 新发现的问题：
  - `Prescription.status=AI_REVIEWED` 与 `PrescriptionAiReviewRecord.reviewStatus` 的双事实源风险在第 28 轮被明确提出，需要本轮重点收敛。
  - 最小验收脚本仍保留旧处方主链路，是第 28 轮在 P0 脚本文字层面新定位的残留问题，必须直接改写脚本步骤和断言。
  - 最终完整交付验收矩阵与“完整交付”表述不匹配，是第 28 轮对最终验收范围歧义的明确定位，需要通过矩阵结构修复，而不是只在说明中补一句。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v28_copy_from_v27.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md
