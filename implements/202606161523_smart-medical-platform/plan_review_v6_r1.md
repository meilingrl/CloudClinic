# 计划审查报告（v6 r1）

## 审查结果
REJECTED

## 发现

- **[一般]** `plan.md` 的轮次状态记录不一致：上一轮产出是 `detail_v5/code_v5/test_v5/verify_v5`，内容为 `api-gateway` 已完成，但计划中仍保留早期 `R5 NEW api-gateway`，同时又写成 `R6 PASSED api-gateway`，并再次写 `R6 NEW catalog-service`。这会让后续生产者和审查者无法可靠判断 v5/v6 各自对应的任务边界，也可能导致重复实现或错误引用上一轮交付。
- **[一般]** 第一阶段里程碑声明包含 `VisitCase`，且完整需求的实施里程碑也要求第一阶段完成 `VisitCase` 基础；但当前计划把 `VisitCase` 创建放在 `R11 outpatient-service`，而阶段映射又把第一阶段限定为 `R1-R10`。因此按当前计划执行到第一阶段结束时无法满足自身里程碑和需求里程碑，对后续挂号支付后创建就诊主索引的联调目标有明确偏离。

## 修改要求

- 修正 `plan.md` 的任务编号和状态：将上一轮 `api-gateway` 记录归属到正确轮次，移除或改写仍显示 `NEW` 的重复旧任务，确保当前 `task_v6.md` 与计划中唯一的 v6 任务一致。
- 调整第一阶段任务边界或任务顺序，确保第一阶段实际包含 `VisitCase` 基础能力；如果确需推迟到 `outpatient-service`，则需要明确修改阶段验收口径并说明与完整需求里程碑的偏差和补偿安排。
