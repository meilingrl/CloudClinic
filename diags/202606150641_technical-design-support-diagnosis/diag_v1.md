# docs/3_technical_design.md 支撑性诊断报告

## 诊断结论

`docs/3_technical_design.md` 总体能够支撑 `docs/2_design.md` 和 `docs/1_requirements.md` 进入编码实现阶段，但它的支撑方式是“技术落地方案 + 对架构设计的引用”，不是一份可脱离 `docs/2_design.md` 独立编码的完整接口规格。

因此结论分两层：

- 若编码团队同时使用 `docs/2_design.md` 作为详细领域、状态、接口和字段契约，`docs/3_technical_design.md` 是成立的，能够支撑需求和架构设计。
- 若要求 `docs/3_technical_design.md` 单独承担完整实现规格，则支撑不足，主要缺口在接口 DTO 细节、表字段细节、裁剪范围一致性和验收用例颗粒度。

根因不是技术路线错误，而是 `docs/3_technical_design.md` 有意把大量细节“沿用架构设计”，导致它更像编码前技术实施指南，而不是架构设计的完整下钻版。

## 证据链

### 1. 技术选型支撑需求中的硬约束

需求明确要求前端使用 Vue 3、TypeScript、Vite、Element Plus、Axios、Vue Router、Pinia；后端使用 Spring Boot 3、Spring MVC、Spring Data JPA、MySQL、Knife4j、统一响应、异常处理、跨域和 RESTful API + JWT（`docs/1_requirements.md:35-43`、`docs/1_requirements.md:57-65`）。

技术方案逐项落地为 Java 17、Spring Boot 3.5.x、Spring MVC、Spring Data JPA、MySQL 8.x、Knife4j OpenAPI3、JWT、RestClient/WebClient、Vue 3、TypeScript、Vite、Element Plus、Vue Router、Pinia、Axios，并给出本地运行和联调方式（`docs/3_technical_design.md:21-51`）。这部分与需求和架构设计一致。

### 2. 模块化单体和分层边界支撑架构设计

架构设计要求模块化单体、REST API、`VisitCase` 主线、各子流程独立生命周期，以及 AI 输出必须人工确认（`docs/2_design.md:3-16`）。

技术方案在方案目标中保留同一核心约束（`docs/3_technical_design.md:3-7`），并给出后端包结构、业务包内部结构和跨模块调用规则（`docs/3_technical_design.md:53-86`）。这些规则能支撑架构设计中的 Controller、ApplicationService、Domain、Repository 分层，以及支付成功后跨模块推进状态的实现方式。

### 3. 数据模型方向支撑需求的数据持久化范围

需求要求保存患者、医生、科室、挂号、候诊、初诊、病案、处方、模板、药品、处置、检查/检验、支付、发药、病历和 AI 记录等数据（`docs/1_requirements.md:51-53`、`docs/1_requirements.md:77-85`、`docs/1_requirements.md:185-189`）。

架构设计已细化出核心实体和持久化边界（`docs/2_design.md:58-152`），技术方案进一步给出 JPA 映射原则、表分组、当前有效唯一约束和 JSON 字段边界（`docs/3_technical_design.md:141-199`）。虽然技术方案没有完整重复 `docs/2_design.md` 的字段表，但表分组覆盖了主流程和 AI 记录，能支撑数据库设计方向。

### 4. 主流程状态支撑门诊闭环

需求主流程要求“患者 AI 问诊/分诊 -> 挂号候诊 -> 医生初诊 -> 检查/检验/处置 -> 结果回流 -> 确诊处方 -> 支付发药 -> 病历归档”（`docs/1_requirements.md:49-55`、`docs/1_requirements.md:151-159`、`docs/1_requirements.md:201-211`）。

