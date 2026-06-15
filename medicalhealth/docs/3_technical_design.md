# MedicalHealth 技术设计说明

## 1. 技术目标与约束
MedicalHealth 的技术设计目标是支撑患者、医生、运营管理员和系统管理员围绕预约问诊、电子病历、处方、随访、通知和审计完成稳定、安全、可追踪的业务闭环。

设计约束：

- 本文是后续实现级技术设计，不代表当前已有代码结构。
- 初始实现建议采用模块化单体或清晰边界的服务化架构，后续按流量和组织边界演进。
- 所有接口默认通过 HTTPS 暴露，内部服务调用必须携带 trace_id 和服务身份。
- 医疗健康数据属于敏感数据，认证授权、敏感数据加密、最小权限、审计、日志脱敏、备份恢复必须作为基础能力。
- 数据库事务优先保护号源锁定、病历归档、处方审核和审计写入的一致性。

## 2. 总体架构
| 组件 | 职责 | 调用关系 |
|------|------|----------|
| Web 前端 | 提供患者端、医生工作台、运营后台和系统管理后台 | 调用后端 API；接收通知状态；上传附件到受控入口 |
| 后端 API | 暴露 REST API，执行认证、授权、业务编排和错误处理 | 访问数据库、缓存、对象存储、消息队列、通知服务 |
| 关系型数据库 | 存储用户、患者、医生、预约、问诊、病历、处方、随访、通知、审计等核心数据 | 由后端 API 通过事务访问 |
| 缓存 | 存储会话、验证码、短期号源锁、热点字典和限流计数 | 后端 API 读写；过期策略保护一致性 |
| 对象存储 | 存储问诊附件、病历附件、资质材料等非结构化文件 | 后端 API 生成受控上传和下载地址 |
| 消息队列 | 解耦通知发送、审计异步扩展、随访定时任务和风险告警 | 后端 API 发布事件，后台消费者处理 |
| 通知服务 | 发送站内信、短信、邮件或第三方推送 | 消费通知事件并更新发送状态 |
| 可观测性平台 | 收集日志、指标、链路和告警 | 后端、消费者和基础设施上报 |

推荐逻辑链路：

1. 前端携带访问令牌请求后端 API。
2. 后端 API 完成认证、角色和资源归属校验。
3. 业务模块在事务内更新数据库，并在必要时写入 audit_logs。
4. 后端 API 发布通知、随访或告警事件到消息队列。
5. 消费者调用通知服务或执行异步任务，并将结果回写数据库。

## 3. 服务与模块划分
| 技术模块 | 对应业务模块 | 主要职责 |
|----------|--------------|----------|
| auth-service | 身份认证 | 注册、登录、会话、密码、验证码、多因素认证、令牌刷新 |
| profile-service | 患者健康档案 | 患者资料、健康档案、家庭成员授权、档案修订记录 |
| doctor-service | 后台运营、预约问诊 | 医生资料、资质审核、科室、排班和号源 |
| appointment-service | 预约问诊 | 号源查询、预约创建、取消、改期、候诊状态 |
| consultation-service | 预约问诊、电子病历 | 问诊会话、消息摘要、附件引用、问诊完成 |
| record-service | 电子病历 | 病历草稿、签名、归档、修订和只读查看 |
| prescription-service | 处方与医嘱 | 处方草稿、禁忌校验、提交审核、审核结论、患者查看 |
| followup-service | 随访计划 | 计划创建、调度、反馈、逾期处理、计划关闭 |
| notification-service | 通知中心 | 通知模板、站内信、短信、邮件、推送、发送结果 |
| admin-service | 后台运营 | 资质、排班、订单、投诉、公告和业务配置管理 |
| audit-service | 审计合规 | 审计日志、敏感访问记录、审计查询、导出审批和风险告警 |

模块可以在初期部署为一个后端应用内的独立包，数据库表和接口契约保持服务化边界，避免后续拆分时重写核心模型。

