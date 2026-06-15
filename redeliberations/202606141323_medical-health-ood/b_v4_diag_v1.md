# OOD 设计质量审查报告（第 4 轮）

## 问题 1：多处已进入接口和流程的核心对象缺少落表设计，字段级 ER 仍不能直接指导编码

- 问题描述：设计在领域抽象、接口和流程中使用了 `TreatmentExecutionTask`、`TreatmentExecutionRecord`、`MedicalRecordDraft`、`CaseArchiveSupplement`、`KnowledgeEntry`、`SettlementRecord`，并且发票详情接口还要求返回补打历史，药房退药接口返回 `returnRecordId`，但“核心表字段与关系设计”未给出这些对象对应表、关键字段、约束和关系。下游按该文档实现 JPA/ER 时，会出现接口需要持久化的数据没有表承载的问题，尤其是处置执行闭环、AI 病历草稿、病案补充、知识库维护、日结和退药记录无法直接编码。
- 所在位置：`a_v4_design_v1.md` 第 98 行、第 120 行、第 128 行、第 132 行、第 136 行定义相关对象；第 264-270 行、第 304 行、第 312 行、第 352-364 行、第 332-334 行定义相关接口；第 421-453 行字段表未覆盖这些对象。
- 严重程度：严重
- 改进建议：在字段表中补充 `treatment_execution_tasks`、`treatment_execution_records`、`medical_record_drafts`、`case_archive_supplements`、`knowledge_entries`、`settlement_records`、`pharmacy_return_records` 或等价表，以及发票补打历史表或 JSON 字段规则。每张表应明确主键、外键、状态枚举、唯一约束、索引、历史快照和与现有接口字段的映射；如果某些对象仅作为读模型不落表，也需要逐项说明其数据来源和生成规则。

## 问题 2：退款 / 退费能力在流程上被反复引用，但缺少统一接口和数据模型，无法支撑检查、检验、处置、处方和退药闭环

- 问题描述：设计将退费列为收费支付模块职责，并在处置撤回、已支付未执行退费、退药退款、病案归档阻塞项中多次使用退款状态；但接口层只提供费用列表和支付接口，未提供通用退款申请、退款确认、退款查询或收费员处理接口。药房退药接口返回 `refundRecordId`，但实体和字段表中没有 `RefundRecord` 或等价退款流水；`PaymentRecord` 仅有 `refundAmount`，不足以表达退款申请、审核、成功、失败、部分退款、退款幂等、退款与退药或退费原因的关联。下游实现会在“已支付未执行退费”“处方退药触发退款”“待退款阻止归档”等场景缺少状态真相和 API 入口。
- 所在位置：`a_v4_design_v1.md` 第 48 行、第 116 行、第 156 行、第 192 行声明退费能力；第 238-240 行仅有费用列表和支付接口；第 270 行处置退费入口只覆盖处置；第 304 行退药返回 `refundRecordId`；第 360 行、第 467 行、第 473-475 行依赖退款状态；第 447 行字段表仅设计 `payment_records`。
- 严重程度：严重
- 改进建议：补充统一退款模型和接口，例如 `RefundRecord`、`RefundStatus`、`POST /api/payment/refund/request`、`POST /api/payment/refund/confirm`、`GET /api/payment/refunds`，并明确业务类型覆盖挂号、检查、检验、处置、处方和退药；定义部分退款是否支持、退款幂等号、退款失败处理、与 `PaymentRecord`、`InvoiceRecord`、`DispenseRecord`、各类订单状态的联动，以及病案归档如何判断“无待处理退款”。

## 问题 3：医生个人处方模板维护缺少医生端写接口，无法满足坐诊管理中的模板维护和复用场景

- 问题描述：需求要求处方药模板可由医生端维护个人模板，也可由管理端维护公共模板；设计也在路由中设置了 `/doctor/templates`，并在模板实体中保留 `scope=PERSONAL` 和 `ownerDoctorId`。但接口契约中医生端只有 `GET /api/prescription/templates` 查询接口，没有新增、编辑、停用、从处方保存为个人模板等医生端写接口；管理端接口又描述为维护公共和科室模板。结果是个人模板只能在数据模型中存在，缺少业务入口，医生端页面无法直接实现。
- 所在位置：`a_v4_design_v1.md` 第 40 行、第 110 行、第 274 行、第 332 行、第 390 行、第 400 行、第 443-444 行。
- 严重程度：一般
- 改进建议：补充医生端个人模板接口，例如 `POST /api/prescription/templates/personal`、`PUT /api/prescription/templates/personal/{id}`、`PATCH /api/prescription/templates/personal/{id}/enabled`、`POST /api/prescription/templates/from-prescription`，并明确医生只能维护本人模板，公共 / 科室模板由管理员维护，模板明细引用药品启停校验、历史处方引用保护和模板套用时的快照规则。

## 问题 4：候诊票字段设计存在约束矛盾，数据库唯一约束无法按表定义实现

- 问题描述：字段表中 `queue_tickets` 的唯一约束写为 `queueDate+doctorId+queueNo`，但该表关键字段没有 `doctorId`。如果依赖 `registrationId` 关联查询医生，数据库层无法直接建立该唯一约束；如果不建立医生维度约束，同一天不同医生队列的序号规则又无法被表结构保证。该矛盾会影响候诊叫号并发控制和 JPA 实体设计。
- 所在位置：`a_v4_design_v1.md` 第 431 行；并发控制提到队列叫号见第 489 行。
- 严重程度：一般
- 改进建议：在 `queue_tickets` 中增加 `doctorId` 和必要的 `departmentId` 快照字段，并建立 `queueDate + doctorId + queueNo` 唯一约束；或将唯一约束改为可实际落库的 `registrationId` 唯一与业务生成规则组合，同时说明同医生队列序号如何通过应用服务和数据库约束防并发重复。

## 问题 5：质量反馈接口存在权限表述和路径边界不一致，医生/患者查询入口无法直接实现

- 问题描述：质量反馈接口中 `GET /api/admin/quality/feedbacks` 被定义为管理员接口，但同一条描述又说医生只能通过医生端查询本人相关反馈、患者只能查本人提交反馈。当前没有医生端或患者端质量反馈查询接口，也没有在前端路由中体现患者评价入口。若按路径和角色严格实现，非管理员无法查询反馈；若放宽 `/api/admin` 给医生和患者访问，又会破坏前端路由和后端授权语义。
- 所在位置：`a_v4_design_v1.md` 第 338-348 行质量反馈接口；第 390 行前端路由只有 `/admin/quality`，无患者评价或医生反馈查询路由；第 400 行页面到接口映射未覆盖质量反馈页面。
- 严重程度：一般
- 改进建议：拆分接口边界：管理员统计和全量列表保留 `/api/admin/quality/*`；患者新增 `/api/patient/quality/feedbacks` 查询和评价入口；医生或医技端新增 `/api/quality/my-ai-adoptions` 或类似接口查询本人相关 AI 采纳记录。前端路由和页面映射同步补充患者评价入口、医生 AI 反馈入口和管理员统计入口。

