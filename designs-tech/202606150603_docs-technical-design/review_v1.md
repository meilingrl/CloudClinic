# 技术方案审查报告（v1）

## 审查结果

APPROVED

## 逐维度审查

### 1. 技术准确性

**[通过]** 后端选型 Spring Boot 3、Spring MVC、Spring Data JPA、MySQL、Bean Validation、JWT、Knife4j OpenAPI3 Jakarta starter 与任务约束一致。Spring Boot 3 系列 Java 17 与 Maven 3.6.3 以上要求、Spring `RestClient` 作为同步 HTTP Client、Vite 开发期不完整类型检查、Vue 使用 `vue-tsc` 做 SFC 类型检查等技术判断与官方文档一致。

**[通过]** Knife4j 对 Spring Boot 3 使用 OpenAPI3/Jakarta starter 的方向成立，且方案明确接口注解采用 OpenAPI3 注解体系、文档入口使用 `/doc.html`、OpenAPI JSON 使用 `/v3/api-docs`，可支撑需求中的 Knife4j API 文档交付。

**[通过]** JPA 映射原则、MySQL 当前有效唯一约束使用 `currentUniqueKey`、JSON 字段只放低频快照、状态机采用枚举 + Policy + 状态条件更新的实现路径，符合 MySQL 与 Spring Data JPA 的能力边界。

**[通过]** AI 能力封装为 `AiApplicationService`、`AiClient`、`MockAiClient`、`HttpAiClient`、`PromptTemplateService`、`RagRetrievalService` 和 `AiInteractionRecord`，并规定业务模块不得直接调用 AI Client，能够满足真实大模型和模拟服务可替换的要求。

**[轻微]** JWT 库写为 `jjwt` 或 `java-jwt` 均可，并推荐 `jjwt-api` + `jjwt-impl` + `jjwt-jackson`。虽然已有推荐实现，不阻碍编码启动，但后续实施文档或 `pom.xml` 中应最终固定一种依赖组合。

**[轻微]** Spring Boot 3.5.x 与 Knife4j starter 的具体版本组合建议在编码前锁定并做一次 `/v3/api-docs` 与 `/doc.html` 启动验证，避免 springdoc 传递依赖版本差异造成接口文档运行期问题。

### 2. 完备性

**[通过]** 方案覆盖需求中的核心技术栈、模块化单体后端、Vue 3 + TypeScript 前端、统一登录和多角色工作台、患者端、医生端、医技端、药房端、收费/管理端基础入口。

**[通过]** 门诊主流程数据流完整：患者预问诊和分诊、挂号支付、候诊叫号、初诊、AI 辅助诊断和医嘱建议、检查/检验/处置确认、支付、医技任务、结果回流、处方和 AI 审核、处方支付、药房发药、AI 病历、病案归档均有对应技术路径。

**[通过]** 坐诊管理相关的病案管理、处方模板、处置管理均被纳入模块、表分组、页面路由、应用服务、状态流转和编码优先级，没有遗漏需求中新增的坐诊管理关键能力。

**[通过]** 支付、退款、发票、日结、退药、质量反馈、RAG、WebSocket/流式响应等能力被明确分为核心、可裁剪或增强范围，边界与教学项目定位一致，没有把可选能力错误压入核心必选。

**[通过]** 非功能与交付要求有对应落点：本地启动命令、Knife4j 文档、数据库结构导出、前端类型检查、后端单元/集成/Controller/AI 测试、关键页面联调和完整演示主线均已覆盖。

### 3. 可操作性

**[通过]** 后端包结构、分层职责、跨模块调用规则、事务边界、异常映射、配置项、读模型接口、幂等和并发控制策略明确，实现者可以据此拆分 Controller、ApplicationService、Policy、Repository 和 DTO。

**[通过]** 前端目录结构、路由、Pinia store、Axios 拦截器、角色守卫、页面实现顺序和 AI 交互策略明确，能够指导前端按工作台和长流程读模型实现。

**[通过]** 关键状态机已给出明确结论：挂号候诊、医技/处置任务、处方支付发药、退款多阶段幂等、病案归档阻断条件均有清晰状态推进规则，不需要实现者再自行探索方向。

**[通过]** 方案保留了架构设计中的接口命名和读模型优先级，并明确刷新、换设备、长流程恢复不依赖前端本地状态，能够支撑前后端联调和答辩演示。

**[轻微]** 技术方案没有逐项展开所有接口 DTO 和字段表，而是引用架构设计中的接口路径并给出实现策略。考虑到待实现路径、优先级和模块边界已明确，且架构文档已包含详细契约，此项不阻碍编码启动。