## 4. 数据模型与存储设计
### 4.1 关系型数据库表
| 表名 | 用途 | 主键 | 关键列 | 索引 | 敏感字段 | 留存策略 |
|------|------|------|--------|------|----------|----------|
| users | 登录主体和通用账号状态 | id | phone、email、password_hash、role、status、mfa_enabled、last_login_at | uk_phone、uk_email、idx_role_status | phone、email、password_hash | 账号注销后按合规要求匿名化或保留审计引用 |
| patients | 患者身份资料 | id | user_id、name、gender、birth_date、id_card_hash、id_verified、emergency_contact | uk_user_id、idx_id_verified | name、birth_date、id_card_hash、emergency_contact | 诊疗留存期内保留，超期按审批匿名化 |
| doctors | 医生资料和资质 | id | user_id、name、department_id、title、license_no、verification_status | uk_user_id、idx_department、idx_verification_status | name、license_no | 执业记录按机构要求保留 |
| appointments | 预约记录 | id | patient_id、doctor_id、slot_start、slot_end、type、status、cancel_reason | idx_patient_time、idx_doctor_time、uk_doctor_slot | cancel_reason | 作为诊疗链路记录保留 |
| consultations | 问诊会话 | id | appointment_id、patient_id、doctor_id、started_at、ended_at、status、summary | uk_appointment_id、idx_patient、idx_doctor_status | summary | 与病历关联留存 |
| medical_records | 电子病历 | id | consultation_id、patient_id、doctor_id、diagnosis、treatment_advice、signed_at、archived_at、version | uk_consultation_id_version、idx_patient_archived | diagnosis、treatment_advice | 按医疗文书监管周期保留 |
| prescriptions | 处方 | id | consultation_id、patient_id、doctor_id、reviewer_id、status、items_json、review_comment、approved_at | idx_patient、idx_doctor_status、idx_status_created | items_json、review_comment | 按处方监管周期保留 |
| follow_up_plans | 随访计划 | id | patient_id、doctor_id、consultation_id、schedule_rule、next_run_at、status、last_run_at | idx_next_run_status、idx_patient | schedule_rule | 计划结束后按诊疗记录要求保留 |
| notifications | 通知记录 | id | recipient_user_id、channel、template_code、payload_json、status、sent_at、read_at | idx_recipient_status、idx_status_created | payload_json | 保留摘要，敏感 payload 过期清理 |
| audit_logs | 审计日志 | id | actor_user_id、action、resource_type、resource_id、trace_id、ip_hash、user_agent_hash、created_at | idx_actor_time、idx_resource、idx_trace_id、idx_action_time | ip_hash、user_agent_hash、resource_id | 不可随意删除，按审计周期封存 |

### 4.2 辅助存储
| 存储 | 数据 | 设计要求 |
|------|------|----------|
| 缓存 | 会话、验证码、短期号源锁、限流计数、科室字典 | 设置短 TTL；号源锁必须有数据库唯一约束兜底 |
| 对象存储 | 问诊附件、病历附件、医生资质材料 | 文件路径不包含患者姓名等敏感信息；下载地址短期有效；访问写审计 |
| 搜索索引 | 医生检索、运营后台查询、审计检索 | 索引字段脱敏；审计源数据仍以数据库为准 |
| 备份存储 | 数据库快照、对象存储备份 | 加密保存，定期恢复演练，访问需审批 |

## 5. API 设计
统一约定：

- 请求头：`Authorization: Bearer <token>`、`X-Trace-Id`。
- 响应格式：成功返回业务对象；失败返回统一错误结构。
- 权限要求中的“本人”表示患者本人或被授权家庭成员，“诊疗关系”表示医生与患者存在已确认预约或问诊记录。

### 5.1 认证
| 方法 | URL | 用途 | 主要请求字段 | 主要响应字段 | 权限 |
|------|-----|------|--------------|--------------|------|
| POST | `/api/v1/auth/register` | 注册账号 | phone、email、password、role、verification_code | user_id、role、status | 匿名 |
| POST | `/api/v1/auth/login` | 登录 | account、password、mfa_code | access_token、refresh_token、expires_in、user | 匿名 |
| POST | `/api/v1/auth/logout` | 退出登录 | refresh_token | success | 已登录 |
| POST | `/api/v1/auth/refresh` | 刷新令牌 | refresh_token | access_token、expires_in | 已登录 |

### 5.2 患者与健康档案
| 方法 | URL | 用途 | 主要请求字段 | 主要响应字段 | 权限 |
|------|-----|------|--------------|--------------|------|
| GET | `/api/v1/patients/me` | 获取本人患者资料 | 无 | patient、health_profile_summary | 患者本人 |
| PATCH | `/api/v1/patients/me` | 更新患者资料 | name、gender、birth_date、emergency_contact | patient | 患者本人 |
| GET | `/api/v1/patients/{patient_id}/health-profile` | 获取健康档案 | patient_id | allergies、medical_history、medication_history、vitals_summary | 本人或有诊疗关系医生 |
| PUT | `/api/v1/patients/{patient_id}/health-profile` | 更新健康档案 | allergies、medical_history、medication_history、vitals | health_profile | 患者本人 |

