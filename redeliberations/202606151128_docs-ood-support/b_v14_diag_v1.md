# OOD 设计质量审查报告（第 14 轮）

## 问题 1：处方未支付撤回仍采用异步取消收费单，存在处方已撤回但收费单未取消的状态不一致

- 问题描述：文档已将“未支付退号”修正为先同步取消收费单、成功后再提交业务取消，以避免跨服务双路径和短暂不一致；但处方未支付撤回仍设计为 `prescription-service` 先发布 `PrescriptionWithdrawnEvent`，再由 `billing-service` 异步取消未支付收费单。API 响应直接返回 `status=WITHDRAWN`，但收费单取消可能失败、延迟或进入死信；同时正文提到 `WITHDRAW_FAILED_NEED_REFUND`，该状态没有进入 `Prescription` 状态枚举、API 响应或归档映射。这样实现者无法判断撤回事务应在何时真正闭合，也可能出现患者端仍看到待缴费账单、处方侧却已终态撤回的矛盾。
- 所在位置：`a_v14_copy_from_v13.md` 的“处方 Saga”；“处方、模板、AI 审核、收费与药房”；`POST /api/prescriptions/{id}/withdraw`；`Prescription` 状态机；`PrescriptionWithdrawnEvent` 与 `ChargeBillCancelledEvent` 关键事件表。
- 严重程度：严重
- 改进建议：参照未支付退号的处理方式，为处方未支付撤回固定唯一默认路径。建议 `prescription-service` 在未支付且存在 `ChargeBill` 时先同步调用 `billing-service` 取消未支付收费单，成功后再提交处方撤回并发布 `PrescriptionWithdrawnEvent`；失败时处方保持原可处理状态并返回可重试动作。若坚持异步事件路径，则必须补齐 `WITHDRAW_CANCEL_PENDING`、`WITHDRAW_FAILED_NEED_RETRY` 等状态、查询字段、补偿重试接口、归档 blocking 规则和账单取消失败时的恢复策略。

## 问题 2：认证接口契约不足，前端鉴权状态机依赖的刷新、角色切换和退出接口缺失

- 问题描述：文档定义了 JWT、refresh token、`permissionsVersion`、角色切换、旧 token 拒绝、Axios 单飞刷新和路由守卫策略，但最小 API 契约只列出登录和角色权限修改接口。缺少刷新 token、切换 activeRole、登出/撤销 refresh token、获取当前账号/菜单权限等核心接口，导致 `authStore`、Axios 拦截器和多角色账号流程无法直接编码。尤其是文档要求收到 `TOKEN_EXPIRED`、`PERMISSION_VERSION_EXPIRED` 时刷新 token 或权限，但没有对应端点、请求响应 DTO、错误码和旧 token 失效规则。
- 所在位置：`a_v14_copy_from_v13.md` 的“认证授权与文档”；“通用契约”中的鉴权错误优先级和 Axios 拦截器状态机；“身份、患者与预问诊 API”中 `POST /api/auth/login` 附近。
- 严重程度：严重
- 改进建议：补齐 `auth-service` 最小认证 API 组，例如 `POST /api/auth/refresh`、`POST /api/auth/switch-role`、`POST /api/auth/logout`、`GET /api/auth/me`、`GET /api/auth/permissions` 或菜单权限接口。每个接口应明确调用角色、请求字段、响应中的 token/角色/权限版本、幂等或审计要求、旧 token 处理、refresh token 失效策略和关键错误码。

## 问题 3：`/api/ops/events/...` 运维接口没有纳入网关路由，归档死信检查和联调运维入口不闭合

- 问题描述：文档新增了运维与事件可靠性 API，并且病案归档资料来源策略要求通过 `GET /api/ops/events/dead-letters?visitCaseId=...` 判断当前就诊相关死信。但网关 routes 只列出了业务服务、AI 和通知相关路径，没有 `/api/ops/**` 路由，也没有说明该聚合入口由哪个服务承载、如何按 `sourceService` 或 `consumerService` 分发到各服务的 Outbox/Inbox 表。这样实现时管理端和 `medical-record-service` 无法稳定访问统一运维 API。
- 所在位置：`a_v14_copy_from_v13.md` 的“运维与事件可靠性 API”；“病案归档资料来源策略”中 Outbox/Inbox 行；“网关 routes 与 Feign 配置”。
- 严重程度：一般
- 改进建议：明确 `/api/ops/**` 的实际归属和网关路由。可选方案包括新增 `ops-service` 聚合各服务事件表，或由 `api-gateway` 按查询参数转发到对应服务的 `/internal/ops/events/...`，或要求每个服务暴露服务内运维端点并在管理端显式选择服务。无论采用哪种方式，都应补充 route、鉴权 scope、跨服务聚合超时、部分服务不可用时的响应语义，以及病案归档调用该接口时的失败降级规则。

## 问题 4：流式会话访问授权在部分查询接口的请求契约中没有同步体现

- 问题描述：正文明确 `streamAccessToken` 不仅用于 SSE 读取，还用于片段补拉、状态查询和最终结果读取的所有权校验；但 API 表中只有 `GET /api/ai/stream-sessions/{id}/events` 明确列出 `streamAccessToken` query 或 Authorization header。`GET /api/ai/stream-sessions/{id}`、`GET /api/ai/stream-sessions/{id}/fragments` 和 `GET /api/ai/stream-sessions/{id}/final-result` 的请求字段没有列出该 token，也没有说明普通 JWT 与 stream token 同时存在时的优先级、过期后的恢复方式。前端断线恢复和页面刷新场景会因此出现实现歧义。
- 所在位置：`a_v14_copy_from_v13.md` 的 `AiStreamSession` 核心抽象；“AI 流式响应”；“AI 流式、Prompt 与 RAG API”中的流式状态、片段补拉和 final 查询接口。
- 严重程度：一般
- 改进建议：在所有流式读取类接口的请求字段中统一加入 `streamAccessToken` 携带方式，并明确是否允许普通业务 JWT 替代、二者同时存在时以哪个为准、token 过期时前端应重新获取业务详情还是重新创建流式会话。建议将 SSE、fragments、status、final-result 的鉴权规则合并成一张小表，避免各接口自行解释。
