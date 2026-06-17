# 审议式实现任务：R22 完整前端页面

## 用户目标

继续使用审议式通用流程 skills，把项目推进到交付完整项目。每完成一个轮次都必须提交并推送。子 agent 只能调用 `gpt-5.5`。

## 当前状态

- R8-R21 已完成并推送，最近一轮 R21 提交：`b161f4e feat: complete ai knowledge rag`
- R21 审查记录已推送：`51b153c docs: record r21 knowledge rag approval`

## 本轮入口

从 `implements/202606161523_smart-medical-platform/plan.md` 的 `R22 NEW 完整前端页面` 开始。

R22 计划摘要：

- 完成 Vue 3 前端全部角色工作台页面：
  - 患者端
  - 医生端
  - 医技端
  - 处置端
  - 药房端
  - 收费员端
  - 管理端
- Pinia stores、路由、API client、SSE 重连、WebSocket 补拉、AI 流式展示
- 预期路径：`frontend/`

## 必读资料

- `docs/1_requirements.md`
- `docs/2_design.md`
- `docs/3_technical_design.md`
- `implements/202606161523_smart-medical-platform/plan.md`
- 已完成后端 R8-R21 的 `task_v*.md` / `code_v*.md` / `verify_v*.md`，按需读取相关 API 边界
- 现有 `frontend/` 工程结构和依赖（若存在）

## 执行要求

1. 新增 `implements/202606161523_smart-medical-platform/task_v22.md`、`detail_v22.md`、`code_v22.md`、`test_v22.md`、`verify_v22.md`。
2. 完成真正可操作的前端工作台，不要做营销落地页或纯展示页。
3. 如果 `frontend/` 已存在，沿用既有 Vue 3/Vite/Pinia/路由/组件风格；如不存在，创建完整可运行前端工程。
4. 必须覆盖以下模块：
   - 登录/角色切换基础界面
   - 患者端：注册/登录、资料、预问诊、分诊、挂号、缴费、通知
   - 医生端：候诊/接诊、VisitCase、初诊、诊断、医嘱、处方、病历
   - 医技端：检查/检验任务、AI 初步报告、最终结果
   - 处置端：处置任务、执行记录、闭合
   - 药房端：待发药、配药、发药、退药
   - 收费员端：收费单、支付、退款、发票、日结
   - 管理端：基础资料、排班、AI 排班、知识库、运维事件聚合
   - 通知中心：WebSocket `/ws/notifications`、游标补拉、已读
   - AI 流式展示：基础流式会话/最终写回展示
5. 前端设计要求：
   - 首屏就是工作台/业务操作界面，不要 landing page。
   - SaaS/医疗运营工具风格：信息密度合理、安静、可扫描、控件完整。
   - 使用图标按钮、表格/列表/详情抽屉/表单/标签/状态徽标等合适控件。
   - 文本不要溢出或重叠，移动端和桌面端都要可用。
6. API client 要按已完成后端路径组织，允许 mock fallback，但必须保留真实 API 调用边界。
7. 至少运行前端构建/类型检查/测试中可用的验证命令；若无测试，至少运行 `npm install`/`npm run build` 或仓库等价命令。
8. 如启动 dev server 才能验证页面，请启动并在输出中记录本地 URL；最终不要提交构建产物。
9. 更新 `plan.md`，追加或修正 `R22 PASSED` 状态摘要，确保后续 agent 能从 R23 继续。
10. 提交并推送，提交信息符合规范。
11. 不提交 `node_modules`、`dist`、`target/` 等构建产物，不回退其他已有改动。

## 输出要求

将执行结果摘要写入指定 `output_vN.md`，包含完成轮次、关键变更、验证结果、提交哈希与推送状态、下一轮入口。如启动了前端 dev server，包含可访问 URL。
