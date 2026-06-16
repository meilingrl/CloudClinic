# 详细设计（v1）

## 概述
本轮任务在空项目 `/root/work/medicalhealth` 中创建 `docs` 目录，并交付两个面向后续实现的 Markdown 设计文档：

- `docs/2_design.md`：医疗健康系统的业务与产品设计说明。
- `docs/3_technical_design.md`：医疗健康系统的技术架构、接口、存储、安全、测试与部署设计说明。

设计范围限定为文档交付，不创建应用源码、构建脚本、配置文件或测试代码。文档内容基于项目名 `medicalhealth` 合理补齐为“面向患者、医生、运营管理员的医疗健康服务平台”，覆盖预约问诊、电子病历、健康档案、处方、随访、通知、权限审计等核心能力。

## 文件规划
| 文件路径 | 操作 | 职责 |
|---------|------|------|
| `/root/work/medicalhealth/docs/` | 新建 | 存放项目设计与技术设计文档 |
| `/root/work/medicalhealth/docs/2_design.md` | 新建 | 描述系统目标、用户角色、业务模块、领域模型、业务流程、页面/API 边界、安全合规与验收标准 |
| `/root/work/medicalhealth/docs/3_technical_design.md` | 新建 | 描述技术架构、服务划分、数据模型、接口规范、数据流、安全、测试、部署、可观测性与演进计划 |

## 类型定义

### DesignDocument
**形态**：Markdown document  
**包路径**：`docs/2_design.md`  
**职责**：作为医疗健康系统的业务设计说明，约束后续需求拆分、产品实现和验收口径。  

**结构签名定义**：
- `# MedicalHealth 设计说明`
- `## 1. 背景与目标`
- `## 2. 用户角色与权限边界`
- `## 3. 业务模块设计`
- `## 4. 核心领域模型`
- `## 5. 关键业务流程`
- `## 6. 页面与交互边界`
- `## 7. 数据流与状态流转`
- `## 8. 安全、隐私与合规要求`
- `## 9. 非功能性要求`
- `## 10. 验收标准`
- `## 11. 待确认事项`

**公开接口**：不适用代码接口；对后续实现暴露以下文档契约：
- `用户角色` 必须包含患者、医生、运营管理员、系统管理员。
- `业务模块` 必须包含身份认证、患者健康档案、预约问诊、电子病历、处方与医嘱、随访计划、通知中心、后台运营、审计合规模块。
- `核心领域模型` 必须列出实体名称、关键字段、实体关系和状态枚举。
- `关键业务流程` 必须覆盖注册登录、预约、问诊、病历归档、处方审核、随访提醒。
- `验收标准` 必须可检查、可执行。

**构造方式**：由实现阶段新建 Markdown 文件，并按上述章节一次性写入完整内容。  
**类型关系**：与 `TechnicalDesignDocument` 互补；业务对象、模块边界和流程状态必须被技术设计引用并细化为数据表、接口和服务职责。

### TechnicalDesignDocument
**形态**：Markdown document  
**包路径**：`docs/3_technical_design.md`  
**职责**：作为医疗健康系统的实现级技术设计说明，约束后续服务、接口、数据库、安全、测试与部署方案。  

**结构签名定义**：
- `# MedicalHealth 技术设计说明`
- `## 1. 技术目标与约束`
- `## 2. 总体架构`
- `## 3. 服务与模块划分`
- `## 4. 数据模型与存储设计`
- `## 5. API 设计`
- `## 6. 核心数据流`
- `## 7. 安全与隐私保护`
- `## 8. 错误处理与审计`
- `## 9. 测试策略`
- `## 10. 部署与运维`
- `## 11. 可观测性`
- `## 12. 风险与演进计划`

**公开接口**：不适用代码接口；对后续实现暴露以下文档契约：
- `总体架构` 必须说明前端、后端 API、数据库、缓存、对象存储、消息队列、通知服务之间的职责与调用关系。
- `服务与模块划分` 必须与 `docs/2_design.md` 的业务模块一一对应或明确说明聚合关系。
- `数据模型` 必须至少包含 users、patients、doctors、appointments、consultations、medical_records、prescriptions、follow_up_plans、notifications、audit_logs。
- `API 设计` 必须给出 URL、方法、用途、主要请求字段、主要响应字段和权限要求。
- `安全与隐私保护` 必须覆盖认证授权、敏感数据加密、最小权限、审计、日志脱敏、备份恢复。
- `测试策略` 必须覆盖单元、接口、集成、端到端、安全、性能和数据迁移验证。
- `部署与运维` 必须覆盖环境划分、配置管理、迁移发布、回滚、健康检查。

**构造方式**：由实现阶段新建 Markdown 文件，并按上述章节一次性写入完整内容。  
**类型关系**：依赖 `DesignDocument` 中的模块、领域模型和流程定义；为后续代码任务提供服务边界、数据结构和接口清单。

### DomainEntity
**形态**：文档内表格项  
**包路径**：`docs/2_design.md#核心领域模型` 与 `docs/3_technical_design.md#数据模型与存储设计`  
**职责**：统一业务实体命名、关键字段和关系，避免业务设计与技术设计脱节。  

**字段签名定义**：
- `name: string`：实体名称。
- `description: string`：实体职责。
- `key_fields: string[]`：关键字段名称与含义。
- `relations: string[]`：与其他实体的关联关系。
- `states?: string[]`：存在生命周期时的状态枚举。

