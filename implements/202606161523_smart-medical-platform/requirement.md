# 东软智慧云脑诊疗平台 - 完整实现需求

## 需求来源

将以下三份文档的内容全部实现：

1. `/root/work/docs/1_requirements.md` — 需求文档：完整的门诊业务闭环、11个核心任务、7种业务角色、Spring Boot 3 + Vue 3 前后端分离架构、Spring AI 统一集成
2. `/root/work/docs/2_design.md` — 架构级 OOD 设计：15个微服务划分、数据所有权、事件协作、核心抽象、接口与部署边界
3. `/root/work/docs/3_technical_design.md` — 技术方案：版本决策、工程组织、网关选型、认证授权、事件可靠性、Spring AI/RAG/流式实现、部署方案

## 项目概要

东软智慧云脑诊疗平台，面向实训教学的大模型驱动门诊流程自动化平台。系统围绕门诊场景展示大模型如何通过 Spring Boot 3 后端和 Spring AI 能力参与挂号、预问诊、分诊、初诊、检查检验建议、结果回流、处方、处置、支付、发药、病历生成和归档等业务链路。所有关键医疗决策必须由医生或对应岗位人员审核确认，AI 始终作为辅助能力存在。

## 核心架构

- 实际微服务架构，15个后端服务 + 1个网关 + 1个前端
- 后端：Spring Boot 3.5.15 + Spring Cloud 2025.0.3 + Spring AI 1.1.8 + Java 17
- 前端：Vue 3 + TypeScript + Element Plus + Pinia
- 数据库：MySQL 8.x，每服务独立 schema
- 消息：RabbitMQ topic exchange + Outbox/Inbox
- 网关：Spring Cloud Gateway Server WebFlux
- AI：通过 ai-service 统一封装 Spring AI

## 微服务清单

1. api-gateway (8080) - WebFlux网关
2. auth-service (8101) - 认证授权
3. catalog-service (8102) - 基础资料/排班
4. patient-service (8103) - 患者档案/预问诊
5. registration-service (8104) - 挂号/候诊
6. outpatient-service (8105) - 门诊坐诊/医嘱
7. medical-tech-service (8106) - 检查检验执行
8. treatment-service (8107) - 处置执行
9. prescription-service (8108) - 处方
10. billing-service (8109) - 收费支付
11. pharmacy-service (8110) - 药房发药
12. medical-record-service (8111) - 病历病案
13. ai-service (8112) - AI能力统一封装
14. notification-service (8113) - 通知/WebSocket
15. ops-service (8114) - 运维

## 实施里程碑

- 第一阶段：所有服务独立启动、schema、health、Knife4j、WebFlux网关route、service token、Outbox/Inbox基础表；完成认证、患者、预问诊、挂号、收费、候诊、VisitCase、通知基础和两条WebSocket通道。
- 第二阶段：完成P0医疗闭环：医技、处置、处方AI审核、药房、AI病历、正式病历和病案归档。
- 第三阶段：完成退款、退药、发票、日结、影像AI、医技AI报告、AI排班、Prompt/RAG、ops死信治理和完整前端页面。
- 第四阶段：补齐自动化验收、演示脚本、部署文档、数据库设计文档、答辩材料和异常场景截图。
