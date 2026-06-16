# 技术方案审查报告（v2）

## 审查结果

APPROVED

## 逐维度审查

### 1. 技术准确性

**[通过]** 方案固定的 Java 17、Spring Boot `3.5.15`、Spring Cloud Dependencies `2025.0.3`、Spring AI BOM `1.1.8`、Knife4j `4.5.0` 均可在 Maven Central 定位，且 Spring Cloud `2025.0.x` 与 Spring Boot `3.5.x` 的版本线选择与当前 Spring Cloud 兼容矩阵一致。

**[通过]** `api-gateway` 改为 Spring Cloud Gateway Server WebFlux，并使用 `spring-cloud-starter-gateway-server-webflux`，能够覆盖 REST、SSE 与 WebSocket 统一入口需求；业务服务继续使用 Spring MVC，符合需求中 Spring MVC 业务开发模型和 OOD 中统一网关边界。

**[通过]** Spring AI 集成路径明确收敛到 `ai-service`，通过 `ChatClient`、结构化输出、Embedding、VectorStore、Prompt、RAG 和 streaming 组织 AI 能力；业务服务不得直接依赖模型 provider、Embedding 或 VectorStore，符合规范输入要求。

**[通过]** Redis VectorStore、RabbitMQ、Spring MVC WebSocket、OpenFeign、Flyway、JPA、JWT/service token、Knife4j 聚合、Outbox/Inbox 与 WebFlux Gateway 的选型均为可实现技术路径，未发现与语言、框架或库能力冲突的决策。

**[轻微]** JWT 库保留了 "`jjwt` 0.12.x 或等价 JOSE/JWT 库" 的弹性。方案已给出默认方向，不阻塞实现；编码前若需进一步收敛，可在父 POM 中固定具体 JWT artifact。

### 2. 完备性

**[通过]** 方案结合 `/root/work/docs/1_requirements.md` 与 `/root/work/docs/2_design.md` 覆盖了完整门诊主流程：预问诊、智能分诊、挂号候诊、医生坐诊、检查检验、处置、处方、支付收费、发票日结、药房发药、病历病案归档。

**[通过]** 方案覆盖了任务要求的全部 AI 能力：Spring AI 统一封装、AI 流式响应、Prompt 模板工程、RAG/知识库、AI 诊断与医嘱建议、处方审核、AI 病历、医技 AI 初步报告、影像 AI 分析、AI 医生排班、mock 和降级。

**[通过]** 微服务拆分、数据所有权、独立 schema、独立 Knife4j、service token、网关 route、兼容入口、Outbox/Inbox、Saga、单源支付/退款、处方发药唯一派生事件、通知来源 XOR、权限变更控制通道等 OOD 关键约束均有对应实现路径。

**[通过]** 前端策略覆盖 Vue 3、TypeScript、Vite、Element Plus、Axios、Vue Router、Pinia、角色工作台、AI store、通知 store、session-control store、SSE 重连、WebSocket 补拉和前端事实源边界。

**[通过]** 测试、验收、部署和运维覆盖 P0 最小闭环与最终完整交付能力，包含 Gateway/SSE/WebSocket、事件断言、Prompt/RAG、影像 AI、退款退药、发票日结、死信治理、归档 blocking/warning 和通知矩阵负例。

### 3. 可操作性

**[通过]** 技术决策均给出明确默认路径：WebFlux Gateway、业务服务 Spring MVC、RabbitMQ topic exchange、MySQL 8.x、Flyway、Redis VectorStore、SSE AI 流式、`notification-service` WebSocket、`api-gateway` 本地 `/ws/session-control`。

**[通过]** 数据流形成闭环：用户请求经 Nginx 和网关进入服务；同步 REST/OpenFeign 用于即时查询和短链路校验；跨服务状态通过 Outbox/RabbitMQ/Inbox 推进；AI 流式 final 通过 `AiStreamCompletedEvent` 写回业务草稿或建议；通知经 `NotificationRequestedEvent` 落表、推送和补拉。

**[通过]** 实现者可直接按方案启动工程：Maven 多模块结构、服务职责、公共库边界、端口、profiles、Nginx/Vite 代理、长连接配置、公共表、事件信封、P0 事件、幂等键、验收脚本和里程碑均已明确。

**[通过]** 方案没有将关键问题留作开放探索；对可裁剪或 fallback 的内容均声明了默认实现和完整交付要求，不影响编码启动。
