请使用 cangjie-deliberative-execution-harness，而不是 cangjie-deliberative-implementation-harness，继续完成项目修复。

项目根目录：/root/work

后端目录：/root/work/backend-services

前端目录：/root/work/frontend

需求文件：/root/work/requirements/202606180127_review-based-requirement-design/req_v2.md

上一流程工作目录：/root/work/implements/202606180145_req-v2-fixes

当前分支应为：202606180145_req-v2-fixes

背景：

之前使用 cangjie-deliberative-implementation-harness 已经推进到 v7：

- v1 Runner FAILED
- v2 Runner PASSED
- v3 Runner FAILED
- v4 Runner PASSED
- v5 Runner PASSED
- v6 Runner PASSED
- v7 Runner PASSED
- v8 Planner 已启动过，但会话中断，不能假设 v8 已完成

本次不要继续使用旧的多阶段 implementation harness。请用通用「执行-审查」流程更直接地完成剩余修复。

任务目标：

1. 检查 /root/work 当前仓库状态、当前分支、现有未提交/已提交改动。
2. 阅读需求文件 req_v2.md。
3. 阅读上一流程的计划和验证线索，尤其是：
   - /root/work/implements/202606180145_req-v2-fixes/plan.md
   - /root/work/implements/202606180145_req-v2-fixes/verify_v7.md
   - 如果存在 /root/work/implements/202606180145_req-v2-fixes/task_v8.md 或后续文件，也可以阅读用于判断剩余工作。
4. 基于当前代码实际状态判断 req_v2.md 是否仍有未完成项、测试失败项、实现偏差或前后端不一致。
5. 直接修复剩余问题，范围包括 backend-services 和 frontend。
6. 添加或修正必要测试。
7. 运行必要验证命令，优先覆盖被修改模块；对所设计部分进行全量测试。
8. 不要回滚用户或前序流程已有改动；只做完成需求所需的最小修复。
9. 完成后给出最终产出文件路径，不要在对话里展开长篇实现内容。
