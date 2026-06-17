# 审议式继续交付任务

## 用户目标

继续使用审议式通用流程 skills，把项目推进到交付完整项目。接着之前的第 8 轮之后实现。每完成一个轮次都必须提交并推送。子 agent 只能调用 `gpt-5.5`。

## 当前仓库状态

- 当前分支：`202606161523_smart-medical-platform`
- R8 `registration-service` 已完成并推送：
  - 提交：`12326eb feat: add registration service`
  - 记录：`implements/202606161523_smart-medical-platform/task_v8.md`、`detail_v8.md`、`code_v8.md`、`test_v8.md`、`verify_v8.md`
  - 验证：`verify_v8.md` 记录 `mvn -pl registration-service -am test -DskipITs` 与后端 `mvn test -DskipITs` 均通过
- 本次启动前的未暂存文件已处理并推送：
  - 提交：`3a2a2da docs: archive deliberative execution records`
- 注意：历史上的 `v7_fix` 只是 R7 测试修复轮，不是计划 R8。

## 必读资料

先读取并理解：

- `docs/1_requirements.md`
- `docs/2_design.md`
- `docs/3_technical_design.md`
- `implements/202606161523_smart-medical-platform/plan.md`
- `implements/202606161523_smart-medical-platform/task_v8.md`
- `implements/202606161523_smart-medical-platform/detail_v8.md`
- `implements/202606161523_smart-medical-platform/code_v8.md`
- `implements/202606161523_smart-medical-platform/test_v8.md`
- `implements/202606161523_smart-medical-platform/verify_v8.md`

## 执行范围

从 `plan.md` 中 R8 之后继续，即从 `R9 NEW billing-service 骨架 + 收费支付` 开始，持续推进到完整项目交付。

本次执行至少完成下一个计划轮次 R9；如果时间和风险允许，可以继续推进 R10、R11 等后续轮次，但必须逐个轮次完成，不能把多个计划轮次混成一个不可审查的大提交。

每完成一个计划轮次，必须：

1. 新增或更新 `implements/202606161523_smart-medical-platform/` 中对应编号的任务、详细设计、实现、测试、验证记录。
2. 若 `plan.md` 尚未同步该轮状态，应追加或更新该轮 `PASSED` 摘要，保持后续 agent 能判断下一轮入口。
3. 运行该轮必要验证。后端服务轮次通常至少运行 `mvn -pl <service> -am test -DskipITs`；必要时运行更大范围回归。
4. 使用符合提交规范的提交信息提交。
5. 推送到当前分支远端。

## 工程约束

- 不得回退用户或其他 agent 已有改动。
- 业务服务沿用既有 Spring MVC + JPA + Flyway + Knife4j + common-lib 模式；网关仍是唯一 WebFlux 服务。
- 新服务必须接入父 Maven、独立 schema、health、Knife4j、service token、Outbox/Inbox 基础表，并补齐聚焦测试。
- 处理构建产物时不要提交 `target/` 等生成文件。
- 如果遇到无法完成全部剩余计划的现实限制，仍要确保已经完成的每个轮次可编译、可测试、已提交、已推送，并在输出中准确写明下一轮入口。

## 输出要求

将执行结果摘要写入指定 `output_vN.md`，至少包含：

- 已完成的计划轮次
- 关键变更范围
- 验证命令与结果
- 提交哈希与推送状态
- 下一步应从哪个计划轮次继续