架构设计将该流程拆成 `VisitCaseStage`、挂号候诊、检查/检验/处置、处方支付发药、病历病案和 AI 确认状态（`docs/2_design.md:154-204`）。技术方案对应给出状态机落地规则：`VisitCaseStage`、挂号候诊、医技/处置任务、处方支付药房、退款归档终态和事务边界（`docs/3_technical_design.md:201-273`）。这能支撑主流程闭环。

### 5. AI 能力支撑需求中的核心和增强 AI 节点

需求将智能分诊、AI 处方审核、AI 病历生成作为核心，同时把辅助诊断、检查/检验建议、医技初步报告、用药建议和 RAG 作为主流程或增强能力（`docs/1_requirements.md:43-45`、`docs/1_requirements.md:87-141`、`docs/1_requirements.md:161-179`）。

技术方案给出 `AiApplicationService`、`AiClient`、`MockAiClient`、`HttpAiClient`、`PromptTemplateService`、`RagRetrievalService`、`AiResultParser` 和 `AiInteractionRecordRepository`，并列出 `TRIAGE`、`DIAGNOSTIC_ASSIST`、`ORDER_SUGGESTION`、`MEDICATION_SUGGESTION`、`PRESCRIPTION_REVIEW`、`MEDICAL_RECORD_DRAFT`、`EXAMINATION_REPORT_ASSIST`、`LAB_REPORT_ASSIST`、`TECH_REPORT_ASSIST` 等场景（`docs/3_technical_design.md:275-321`）。这与需求和架构设计匹配。

### 6. 前端工程、路由和交互支撑角色端侧要求

需求要求患者端、医生端、医技端、药房端、管理端和可选收费员端具备清晰职责，并要求长流程状态、AI loading、错误降级和前后端联调体验（`docs/1_requirements.md:15-33`、`docs/1_requirements.md:85-97`、`docs/1_requirements.md:151-157`）。

技术方案给出 `views/auth/patient/doctor/tech/treatment/pharmacy/cashier/admin` 目录、角色路由、路由守卫、Pinia store、Axios 拦截器、页面实现顺序和任务状态按钮展示规则（`docs/3_technical_design.md:364-520`）。这能支撑需求中的端侧划分和演示体验。

## 已定位的主要问题

### 问题一：技术方案不能单独替代架构设计的详细接口契约

`docs/3_technical_design.md` 在 REST API 章节明确写道“接口路径沿用架构设计，不再另设一套命名”，随后只列 Controller 分组、DTO 命名规则和优先读模型接口（`docs/3_technical_design.md:323-362`）。而 `docs/2_design.md` 才包含大量具体请求字段、响应字段、状态校验和错误返回，例如挂号、支付、退款、处方、医技、药房、管理端、病案和 AI 请求响应模型（`docs/2_design.md:236-482`）。

根因：技术方案选择引用架构设计作为接口契约源，没有在自身文档中复制或汇总关键 DTO 字段。因此它能“支撑”但不能“单独支撑”编码。

影响：如果开发者只看 `docs/3_technical_design.md`，会知道模块和优先级，但无法完整实现请求/响应 DTO、权限校验、状态冲突和错误码。

### 问题二：“第一批必须建表”与“可裁剪/第二优先级”存在范围张力

技术方案在表分组中写“第一批必须建表”，其中包括退款、发票补打、日结、质量反馈、处置独立执行、退药退款、知识库等表（`docs/3_technical_design.md:163-178`）。但后文又把退费退款、退药、发票、日结、处方模板维护、处置独立入口、质量反馈、管理端知识库和 RAG 放入第二阶段增强页面或第二优先级（`docs/3_technical_design.md:490-499`、`docs/3_technical_design.md:622-628`），并在可裁剪边界中说明发票、日结、退药、部分退款可延后，RAG 可简化（`docs/3_technical_design.md:594-600`）。

根因：技术方案把“为后续兼容预留表结构”和“第一阶段必须实现”混用了同一个“必须建表”措辞。