### 5.3 医生、排班与预约
| 方法 | URL | 用途 | 主要请求字段 | 主要响应字段 | 权限 |
|------|-----|------|--------------|--------------|------|
| GET | `/api/v1/doctors` | 查询医生列表 | department_id、keyword、date | doctors、available_slots | 已登录 |
| GET | `/api/v1/doctors/{doctor_id}/slots` | 查询号源 | date、type | slots | 已登录 |
| POST | `/api/v1/appointments` | 创建预约 | doctor_id、slot_start、slot_end、type、patient_note | appointment_id、status | 患者本人 |
| PATCH | `/api/v1/appointments/{appointment_id}/cancel` | 取消预约 | reason | appointment_id、status | 患者本人或运营管理员 |
| GET | `/api/v1/doctors/me/appointments` | 医生查看预约队列 | date、status | appointments | 医生本人 |

### 5.4 问诊、病历与处方
| 方法 | URL | 用途 | 主要请求字段 | 主要响应字段 | 权限 |
|------|-----|------|--------------|--------------|------|
| POST | `/api/v1/consultations` | 创建或进入问诊 | appointment_id | consultation_id、status | 患者本人或接诊医生 |
| PATCH | `/api/v1/consultations/{consultation_id}/complete` | 完成问诊 | summary | consultation_id、status | 接诊医生 |
| POST | `/api/v1/medical-records` | 创建病历草稿 | consultation_id、diagnosis、treatment_advice、attachments | record_id、status | 接诊医生 |
| PATCH | `/api/v1/medical-records/{record_id}/sign` | 签名归档病历 | signature_token | record_id、status、archived_at | 接诊医生 |
| GET | `/api/v1/medical-records/{record_id}` | 查看病历 | record_id | medical_record | 患者本人或接诊医生 |
| POST | `/api/v1/prescriptions` | 创建处方草稿 | consultation_id、items、advice | prescription_id、status、warnings | 接诊医生 |
| PATCH | `/api/v1/prescriptions/{prescription_id}/submit` | 提交处方审核 | 无 | prescription_id、status | 接诊医生 |
| PATCH | `/api/v1/prescriptions/{prescription_id}/review` | 审核处方 | decision、comment | prescription_id、status、approved_at | 审核人员 |
| GET | `/api/v1/prescriptions/{prescription_id}` | 查看处方 | prescription_id | prescription | 患者本人、接诊医生或审核人员 |

### 5.5 随访、通知、管理与审计
| 方法 | URL | 用途 | 主要请求字段 | 主要响应字段 | 权限 |
|------|-----|------|--------------|--------------|------|
| POST | `/api/v1/follow-up-plans` | 创建随访计划 | patient_id、consultation_id、schedule_rule、content | plan_id、status、next_run_at | 接诊医生 |
| PATCH | `/api/v1/follow-up-plans/{plan_id}` | 更新随访计划 | schedule_rule、status、content | plan | 接诊医生 |
| POST | `/api/v1/follow-up-plans/{plan_id}/feedback` | 提交随访反馈 | answers、vitals | feedback_id、submitted_at | 患者本人 |
| GET | `/api/v1/notifications` | 查询通知 | status、page、page_size | notifications | 已登录本人 |
| PATCH | `/api/v1/notifications/{notification_id}/read` | 标记已读 | 无 | notification_id、status | 通知接收人 |
| PATCH | `/api/v1/admin/doctors/{doctor_id}/verification` | 审核医生资质 | decision、comment | doctor_id、verification_status | 运营管理员 |
| GET | `/api/v1/admin/audit-logs` | 查询审计日志 | actor_user_id、resource_type、resource_id、time_range | audit_logs、page | 系统管理员 |

通用错误码：

- `AUTH_UNAUTHORIZED`：未登录或令牌无效。
- `AUTH_FORBIDDEN`：角色或资源权限不足。
- `VALIDATION_FAILED`：请求字段校验失败。
- `APPOINTMENT_SLOT_UNAVAILABLE`：预约时段不可用。
- `CONSULTATION_NOT_READY`：问诊状态不允许当前操作。
- `RECORD_ALREADY_ARCHIVED`：病历已归档，不能直接修改。
- `PRESCRIPTION_REVIEW_REQUIRED`：处方需要审核后才能对患者生效。
- `RESOURCE_NOT_FOUND`：资源不存在或对当前用户不可见。
- `RATE_LIMITED`：请求过于频繁。

