请使用 cangjie-deliberative-execution-harness，继续工作，直到把 `/root/work/requirements/202606180127_review-based-requirement-design/req_v2.md` 全部修复并测试成功。

项目根目录：`/root/work`
后端目录：`/root/work/backend-services`
前端目录：`/root/work/frontend`
需求文件：`/root/work/requirements/202606180127_review-based-requirement-design/req_v2.md`
上一流程工作目录：`/root/work/implements/202606180145_req-v2-fixes`
当前分支应为：`202606180145_req-v2-fixes`

硬性要求：

1. 继续核查并修复 `req_v2.md` 仍未满足的后端、前端、测试、验收、部署或仓库治理问题。
2. 每个执行轮次完成时必须提交并推送本轮改动。
3. 如果测试不通过，必须继续修改实现或测试，直到相关验证通过。
4. 不要回滚用户或前序流程已有改动，只做完成需求所需的最小修复。
5. 若发现某些 `req_v2.md` 条目无法在当前代码范围内一次性完整产品化，应在进度文件中明确记录已完成、降级实现、未完成和验证证据，避免被误判为已完成。
6. 对之前修改的进度文件已先补充为：`/root/work/implements/202606180145_req-v2-fixes/progress.md`。后续每轮也应更新该文件。

当前已知状态：

- 分支：`202606180145_req-v2-fixes`
- v1-v8 已完成 billing-service 资金相关核心外部入口的认证、本人/角色边界、发票和日结入口授权修复。
- 最新本地验证：`cd /root/work/backend-services && mvn -pl billing-service test` 通过，`108` 个测试全部成功。
- 当前需要继续做全项目差距核查，并基于代码实际状态选择下一批最小修复。

建议起步动作：

1. 检查仓库状态、分支、远端状态和最近提交。
2. 阅读需求文件、上一流程计划、进度文件和最新验证线索。
3. 运行或选择性运行能暴露剩余问题的后端/前端测试。
4. 基于实际失败或明确未满足项修复。
5. 更新 `/root/work/implements/202606180145_req-v2-fixes/progress.md`。
6. 运行必要验证。
7. 提交并推送。
8. 写入本轮输出文件，简要记录修改文件、测试命令、提交哈希和仍需后续处理的事项。