**公开接口**：文档中以 Markdown 表格呈现，不提供代码方法。  
**构造方式**：实现阶段在两个目标文档中分别以业务视角和技术视角写入。  
**类型关系**：被 `BusinessFlow`、`ApiEndpoint`、`StorageTable` 引用。

### BusinessFlow
**形态**：文档内流程说明  
**包路径**：`docs/2_design.md#关键业务流程` 与 `docs/3_technical_design.md#核心数据流`  
**职责**：定义主要用户旅程、状态变化和跨模块协作。  

**字段签名定义**：
- `flow_name: string`：流程名称。
- `actors: string[]`：参与角色。
- `preconditions: string[]`：前置条件。
- `steps: string[]`：顺序步骤。
- `postconditions: string[]`：完成后的业务结果。
- `failure_paths: string[]`：异常或拒绝路径。

**公开接口**：文档中以编号列表或表格呈现，不提供代码方法。  
**构造方式**：每个核心流程独立小节描述。  
**类型关系**：引用 `DomainEntity`；技术文档中需映射到 API 调用、数据库写入和通知事件。

### ApiEndpoint
**形态**：文档内表格项  
**包路径**：`docs/3_technical_design.md#API设计`  
**职责**：规定后续 REST API 的外部契约。  

**字段签名定义**：
- `method: GET | POST | PUT | PATCH | DELETE`
- `path: string`
- `description: string`
- `auth: string`
- `request_fields: string[]`
- `response_fields: string[]`
- `errors: string[]`

**公开接口**：文档中以 Markdown 表格呈现，不提供代码方法。  
**构造方式**：按认证、患者、医生、预约、问诊、病历、处方、随访、通知、管理与审计分组。  
**类型关系**：引用 `StorageTable` 和 `BusinessFlow`；错误码使用 `ErrorContract`。

### StorageTable
**形态**：文档内表格项  
**包路径**：`docs/3_technical_design.md#数据模型与存储设计`  
**职责**：定义数据库表、关键字段、索引、约束与敏感性。  

**字段签名定义**：
- `table_name: string`
- `purpose: string`
- `primary_key: string`
- `columns: string[]`
- `indexes: string[]`
- `sensitive_fields: string[]`
- `retention_policy: string`

**公开接口**：文档中以 Markdown 表格呈现，不提供代码方法。  
**构造方式**：以关系型数据库优先，补充缓存、对象存储和搜索索引用途。  
**类型关系**：由 `DomainEntity` 映射而来，被 `ApiEndpoint` 和数据流引用。

### ErrorContract
**形态**：文档内错误规范  
**包路径**：`docs/3_technical_design.md#错误处理与审计`  
**职责**：定义后续服务统一错误响应、业务错误分类和审计事件规则。  

**字段签名定义**：
- `code: string`：稳定错误码，例如 `AUTH_UNAUTHORIZED`、`APPOINTMENT_SLOT_UNAVAILABLE`。
- `message: string`：可展示错误摘要。
- `trace_id: string`：请求追踪标识。
- `details?: object`：字段级错误或调试上下文，生产环境不得包含敏感信息。

**公开接口**：文档中描述统一 JSON 错误响应格式和错误码分类，不提供代码方法。  
**构造方式**：技术文档中以响应结构和错误码表呈现。  
**类型关系**：被所有 `ApiEndpoint` 使用；严重错误需要写入 `audit_logs`。

## 错误处理
本轮不实现运行时代码，因此错误处理设计以文档约束形式交付：

- 文件创建失败：实现阶段应停止并报告无法写入目标路径。
- 目录不存在：实现阶段应先创建 `/root/work/medicalhealth/docs`。
- 文档内容冲突：以任务文件中的交付物路径和范围为准，不扩展源码交付。
- 技术设计中的错误策略：使用统一 JSON 错误结构、稳定业务错误码、HTTP 状态码与审计日志结合；患者隐私、诊疗数据、认证凭据不得出现在错误消息或普通日志中。

## 行为契约
- 实现阶段必须只新增或修改 `/root/work/medicalhealth/docs/2_design.md` 与 `/root/work/medicalhealth/docs/3_technical_design.md`，除创建 `docs` 目录外不得引入无关文件。
- 两个文档必须是完整 Markdown 文档，具备标题、章节层级、表格或列表，不能只写占位内容。
- `docs/2_design.md` 必须偏业务设计，避免陷入具体代码实现；`docs/3_technical_design.md` 必须偏技术落地，包含接口、存储、安全、测试、部署等可执行细节。
- 两个文档必须共享一致的领域术语：患者、医生、预约、问诊、电子病历、处方、随访、通知、审计。
- 所有设计假设必须在文档中明确说明，避免伪装为已验证的现状。
- 医疗健康场景涉及敏感信息，文档必须将隐私保护、权限边界、审计追踪、数据加密和日志脱敏列为一等设计约束。
- 验收时应检查目标文件存在、非空、章节完整，并确认文档覆盖任务要求中的业务模块、领域模型、数据流、接口、存储、安全、测试、部署。

## 依赖关系
- 依赖任务文件：`/root/work/implements/202606150823_complete_design_docs/task_v1.md`。
- 依赖项目根目录：`/root/work/medicalhealth`。
- 依赖现有项目状态：项目当前无源码和文档，因此文档无需兼容已有代码接口。
- 暴露给后续任务的公开接口：`docs/2_design.md` 与 `docs/3_technical_design.md` 的章节结构、实体命名、接口清单、存储表设计、安全要求和验收标准。
