# OOD 设计方案审查报告（v1）

## 审查结果

APPROVED

## 逐维度审查

### 1. 类型系统可行性

**[通过]** 设计中主要类型形态与 Spring Boot 3 / Java 生态可行实现方式匹配：UserAccount、VisitCase、Registration、Prescription、PaymentRecord、MedicalRecord 等有生命周期和状态变化的对象适合作为实体类；Role、VisitStage 等有限集合适合作为枚举或受控字典；AiCapability、AiClient、KnowledgeRetriever 等外部能力和可替换能力适合以接口表达；ClinicalOrder、AiSuggestion、CatalogItem 等公共语义可用抽象类或接口承载，并由具体检查、检验、处置和建议类型表达差异。

**[通过]** 设计没有要求 Java 不支持的多继承模型。涉及共享状态与多态扩展时，方案已提示可用抽象基类承载共享状态、具体实体表达差异，或用接口隔离能力契约，符合 Java 单继承、多接口实现的类型约束。

**[通过]** 设计未引入高风险泛型抽象或过度类型技巧。PaymentRecord 关联不同收费对象、CatalogItem 覆盖不同基础目录等位置属于后续详细设计需要落地的建模选择，但在架构级 OOD 层面可通过受控对象类型、关联表、枚举或独立实体引用实现，不构成类型系统不可行。

### 2. 标准库与生态覆盖

**[通过]** 设计依赖的能力均在 Spring Boot 3、Spring MVC、Spring Data JPA、Validation、JWT、MySQL、Vue 3、TypeScript、Axios、Vue Router、Pinia、Element Plus 等常规生态范围内，符合需求文件明确的技术栈。

**[通过]** 统一响应、全局异常处理、RESTful API、Repository 持久化、HTTP AI Client、跨域配置、接口文档、前端路由守卫和 Axios 拦截器均有成熟实现路径。Knife4j / Swagger3 虽未作为核心抽象展开，但设计层面的后端接口结构不妨碍后续集成。

**[轻微]** 设计没有展开 Spring Data JPA 对继承实体映射、PaymentRecord 多业务对象关联和 CatalogItem 多目录抽象的具体策略。该内容属于详细设计或数据库设计阶段，可在后续选择单表继承、组合引用、显式类型字段或独立表建模，不阻塞架构级通过。

### 3. 语言特性可行性

**[通过]** 错误处理策略与 Spring Boot 实现方式匹配。设计区分业务错误、认证授权错误、参数校验错误、流程状态错误、资源不存在错误、外部服务错误和系统错误，并将流程校验放在领域服务或 WorkflowPolicy，避免 Controller 分散业务规则，足以指导后续全局异常处理与统一响应设计。

**[通过]** 并发与异步设计可行。方案明确业务服务保持无状态，领域状态通过数据库事务保证一致性；挂号、候诊、支付、医技任务、处方发药等竞争场景通过事务边界、乐观锁或受控状态更新处理；AI 耗时调用可同步演示，也可通过 AiInteractionRecord 承载异步状态，并支持 SSE、WebSocket 或轮询扩展。

**[通过]** 资源管理方案可行。外部 AI 调用被集中封装在 AiClient / AiOrchestrator 中，超时、供应商错误、解析失败和限流可统一转化为可降级结果并记录 AiInteractionRecord，避免业务模块直接依赖外部供应商细节。

**[通过]** 模块和包结构符合 Spring Boot 模块化单体组织方式。设计采用接口层、应用服务层、领域层、基础设施层，并按身份权限、基础资料、挂号候诊、预问诊分诊、门诊坐诊、医技、处置、处方用药、收费支付、药房、病历病案、AI 能力、通知扩展划分，适合后续映射到包结构与服务边界。

### 4. 设计一致性

**[通过]** 抽象职责清晰。VisitCase 作为一次门诊就诊上下文承载业务主线；Registration 和 QueueTicket 分离挂号与候诊；ConsultationRecord、Diagnosis、ClinicalOrder、PrescriptionDraft、Prescription、PaymentRecord、DispenseRecord、MedicalRecordDraft、MedicalRecord 等对象职责边界明确，能够支撑后续详细设计。

**[通过]** 协作关系形成闭环。方案覆盖患者预问诊与分诊、挂号候诊、医生叫号初诊、AI 辅助诊断与检查检验处置建议、医生确认、缴费、医技执行、结果回流、诊断确认、处方模板、AI 处方审核、支付发药、AI 病历生成、医生确认和病案归档，符合需求文件描述的完整门诊演示链路。

**[通过]** 依赖方向合理。业务模块通过 AI 能力接口请求建议，AI 模块不替代业务服务决策；基础资料由业务模块引用有效状态和业务语义，不依赖管理端页面；支付模块作为状态门禁服务于医技执行、处置执行和药房发药；通知扩展不反向污染核心流程。设计未暴露明显循环依赖。

**[通过]** 行为契约足以指导实现。关键医疗节点均坚持“AI 生成 + 人工确认”，并明确 AI 失败时的手动流程、支付状态门禁、结果回流、发药条件和归档条件。虽然未列出字段和方法签名，但符合架构级 OOD 抽象深度。

### 5. 设计质量

**[通过]** 职责划分基本遵循单一职责。认证权限、基础资料、挂号候诊、预问诊分诊、坐诊、医技、处置、处方、支付、药房、病历病案和 AI 能力均有独立职责，Controller、应用服务、领域对象、Repository 和外部客户端分工明确。

**[通过]** 抽象层次恰当。方案没有陷入字段、方法签名或表结构细节，但提供了足够的领域对象、模块边界、协作链路、异常分类和并发策略，可指导后续详细设计、数据库设计和编码实现。

**[通过]** 设计支持可测试性。AI 能力通过接口和适配器隔离，可使用模拟 AiClient / AiCapability 测试业务流程；WorkflowPolicy 可独立测试状态约束；支付、发药、医技任务和处方确认等状态变更可通过应用服务测试；前端按角色工作台和共享请求封装组织，便于隔离页面和 API 状态。

**[轻微]** 后续详细设计阶段建议补充关键状态机图或状态转移表，特别是 VisitStage、ClinicalOrder、PaymentRecord、Prescription、DispenseRecord 和 MedicalTechTask 的允许转移、幂等规则与角色权限矩阵。这会提升编码一致性，但当前设计已经给出足够方向，不构成阻塞。
