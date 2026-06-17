# R23 测试计划

## 自动化检查

1. `bash -n scripts/*.sh`：检查新增 shell 脚本语法。
2. `chmod +x scripts/*.sh`：确保验收脚本可执行。
3. `MODE=mock ./scripts/p0_acceptance.sh`：生成 P0 离线演示 transcript，结果只表示 mock 材料生成。
4. `MODE=mock ./scripts/full_flow_acceptance.sh`：生成完整流程离线演示 transcript，结果只表示 mock 材料生成。
5. `MODE=live ./scripts/p0_acceptance.sh`：在服务完整启动且 seed/事件消费满足前提时执行 P0 业务断言；失败时输出 `LIVE_E2E_ASSERTION_FAIL` 并退出非零。
6. `MODE=live ./scripts/full_flow_acceptance.sh`：在 P0 live 断言基础上执行完整流程验收；不将 live 失败降级为通过。
7. `./scripts/demo_story.sh`：生成演示脚本材料。
8. `./scripts/exception_scenarios.sh`：生成异常场景材料。
9. `docker compose config`：检查部署编排语法。
10. `cd backend-services && mvn -q -pl auth-service,api-gateway,ai-service -am test -DskipITs`：抽查认证、网关、AI 与公共依赖。
11. `cd frontend && npm run build`：复验前端类型检查和生产构建。

## 人工检查点

- 文档是否覆盖部署、数据库、API、答辩、异常场景。
- 验收脚本是否覆盖 P0 最短闭环和完整流程。
- `plan.md` 是否标记 R23 PASSED 和项目完整交付。
- 构建产物目录未进入提交。