## 6. 核心数据流
### 6.1 注册登录数据流
1. 前端提交注册或登录请求。
2. auth-service 校验验证码、密码和多因素认证。
3. users 写入或更新登录时间。
4. 缓存写入会话和刷新令牌状态。
5. audit-service 记录登录成功、失败或账号锁定事件。

### 6.2 预约数据流
1. 患者查询医生号源，appointment-service 读取 doctors、排班和缓存号源状态。
2. 患者提交预约时，系统创建短期号源锁。
3. 数据库事务检查 `uk_doctor_slot`，写入 appointments。
4. 发布预约成功通知事件。
5. notifications 写入通知记录并由通知服务发送。

### 6.3 问诊与病历数据流
1. 到达预约时间后，consultation-service 基于 appointment 创建 consultations。
2. 医生读取患者健康档案，profile-service 写敏感访问审计。
3. 医生完成问诊摘要后，record-service 创建 medical_records 草稿。
4. 医生签名后，病历状态变为 archived，写入审计日志。
5. 患者查看病历时再次记录敏感资源访问。

### 6.4 处方审核数据流
1. 医生创建 prescriptions 草稿并提交。
2. prescription-service 读取患者过敏史和用药史执行规则校验。
3. 审核人员审核处方，系统更新 status、reviewer_id、approved_at。
4. 审核结论写入 audit_logs。
5. 审核通过后发布患者通知。

### 6.5 随访提醒数据流
1. 医生创建 follow_up_plans 并设置 schedule_rule。
2. 定时任务扫描 `next_run_at <= now` 且 active 的计划。
3. 系统生成 notifications，并更新 last_run_at 和 next_run_at。
4. 患者提交反馈后写入随访反馈记录或扩展表。
5. 异常反馈进入医生工作台并触发通知。

## 7. 安全与隐私保护
- 认证授权：采用短期访问令牌和可撤销刷新令牌；后端对每个接口执行角色、资源归属和诊疗关系校验。
- 敏感数据加密：传输使用 TLS；password_hash 使用强哈希；身份证件、诊断、处方明细、附件元数据等敏感字段采用列级加密或应用层加密。
- 最小权限：运营后台按岗位拆分权限；医生只能访问接诊相关患者；系统管理员访问诊疗数据需二次确认和审计理由。
- 审计：敏感资源读写、数据导出、病历归档、处方审核、权限变更、管理员登录和失败越权尝试必须写入 audit_logs。
- 日志脱敏：应用日志只记录 trace_id、资源类型和摘要状态；手机号、证件号、诊断详情、处方明细、访问令牌和附件地址禁止进入普通日志。
- 备份恢复：数据库和对象存储备份加密保存；至少定期执行恢复演练；恢复操作需审批并写审计。
- 风险控制：对登录、验证码、预约提交、导出和审计查询设置限流；检测异常批量访问。
- 密钥管理：加密密钥和第三方通知凭据放入密钥管理系统，禁止写入代码仓库。

## 8. 错误处理与审计
统一错误响应：

```json
{
  "code": "AUTH_FORBIDDEN",
  "message": "Permission denied",
  "trace_id": "01JTRACEIDEXAMPLE",
  "details": {
    "field": "resource_id"
  }
}
```

错误处理规则：

- `code` 是稳定错误码，可被前端和监控使用。
- `message` 是可展示摘要，不包含诊断、处方、证件、令牌等敏感信息。
- `trace_id` 必须贯穿入口请求、服务调用、日志和审计。
- `details` 仅用于字段级错误或低敏调试上下文，生产环境自动过滤敏感字段。
- 认证失败返回 401，授权失败返回 403，资源不存在或不可见返回 404，状态冲突返回 409，限流返回 429。

审计事件字段：

| 字段 | 说明 |
|------|------|
| actor_user_id | 操作者用户 ID，系统任务使用系统账号 |
| action | 操作类型，例如 READ_MEDICAL_RECORD、SIGN_RECORD、REVIEW_PRESCRIPTION |
| resource_type | 资源类型，例如 patient、medical_record、prescription |
| resource_id | 资源 ID，可按安全要求哈希或加密 |
| trace_id | 请求追踪编号 |
| ip_hash | 来源 IP 哈希 |
| user_agent_hash | 设备信息哈希 |
| result | success、failure、denied |
| created_at | 事件时间 |

