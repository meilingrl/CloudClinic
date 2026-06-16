# 技术方案设计任务

用户原始指令：

`$cangjie-technical-design-harness 用docs/2_design.md和docs/1_requirements.md 迭代生成完整的技术文档。`

## 输入文档

- `/root/work/docs/1_requirements.md`：完整需求澄清文档，是功能范围、角色、业务流程、交付成果、答辩要求和非功能要求的规范来源。
- `/root/work/docs/2_design.md`：架构级 OOD 设计方案，是微服务划分、数据所有权、事件协作、核心抽象、接口与部署边界的规范来源。

## 任务目标

基于上述两份文档，迭代生成完整的技术方案文档。技术方案应衔接需求与架构设计，进一步明确编码实现前必须确定的技术选型、技术路径、关键数据流、跨服务协作策略、前后端实现策略、AI/Spring AI 集成方案、流式响应、WebSocket 通知、RAG/Prompt/向量检索、数据库与事件可靠性、接口文档、测试联调、部署和运维方案。

设计时必须完整阅读两份输入文档，以二者为准，不得只依赖本任务说明摘要。

## 输出要求

- 输出到调用方指定的技术方案文件路径。
- 文档应是完整技术方案，而不是需求文档或架构级 OOD 的重复摘要。
- 所有技术选型和方案决策应明确到实现者可直接开始编码的程度，但不要写具体代码实现。
- 方案需保持 Spring Boot 3、Spring MVC、Spring Data JPA、Spring AI、MySQL、JWT、Knife4j、Vue 3、TypeScript、Vite、Element Plus、Axios、Vue Router、Pinia、微服务实际落地、API Gateway、REST/OpenFeign、事件、Outbox/Inbox、幂等和 Saga 等既定约束。
- AI 能力必须通过 Spring AI 和 `ai-service` 统一封装，业务服务不得直接裸 HTTP 调用模型。
- 需要覆盖完整交付范围：门诊主流程、坐诊管理、处方模板、处置管理、检查检验、支付收费、发票日结、药房、病历病案、WebSocket、AI 流式响应、Prompt 模板工程、医学知识库与 RAG、影像 AI 分析、AI 医生排班、前后端分离部署和微服务拆分/部署。
