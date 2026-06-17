# R23 测试计划

## 自动化检查

1. `bash -n scripts/*.sh`：检查新增 shell 脚本语法。
2. `chmod +x scripts/*.sh`：确保验收脚本可执行。
3. `MODE=mock ./scripts/p0_acceptance.sh`：生成 P0 验收 transcript。
4. `MODE=mock ./scripts/full_flow_acceptance.sh`：生成完整流程验收 transcript。
5. `./scripts/demo_story.sh`：生成演示脚本材料。
6. `./scripts/exception_scenarios.sh`：生成异常场景材料。
7. `docker compose config`：检查部署编排语法。
8. `cd backend-services && mvn -q -pl auth-service,api-gateway,ai-service -am test -DskipITs`：抽查认证、网关、AI 与公共依赖。
9. `cd frontend && npm run build`：复验前端类型检查和生产构建。

## 人工检查点

- 文档是否覆盖部署、数据库、API、答辩、异常场景。
- 验收脚本是否覆盖 P0 最短闭环和完整流程。
- `plan.md` 是否标记 R23 PASSED 和项目完整交付。
- 构建产物目录未进入提交。
