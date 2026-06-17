# R22 验证记录

## 命令

```bash
cd /root/work/frontend
npm install
npm run build
```

结果：

- `npm install` 完成，新增 101 个包，`found 0 vulnerabilities`。
- `npm run build` 通过，包含 `vue-tsc --noEmit` 类型检查和 `vite build` 生产构建。
- Vite 输出 chunk size warning，原因是 Element Plus 等依赖进入单入口包；不影响构建成功。

## Dev Server

已启动 detached Vite dev server：

- URL：`http://localhost:5174/`
- 验证：`curl -I http://127.0.0.1:5174/` 返回 `HTTP/1.1 200 OK`。

## 构建产物处理

- 已删除 `frontend/dist/`。
- `frontend/.gitignore` 已忽略 `node_modules/`、`dist/`、日志和本地环境文件。