## 9. 测试策略
| 测试类型 | 覆盖范围 | 验收重点 |
|----------|----------|----------|
| 单元测试 | 权限判断、状态机、处方规则、错误码映射、脱敏工具 | 边界条件和异常分支完整 |
| 接口测试 | 认证、患者、医生、预约、问诊、病历、处方、随访、通知、审计 API | 请求字段、响应字段、权限和错误码符合契约 |
| 集成测试 | 数据库事务、缓存号源锁、消息队列、通知服务、对象存储 | 失败重试、一致性和幂等性 |
| 端到端测试 | 注册登录、预约、问诊、病历归档、处方审核、随访提醒 | 核心用户旅程可完成 |
| 安全测试 | 越权访问、令牌失效、限流、日志脱敏、敏感文件访问 | 不泄露患者隐私，审计记录完整 |
| 性能测试 | 号源查询、预约提交、医生队列、审计查询 | 高峰场景下响应时间和错误率达标 |
| 数据迁移验证 | 表结构迁移、索引创建、字段加密、回滚脚本 | 迁移可重复、可回滚、数据不丢失 |

测试数据必须使用脱敏或合成数据，禁止导入真实患者隐私数据到非生产环境。

## 10. 部署与运维
- 环境划分：至少区分 local、test、staging、production；生产数据不得回流到低环境，除非完成脱敏和审批。
- 配置管理：数据库连接、缓存地址、对象存储凭据、通知密钥、加密密钥和开关配置通过环境变量或配置中心注入。
- 迁移发布：数据库迁移随版本发布执行，先执行兼容性迁移，再发布应用，最后清理废弃字段。
- 回滚：应用版本支持快速回滚；数据库破坏性变更必须有回滚脚本或双写过渡方案。
- 健康检查：提供 `/health/live` 和 `/health/ready`，分别检查进程存活和依赖可用性。
- 任务调度：随访提醒、通知重试、审计封存和备份检查作为独立任务运行，具备幂等锁。
- 备份恢复：数据库按恢复点目标执行备份，对象存储启用版本化或生命周期策略，定期演练恢复。
- 权限运维：生产后台账号启用多因素认证，权限申请、审批、使用和回收全程留痕。

## 11. 可观测性
| 类别 | 指标或日志 | 用途 |
|------|------------|------|
| 链路追踪 | trace_id、span、接口耗时、下游调用耗时 | 定位预约、问诊、处方等跨模块问题 |
| 业务指标 | 预约成功率、号源冲突率、问诊完成率、病历归档延迟、处方驳回率、通知送达率 | 衡量核心流程健康度 |
| 系统指标 | CPU、内存、数据库连接、缓存命中率、队列堆积、错误率 | 运维容量和故障定位 |
| 安全指标 | 登录失败次数、越权尝试、批量查询、导出次数、管理员高危操作 | 风险告警和审计复盘 |
| 日志 | 结构化应用日志、错误日志、审计日志 | 应用日志脱敏，审计日志独立留存 |

告警建议：

- 预约创建错误率或号源冲突率异常升高。
- 通知队列堆积超过阈值。
- 病历归档或处方审核接口持续失败。
- 单用户或单管理员短时间大量访问敏感资源。
- 数据库备份失败或恢复演练失败。

## 12. 风险与演进计划
| 风险 | 影响 | 应对 |
|------|------|------|
| 医疗监管规则未确认 | 影响病历、处方、留存和审核设计 | 在需求阶段确认目标辖区和合规顾问意见 |
| 线上处方规则复杂 | 可能导致处方审核逻辑频繁变化 | 将处方规则模块化，并保留人工审核流程 |
| 号源并发竞争 | 可能造成重复预约 | 缓存锁加数据库唯一约束，接口幂等 |
| 敏感数据泄露 | 造成合规和用户信任风险 | 强制加密、脱敏、最小权限、审计和告警 |
| 通知依赖不稳定 | 影响预约和随访提醒 | 消息队列、重试、降级和站内信兜底 |
| 审计查询压力大 | 影响主库性能 | 审计数据分区、归档和只读检索副本 |

演进计划：

1. 第一阶段实现模块化单体、核心表结构、认证、患者档案、预约、问诊、病历、处方、通知和审计基础能力。
2. 第二阶段增强视频问诊、处方规则引擎、随访反馈表单、运营指标和风险告警。
3. 第三阶段按负载拆分通知、审计、搜索和附件处理服务，引入更细粒度的数据治理能力。
4. 第四阶段按确认后的监管和业务模式接入医保、支付、药房、物流或外部电子病历系统。
