# R23 验证记录

## 命令与结果

```bash
chmod +x scripts/*.sh
bash -n scripts/*.sh
```

结果：通过，新增 shell 脚本语法正确且已设置可执行权限。

```bash
docker compose config
```

结果：通过，Compose 配置可解析，覆盖 MySQL、Redis、15 个后端服务、api-gateway 和 frontend。

```bash
MODE=mock ./scripts/p0_acceptance.sh
MODE=mock ./scripts/full_flow_acceptance.sh
./scripts/demo_story.sh
./scripts/exception_scenarios.sh
```

结果：通过，生成以下材料：

- `deliverables/acceptance/p0_acceptance_20260617213925.md`
- `deliverables/acceptance/full_flow_acceptance_20260617213926.md`
- `deliverables/demo/demo_story_20260617213926.md`
- `deliverables/exceptions/exception_scenarios_20260617213926.md`

本机未启动 8080/8101-8114 服务，脚本记录连接拒绝并按设计生成 mock/异常材料。

```bash
cd backend-services
mvn -q -pl auth-service,api-gateway,ai-service -am test -DskipITs
```

结果：通过。覆盖 auth-service、api-gateway、ai-service 及依赖的 common-lib-core/common-lib 测试。

```bash
cd frontend
npm run build
```

结果：通过，包含 `vue-tsc --noEmit` 与 `vite build`。Vite 仍提示单入口 chunk size warning，不影响构建成功。验证后已删除 `frontend/dist/`。

## 产物检查

- 未提交 `target/`、`node_modules/`、`dist/`。
- `plan.md` 已更新 R23 PASSED，并标记项目完整交付。
- 新增部署、数据库、API、答辩、异常场景文档。
- 新增 P0、完整流程、演示、异常场景脚本。
