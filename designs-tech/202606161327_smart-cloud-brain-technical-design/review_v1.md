# 技术方案审查报告（v1）

## 审查结果

REJECTED

## 逐维度审查

### 1. 技术准确性

**[通过]** AI 集成边界明确为 `ai-service` 内部使用 Spring AI，业务服务只通过场景 API/Feign 调用，覆盖了需求中“业务层不得裸 HTTP 调用模型”的约束。

**[通过]** `ChatClient`、Structured Output、`EmbeddingModel`、`VectorStore`、ETL pipeline、Outbox/Inbox、OpenFeign、RabbitMQ、Flyway、JPA 乐观锁、JWT/service token 等技术路径与本项目场景匹配。

**[严重]** 网关技术选型与实时通道要求不自洽。方案将 `api-gateway` 固定为 Spring Cloud Gateway Server Web MVC，同时要求它透传 `/ws/notifications`、`/ws/session-control` 和 AI SSE，并在部署中让 Nginx 统一代理 `/ws` 到该网关。但方案没有说明 Spring Cloud Gateway Server Web MVC 如何可靠支持 WebSocket 反向代理、升级请求、长连接生命周期、认证上下文转发和断线恢复。当前官方 Gateway Server Web MVC 文档未给出 WebSocket 路由能力，方案却把 WebSocket 透传作为 P0 与最终交付能力，导致实现者无法确认应采用 Gateway Server Web MVC、WebFlux Gateway、Nginx 直连 WebSocket、Spring MVC `ProxyExchange` 自定义代理，还是把 WebSocket handler 放在网关本地。

**[一般]** Spring Boot 3.5.x、Spring AI 1.1.x、Spring Cloud Gateway Server Web MVC、OpenFeign 与 Java 17 的版本组合只给出“大版本族”，没有明确 Spring Cloud Release Train/BOM 和兼容矩阵。对一个多模块微服务父工程来说，这会影响依赖收敛和启动可行性。该问题可在修订时与网关选型一并明确。

### 2. 完备性

**[通过]** 方案结合 `/root/work/docs/1_requirements.md` 和 `/root/work/docs/2_design.md` 覆盖了门诊主流程、坐诊管理、处方模板、处置管理、检查检验、支付收费、发票日结、药房、病历病案、WebSocket、AI 流式响应、Prompt/RAG/向量检索、影像 AI、AI 排班、前后端部署和实际微服务落地。

**[通过]** 微服务职责、数据所有权、关键事件、单源事实路径、P0 验收事件、病案 blocking/warning、通知来源 XOR、权限变化控制通道等 OOD 约束均有对应技术路径。

**[一般]** 网关/实时通道问题会影响需求中“WebSocket 实时通知”和“AI 流式响应”的完整交付闭环。虽然业务服务和前端层面对通知、SSE、补拉、游标、read-token 均有设计，但入口层缺少可落地的协议代理决策，数据流从浏览器到通知服务/AI 服务存在基础设施断链风险。

### 3. 可操作性

**[通过]** 对服务目录、分层、持久化公共表、事件信封、幂等键、状态推进、前端路由/store、部署 profile、测试分层和 P0 验收脚本给出了清晰实现路径。

**[严重]** 实现者不能据当前方案直接启动 `api-gateway` 与实时通信实现。方案同时要求 `api-gateway` 做 Spring MVC 网关、WebSocket 透传、SSE 透传、本地 `/ws/session-control` handler、JWT 初校验和 Nginx `/ws` 代理目标，但没有给出具体依赖、路由配置、WebSocket handshake/upgrade 处理、长连接超时配置、负载均衡策略和安全校验位置。由于 WebSocket 通知和权限控制消息是 P0/最终交付要求，该开放问题会阻塞基础工程搭建。

## 修改要求

- **问题**：`api-gateway` 使用 Spring Cloud Gateway Server Web MVC 但承担 WebSocket/SSE 统一入口，缺少可验证的 WebSocket 代理与长连接实现方案。
- **原因**：WebSocket 实时通知、权限刷新控制消息和 AI 流式响应是规范输入中的必做能力。若网关技术栈不能按方案透传或承载这些通道，前端统一访问网关、通知服务 session 管理、权限变化控制消息、SSE 断线恢复和部署代理都会失去明确实现路径。
- **建议方向**：在技术方案中做出明确且可验证的二选一或三选一决策：1. 改用 Spring Cloud Gateway Server WebFlux 承担 API/SSE/WebSocket 统一网关，并列出 BOM、依赖、`ws/wss` 路由、超时和认证转发策略；2. 保持 MVC 网关只代理 REST/SSE，WebSocket 由 Nginx 直连 `notification-service` 和网关本地 session-control 或改为 notification-service 统一承载，并说明鉴权、CORS、traceId 和部署路由；3. 使用 Spring MVC/Servlet WebSocket handler 在网关本地终止连接并通过内部事件或消息转发通知，但需同步调整 `notification-service` 的职责边界和 OOD 契约。修订后必须补充 `/ws/notifications`、`/ws/session-control`、`/api/ai/stream-sessions/{id}/events` 的入口归属、代理方式、认证方式和本地开发/Compose/Nginx 配置。

- **问题**：后端依赖版本没有收敛到可执行 BOM 组合。
- **原因**：当前仅写 Spring Boot 3.5.x、Spring AI 1.1.x 和 Spring Cloud Gateway Server Web MVC，未指定 Spring Cloud Release Train 与兼容关系。多服务父工程开始编码时会遇到依赖版本选择、启动兼容性和 Knife4j/Spring AI/Gateway/OpenFeign 组合验证问题。
- **建议方向**：明确父工程的 Spring Boot patch 版本、Spring Cloud Release Train、Spring AI BOM 版本、Knife4j starter 版本、Java 版本和 Maven Enforcer 规则；若网关改为 WebFlux，也要说明仅网关服务可使用 WebFlux，业务服务继续使用 Spring MVC。
