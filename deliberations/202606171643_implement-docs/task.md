# 审议式实现任务

## 用户原始目标

启动审议式实现流程，把以下文档的内容全部实现：

- `docs/1_requirements.md`
- `docs/2_design.md`
- `docs/3_technical_design.md`

每完成一个实现轮次都必须提交并推送，提交信息符合提交规范。最终交付完整项目。

## 当前状态校正

此前已经完成到计划第 7 轮。上一轮对 v7 的测试修复额外占用过 `v8` 编号，但这不是计划中的 R8。为避免误解，相关记录已经改名并修正为 `v7_fix`：

- `task_v7_fix.md`
- `detail_v7_fix.md`
- `code_v7_fix.md`
- `test_v7_fix.md`
- `verify_v7_fix.md`
- 对应 `*_review_v7_fix_*`

因此，真正的下一轮必须从 `implements/202606161523_smart-medical-platform/plan.md` 中的 `R8 NEW registration-service 骨架 + 挂号 + 候诊` 开始。不要把 `v7_fix` 当成 R8 已完成。

## 执行要求

1. 先读取并理解：
   - `docs/1_requirements.md`
   - `docs/2_design.md`
   - `docs/3_technical_design.md`
   - `implements/202606161523_smart-medical-platform/plan.md`
   - 已有 `implements/202606161523_smart-medical-platform/task_v*.md/detail_v*.md/code_v*.md/test_v*.md/verify_v*.md`，尤其注意 `v7_fix` 是 R7 修复轮。
2. 从计划 R8 开始继续实现，按现有项目模式推进。
3. 每完成一个实现轮次：
   - 更新 `implements/202606161523_smart-medical-platform/` 下对应任务、详细设计、实现、测试、验证记录，编号不得误用；
   - 运行该轮必要测试或验证；
   - 使用符合提交规范的提交信息提交；
   - 推送到当前分支远端。
4. 不得回退用户或其他 agent 已有改动。
5. 若单次执行无法完成全部剩余计划，至少完成当前轮次的完整实现、验证、提交、推送，并在产出文件中准确说明后续未完成轮次。

## 本轮输出

按执行 agent 指令，将执行结果摘要写入指定 `output_vN.md`。摘要应包含已完成的实现轮次、提交哈希、推送状态、验证命令与结果、下一轮状态。
