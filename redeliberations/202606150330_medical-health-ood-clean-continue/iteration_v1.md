# 再审议判定报告（v1）

## 判定结果

RETRY

## 判定理由

组件B诊断报告的总体判断认为待审查 OOD 设计主流程和关键对象具备较强落地指导性，未发现会整体推翻方案的严重事实错误或主流程缺失；但报告明确列出 3 个严重程度为“一般”的问题，分别涉及处方确认后的状态口径、过号后的候诊票与挂号状态同步规则、退款最终失败且人工关闭的字段或状态承载方式。这些问题均会影响前后端 DTO、JPA 实体、流程状态判断或病案归档校验的唯一实现口径。

组件B质询报告结论为 LOCATED，认为上述一般问题在待审 OOD 的状态机、接口契约和字段表之间有直接依据，属于跨章节口径未唯一闭合的问题；同时确认严重程度划分自洽，现有结论足以指导产出作者进行下一轮最小闭环修复。

根据判定标准，审查报告包含“一般”等级问题时应重新运行组件A，因此本轮判定为 RETRY。

## 需要解决的问题（仅 RETRY 时存在）

- **问题描述**：处方状态机与处方确认接口返回状态存在口径不一致。文档定义了 `DOCTOR_CONFIRMED`、`PAYMENT_PENDING`、`PAID` 等状态，并强调禁止未确认处方支付；但 `POST /api/prescription/confirm` 同时返回处方状态和支付记录，未明确医生确认后处方最终停在 `DOCTOR_CONFIRMED`，还是同事务创建费用并进入 `PAYMENT_PENDING`。`prescriptions.paymentRecordId` 又暗示确认处方会生成费用记录，导致状态同步口径不闭合。
- **所在位置**：`处方、支付、发药和发票状态`、`处方接口` 中 `POST /api/prescription/confirm`、`核心表字段与关系设计` 中 `prescriptions` 表。
- **严重程度**：一般
- **改进建议**：明确处方确认后的最小状态口径。建议医生确认成功后在同一事务内创建 `PaymentRecord(PRESCRIPTION, prescriptionId)`，处方持久状态进入 `PAYMENT_PENDING`；若保留 `DOCTOR_CONFIRMED`，应说明其是领域事件、审计时间点、确认字段或短暂内部状态，并同步更新处方列表、详情、药房待发药和字段表说明。

- **问题描述**：挂号过号后的候诊票状态与挂号状态同步规则不够可实现。文档定义 `QueueTicketStatus=PASSED`，过号接口要求仅 `CALLED` 状态可过号并释放当前叫号占用；但同步规则又说挂号状态回到可重叫的等待语义，而 `RegistrationStatus` 没有 `PASSED` 或“等待重叫”状态，也未明确过号后应保持 `CALLED`、回到 `WAITING`，还是新增状态承载该语义。
- **所在位置**：`主流程与子流程状态机` 中医生队列状态同步规则、`医生端与就诊概览接口` 中叫号/过号/重叫接口、`核心表字段与关系设计` 中 `registrations` 和 `queue_tickets`。
- **严重程度**：一般
- **改进建议**：统一过号后的状态规则。可明确过号后 `QueueTicketStatus=PASSED`，`RegistrationStatus` 固定回到 `WAITING` 或新增 `PASSED`，二选一并全文统一。若保持现有枚举，应说明 `RegistrationStatus=WAITING` 仅表示仍在候诊池，重叫优先级、过号次数和展示标签以 `QueueTicketStatus=PASSED` 与 `passedCount` 为准，并明确医生队列排序及普通叫号是否跳过或包含过号票。

- **问题描述**：退款终态“FAILED_FINAL 且已人工关闭”缺少字段或状态承载。文档说明病案归档允许退款处于最终失败且已人工关闭的终态，且退款失败后收费员或管理员可选择关闭、重新申请或转线下处理；但 `RefundStatus` 只包含 `FAILED_FINAL`，字段表也没有关闭标记、关闭时间、关闭原因、关闭人、线下处理标记或单独 `CLOSED` 状态。
- **所在位置**：`退款 / 退费` 状态说明、`边界与异常流程矩阵` 中退款失败和病案归档规则、`核心表字段与关系设计` 中 `refund_records` 表。
- **严重程度**：一般
- **改进建议**：补充最小闭环承载方式。可在 `RefundStatus` 增加 `CLOSED`，表示最终失败后已人工关闭；或在 `refund_records` 增加 `closedFlag`、`closedAt`、`closeReason`、`closedBy`，并规定病案归档只接受 `FAILED_FINAL && closedFlag=true`。同时同步退款处理接口或补充关闭动作，说明由收费员或管理员执行。
