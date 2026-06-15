# 质量审查报告（第 3 轮）

## 历史反馈闭合确认

本轮优先核对了历史迭代反馈文件中第 2 轮的 4 个持续问题。产出已分别在接口契约、状态规则、字段表和异常矩阵中补充：

- AI 医嘱建议“撤销拒绝并重新采纳”已补充 `POST /api/orders/suggestion-confirmations/{confirmationId}/void` 及状态、权限、幂等、冲突规则。
- 退款最终失败人工关闭的角色口径已统一为收费员或管理员，并同步到 `RefundStatus`、退款处理接口和异常矩阵。
- AI 处方审核降级或跳过确认的 `aiBypassReason`、`degradedAiRecordId`、`riskHandlingResult` 必填口径已同步到状态规则、接口、字段表和异常矩阵。
- 管理端 DTO 附录已补充 `DepartmentCreateRequest` 与 `DepartmentUpdateRequest`。

上述历史问题本轮视为已闭合，未重新打开。

## 发现的问题

### 1. `activeFlag` 组合唯一索引会误约束历史无效记录，影响 AI 建议撤销/更正和多次取消落库

- 问题描述：文档推荐用 `activeFlag` 实现“当前有效唯一”，并在多个表中给出类似 `uk_ai_order_confirm_active(sourceAiRecordId,suggestionItemId,orderType,activeFlag)`、`uk_payment_business_active(businessType,businessId,activeFlag)`、`uk_dispense_prescription_active(prescriptionId,activeFlag)`、`uk_return_prescription_active(prescriptionId,activeFlag)` 的唯一约束。但在 MySQL 中，组合唯一索引会同时约束 `activeFlag=0` 的历史记录。以 AI 医嘱建议为例，同一 `sourceAiRecordId + suggestionItemId + orderType` 如果发生一次拒绝后撤销，会留下一条 `activeFlag=0` 记录；后续再次采纳、取消或再次拒绝撤销时，第二条历史无效记录也需要写成 `activeFlag=0`，会被同一组合唯一约束拦截。这会破坏文档已经设计的“撤销拒绝后重新采纳”“取消由该确认生成的订单时释放唯一性”“业务表原则上不物理删除，取消/撤回/更正以状态或版本记录表达”等规则。支付、发药、退药等表也存在同类风险：同一业务对象只要历史上出现多次无效/取消记录，`activeFlag=0` 唯一键就无法保留多条历史。
- 所在位置：`核心表字段与关系设计` 中 `ai_order_suggestion_confirmations`、`payment_records`、`dispense_records`、`pharmacy_return_records` 等字段表；`MySQL 条件唯一约束统一采用可落库的 activeFlag 或生成列方案` 段落；`边界与异常流程矩阵` 中“AI 医嘱建议确认冲突”。
- 严重程度：一般
- 改进建议：不要直接使用 `(businessKey..., activeFlag)` 的唯一索引表达当前有效唯一。建议二选一明确为可直接落库的方案：
  1. 使用 MySQL 生成列，例如 `active_unique_key = CASE WHEN activeFlag = 1 THEN businessKey ELSE NULL END`，再对业务键和生成列建唯一索引，利用 MySQL 唯一索引允许多个 `NULL` 的特性保留多条历史无效记录。
  2. 保留 `activeFlag` 字段，但额外引入 `activeUniqueKey` 或 `currentKey`，有效记录写业务键，无效记录置 `NULL` 或写唯一历史编号，并在唯一索引中使用该字段。
  
  同步修正字段表中的索引示例和释放唯一约束时机，尤其是 AI 建议撤销、订单取消、费用取消、退药取消等会产生多条历史记录的场景。
