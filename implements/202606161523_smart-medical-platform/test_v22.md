# R22 测试计划

## 自动化验证

1. 在 `frontend/` 执行 `npm install`，生成锁文件并安装依赖。
2. 执行 `npm run build`，覆盖 TypeScript 类型检查和 Vite 生产构建。

## 人工检查点

- 登录页是业务入口而非 landing page。
- 角色切换覆盖患者、医生、医技、处置、药房、收费员、管理端。
- 工作台具备表格、状态标签、操作按钮、详情抽屉、通知中心和 AI 流式面板。
- API client 路径对应 R8-R21 已完成后端边界。
- 构建产物 `frontend/dist/` 不提交。
