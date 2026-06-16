# 智慧云脑诊疗平台

当前仓库为智慧云脑诊疗平台教学项目的基础工程骨架，包含 Spring Boot 后端和 Vue 3 前端。真实业务、认证、数据库表和 AI 调用将在后续轮次实现。

## 目录结构

```text
medicalhealth/
├── backend/   Spring Boot 3 + Java 17 + Maven 后端工程
└── frontend/  Vue 3 + TypeScript + Vite 前端工程
```

## 后端启动

```bash
cd backend
mvn spring-boot:run
```

默认端口为 `8080`。`dev` 与 `test` profile 使用 H2 内存数据库，不依赖本地 MySQL。

## 后端构建

```bash
cd backend
mvn test
mvn -q -DskipTests package
```

## 前端启动

```bash
cd frontend
npm install
npm run dev
```

默认端口为 `5173`，开发代理会把 `/api/**` 转发到 `http://localhost:8080`。

## 前端构建

```bash
cd frontend
npm run type-check
npm run build
```

## 配置项

主要后端配置位于 `backend/src/main/resources/application*.yml`：

- MySQL：`CLOUDCLINIC_DATASOURCE_URL`、`CLOUDCLINIC_DATASOURCE_USERNAME`、`CLOUDCLINIC_DATASOURCE_PASSWORD`
- JWT：`cloudclinic.jwt.secret`、`cloudclinic.jwt.issuer`、`cloudclinic.jwt.expire-minutes`
- CORS：`cloudclinic.cors.allowed-origins`
- AI：`cloudclinic.ai.mock-enabled`、`cloudclinic.ai.base-url`、`cloudclinic.ai.api-key`、`cloudclinic.ai.timeout-seconds`

## API 文档

应用启动后可访问：

- Knife4j：`http://localhost:8080/doc.html`
- OpenAPI JSON：`http://localhost:8080/v3/api-docs`

## 当前边界

本轮只实现工程骨架、统一响应、异常处理、跨域、OpenAPI、JWT 配置占位、当前用户上下文占位、前端登录态、路由守卫、请求封装、基础布局和角色工作台占位。不实现门诊业务闭环、真实认证、数据库实体或 AI 业务逻辑。
