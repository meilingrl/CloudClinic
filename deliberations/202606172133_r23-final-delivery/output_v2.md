# R23 最终交付输出 v2

## 完成的最终交付物清单

- 修复 `scripts/p0_acceptance.sh`：mock transcript 补充患者注册；live 模式改为真实调用业务 API、捕获 token/业务 ID、断言 `Result.code=SUCCESS`，并在缺少 seed 绑定、事件消费或下游任务时返回 `LIVE_E2E_ASSERTION_FAIL`。
- 修复 `scripts/full_flow_acceptance.sh`：完整流程以 P0 严格 live 断言为基础；mock 模式只标记 `MOCK_MATERIAL_GENERATED`，不再表达为业务验收通过。
- 更新 `docs/4_deployment.md`、`detail_v23.md`、`code_v23.md`、`test_v23.md`、`verify_v23.md`：明确区分脚本语法通过、mock 材料生成通过、live E2E 业务断言通过三类结果。
- 保留 R23 原交付物：部署编排、数据库设计、API/服务清单、答辩材料、异常场景材料、演示脚本和 R23 过程记录。

## 验证命令与结果

- `bash -n scripts/*.sh`：通过。
- `MODE=mock ./scripts/p0_acceptance.sh`：通过，生成离线 P0 材料；结果仅代表 mock 材料生成成功。
- `MODE=mock ./scripts/full_flow_acceptance.sh`：通过，生成离线完整流程材料；结果仅代表 mock 材料生成成功。
- `docker compose config --quiet`：通过。
- `git diff --check`：通过。

## 提交哈希与推送状态

- 修复提交：`3c2b764 fix: strengthen r23 acceptance scripts`
- 推送状态：已推送到 `origin/202606161523_smart-medical-platform`

## 完整交付判断

项目维持 R23 完整交付状态。v2 已补齐审查指出的验收脚本可信度问题：mock 不再被描述为 live E2E 通过，live 模式不再停留在 `LIVE_STEP_DEFINED`，而是执行真实 API 断言并在前置条件缺失时失败。

## 客观限制与后续操作

- 当前本机未启动 8080/8101-8114 全量服务，未执行 live E2E 成功路径；live 脚本会在部署环境中严格验证并失败暴露缺失前提。
- 现有 demo seed 的患者 BFF 登录可能受患者档案与 auth patientId 绑定一致性影响；live 验收需修正 seed 或通过 `PATIENT_PHONE/PATIENT_PASSWORD` 指向已绑定患者。
- 医技、处置、药房等下游任务依赖支付事件/outbox 消费；若部署环境未启动事件消费链路，live 脚本会明确失败并指向缺失前提。

## 修订说明（v2）

| 审查意见 | 处理方式 |
|---------|---------|
| P0 与完整流程验收脚本没有真实执行最短闭环 E2E，仅生成 transcript 或记录 `LIVE_STEP_DEFINED`。 | 已修改。P0 live 模式现在执行注册、登录、预问诊、分诊、挂号、缴费、候诊、医生接诊、诊断、医嘱、处方、药房、病历归档、通知补拉和 AI SSE 边界，并捕获关键 ID；完整流程脚本调用 P0 严格 live 断言。 |
| 产出摘要把 mock transcript 生成描述为验收脚本“通过”，容易误判为业务闭环自动化通过。 | 已修改。脚本、部署文档与 `verify_v23.md` 均明确 mock 仅为 `MOCK_MATERIAL_GENERATED`，只有 `LIVE_E2E_ASSERTION_PASS` 才代表业务自动化验收通过。 |
| P0 mock transcript 未覆盖患者注册。 | 已修改。P0 mock transcript 增加 `patient registration` 步骤，并说明注册档案与登录账号绑定边界。 |
