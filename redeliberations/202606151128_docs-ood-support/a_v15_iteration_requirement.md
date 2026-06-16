根据以下审查结果，迭代上一轮的产出，形成新版的文件，从而更好地满足用户需求。

## 当前审查结果

上一轮组件B诊断报告经质询确认，质询结果为 LOCATED。以下问题均应作为可信反馈处理。

1. **处方未支付撤回仍采用异步取消收费单，存在处方已撤回但收费单未取消的状态不一致**
   - 所在位置：上一轮产出的“处方 Saga”；“处方、模板、AI 审核、收费与药房”；`POST /api/prescriptions/{id}/withdraw`；`Prescription` 状态机；`PrescriptionWithdrawnEvent` 与 `ChargeBillCancelledEvent` 关键事件表。
   - 严重程度：严重
   - 改进建议：参照未支付退号的处理方式，为处方未支付撤回固定唯一默认路径。建议 `prescription-service` 在未支付且存在 `ChargeBill` 时先同步调用 `billing-service` 取消未支付收费单，成功后再提交处方撤回并发布 `PrescriptionWithdrawnEvent`；失败时处方保持原可处理状态并返回可重试动作。若坚持异步事件路径，则必须补齐 `WITHDRAW_CANCEL_PENDING`、`WITHDRAW_FAILED_NEED_RETRY` 等状态、查询字段、补偿重试接口、归档 blocking 规则和账单取消失败时的恢复策略。优先采用同步取消未支付收费单后再撤回处方的唯一默认路径，避免继续保留双路径。

2. **认证接口契约不足，前端鉴权状态机依赖的刷新、角色切换和退出接口缺失**
   - 所在位置：上一轮产出的“认证授权与文档”；“通用契约”中的鉴权错误优先级和 Axios 拦截器状态机；“身份、患者与预问诊 API”中 `POST /api/auth/login` 附近。
   - 严重程度：严重
   - 改进建议：补齐 `auth-service` 最小认证 API 组，例如 `POST /api/auth/refresh`、`POST /api/auth/switch-role`、`POST /api/auth/logout`、`GET /api/auth/me`、`GET /api/auth/permissions` 或菜单权限接口。每个接口应明确调用角色、请求字段、响应中的 token/角色/权限版本、幂等或审计要求、旧 token 处理、refresh token 失效策略和关键错误码。同步校正 `authStore`、Axios 单飞刷新、路由守卫、多角色账号和 `permissionsVersion` 过期处理所依赖的接口契约。

3. **`/api/ops/events/...` 运维接口没有纳入网关路由，归档死信检查和联调运维入口不闭合**
   - 所在位置：上一轮产出的“运维与事件可靠性 API”；“病案归档资料来源策略”中 Outbox/Inbox 行；“网关 routes 与 Feign 配置”。
   - 严重程度：一般
   - 改进建议：明确 `/api/ops/**` 的实际归属和网关路由。可选方案包括新增 `ops-service` 聚合各服务事件表，或由 `api-gateway` 按查询参数转发到对应服务的 `/internal/ops/events/...`，或要求每个服务暴露服务内运维端点并在管理端显式选择服务。无论采用哪种方式，都应补充 route、鉴权 scope、跨服务聚合超时、部分服务不可用时的响应语义，以及病案归档调用该接口时的失败降级规则。需要让管理端、联调人员和 `medical-record-service` 都能稳定理解统一运维入口如何访问。

4. **流式会话访问授权在部分查询接口的请求契约中没有同步体现**
   - 所在位置：上一轮产出的 `AiStreamSession` 核心抽象；“AI 流式响应”；“AI 流式、Prompt 与 RAG API”中的流式状态、片段补拉和 final 查询接口。
   - 严重程度：一般
   - 改进建议：在所有流式读取类接口的请求字段中统一加入 `streamAccessToken` 携带方式，并明确是否允许普通业务 JWT 替代、二者同时存在时以哪个为准、token 过期时前端应重新获取业务详情还是重新创建流式会话。建议将 SSE、fragments、status、final-result 的鉴权规则合并成一张小表，避免各接口自行解释。

## 历史迭代回顾

- 已解决的问题：早期关于 Spring AI 替换旧 HTTP Client、WebSocket 通知、AI 排班、影像 AI 分析、Prompt/RAG、微服务拆分、基础资料、收费发票日结、医技/处置/退款/病案归档/影像附件/查询矩阵等大范围缺口，当前反馈未再作为主问题提出，说明主体能力已基本补齐。本轮不要大面积重写这些已稳定章节，只需避免本轮修改引入新的事件、状态或接口不一致。
- 已解决的问题：第 13 轮指出的未支付退号双路径问题，在第 14 轮反馈中被认为已按同步取消收费单再业务取消的方向修正。处方未支付撤回应复用该已确认模式，而不是重新引入异步取消收费单的默认路径。
- 持续存在的问题：跨服务事件、状态机、API 副作用和归档映射的一致性是多轮反复问题。本轮处理处方撤回、`/api/ops/**` 和流式鉴权时，必须同时更新行为契约、API 表、状态枚举/状态机、关键事件表、网关路由、归档资料来源或边界映射，不能只改单个章节。
- 持续存在的问题：前端可编码契约缺口在多轮中反复出现。本轮认证接口和流式读取接口必须给出最小可编码 DTO、关键错误码、状态/权限处理和前端 store/interceptor 依赖关系，避免只列端点名称。
- 持续存在的问题：服务入口和网关路由闭环曾在 SSE、Knife4j、Feign、运维 API 等场景多次出现。本轮 `/api/ops/**` 必须明确由哪个服务承载、网关如何路由、权限如何校验、部分失败如何返回。
- 新发现的问题：处方未支付撤回目前仍延续异步事件取消收费单路径，与已修正的未支付退号同步取消路径不一致，是本轮最重要的状态一致性问题。
- 新发现的问题：认证 API 组不足，无法支撑文档已描述的 refresh token、角色切换、退出、权限版本过期和当前账号权限读取流程。
- 新发现的问题：流式会话查询、片段补拉和最终结果读取的 `streamAccessToken` 契约未与 SSE 订阅保持一致。

## 上一轮产出路径

/root/work/redeliberations/202606151128_docs-ood-support/a_v14_copy_from_v13.md

## 用户需求

/root/work/redeliberations/202606151128_docs-ood-support/requirement.md