影响：编码排期会产生歧义。团队可能误以为所有增强能力都必须在第一阶段完成数据库与接口联调，从而扩大范围；也可能相反地延后必要表结构，后续引入退款、退药、发票和质量反馈时破坏已有状态机。

### 问题三：数据库字段级实现主要依赖 `docs/2_design.md`，技术方案只给了分组和规则

技术方案给出了 JPA 映射原则、表清单和唯一约束规则（`docs/3_technical_design.md:141-199`），但没有给出每张表的字段清单、索引示例和枚举字段对应关系。`docs/2_design.md` 的“核心表字段与关系设计”才是字段级落点（`docs/2_design.md:512-566`）。

根因：技术方案定位为编码技术路线，没有把架构设计中的字段表抽取成实现检查清单。

影响：只看技术方案时，Repository、Entity、DTO 与 MySQL DDL 的落地颗粒度不足。尤其是 `currentUniqueKey`、退款操作日志、药房退药、病案补充、AI 调用记录等高耦合表，如果没有同步引用 `docs/2_design.md`，容易实现出字段不全或唯一约束不可落库的问题。

### 问题四：验收方案覆盖主线，但缺少异常主线的最小验收清单

技术方案提供了测试分类和 14 步联调验收主线（`docs/3_technical_design.md:548-579`），能覆盖正常演示闭环。但需求和架构设计都强调 AI 降级、支付状态、退款、退药、过号、版本冲突、归档阻断等异常或边界状态（`docs/1_requirements.md:155-159`、`docs/2_design.md:568-604`）。技术方案只在测试分类中概括提到状态转换、超时、解析失败和降级结构（`docs/3_technical_design.md:550-562`），没有形成可执行的最小异常验收用例。

根因：技术方案把异常处理放在架构规则和单元/集成测试分类层面，没有转化为联调验收必测路径。

影响：实现团队可能只跑通正常流程，遗漏 AI 失败手动继续、未支付挂号不进队列、医技任务未开始不能保存结果、退款未关闭阻断归档、处方 AI 审核旧指纹失效等关键状态。

## 支撑性判断

按“是否足以指导编码进入第一阶段闭环”判断：可以支撑。技术方案已经明确技术栈、工程结构、模块边界、事务边界、状态机落地、AI 服务封装、前端路由、交互策略、并发幂等、测试主线和裁剪优先级。

按“是否完整覆盖 `docs/2_design.md` 的所有详细契约并能脱离架构设计直接编码”判断：不完全支撑。它需要把 `docs/2_design.md` 作为详细领域与接口规格共同使用。

## 修复者需要知道的定位点

若后续要提升 `docs/3_technical_design.md` 的独立支撑能力，应优先处理以下位置：

- `docs/3_technical_design.md:323-362`：REST API 实现策略过于汇总，应增加“详见 docs/2_design.md 接口契约”索引表，或抽取每个 Controller 的核心 DTO 清单。
- `docs/3_technical_design.md:163-178`、`docs/3_technical_design.md:581-628`：统一“必须建表”和“可延后实现”的措辞，区分“第一阶段必须落库”“预留表结构”“后续增强再建表”。
- `docs/3_technical_design.md:141-199`：若希望单文档可编码，需要补充字段级表设计索引，至少引用 `docs/2_design.md:512-566` 作为权威字段来源。
- `docs/3_technical_design.md:548-579`：增加最小异常验收清单，覆盖 AI 降级、支付幂等、队列过号、医技未开始保存结果、处方审核旧指纹、退款阻断归档和病案归档冲突。

## 最终诊断

`docs/3_technical_design.md` 对 `docs/1_requirements.md` 和 `docs/2_design.md` 的主干支撑成立；不足集中在“独立可编码规格”的完整性，而不是业务理解或技术选型错误。编码阶段应把 `docs/3_technical_design.md` 作为技术实施指南，把 `docs/2_design.md` 作为详细领域、接口、字段和异常契约来源，并在范围裁剪和异常验收处补充明确清单。
