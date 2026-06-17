# 计划审查报告（v4 r1）

## 审查结果
APPROVED

## 发现

- **[轻微]** task_v4.md 第 11 条要求 Flyway seed 包含"7 个角色（PATIENT/DOCTOR/MEDICAL_TECH/TREATMENT/PHARMACIST/CASHIER/ADMIN）+ 对应权限点 + 演示用户账号"，但需求文档 `2_design.md` 和 `3_technical_design.md` 均未明确定义 7 个角色的完整权限点清单和演示用户的具体字段。实现者需要在 seed SQL 中自行合理设计权限点和演示用户数据，这属于可接受的设计补全空间，不影响正确性。

- **[轻微]** task_v4.md 的 Domain 层定义中 UserAccount 包含 `accountId/username/passwordHash/accountStatus/defaultRole/tokenVersion/permissionsVersion`，但未显式列出 `roles` 关联字段或 `patientId/staffId/departmentId/profileId` 等身份绑定字段。根据设计文档，这些身份绑定字段（patientId/staffId 等）是在 JWT claims 中携带的，它们应在登录时由 auth-service 查询关联后注入 JWT，而不一定作为 UserAccount 实体的直接字段。这个设计判断空间留给实现者，不影响功能正确性。

- **[轻微]** task_v4.md 第 9 条提到"Knife4j 配置、application.yml（端口 8101、MySQL his_auth、JWT 配置引用 common-lib）"，但未明确 application.yml 是否需要配置 service token 相关属性（SERVICE_TOKEN_SECRET 等）。auth-service 自身也需要生成和校验 service token（供 catalog-service 调用时校验 scope），这是隐含的必需配置，实现时应按 common-lib ServiceTokenProperties 的配置前缀补齐，不影响计划可行性。

- **[轻微]** task_v4.md 第 8 条"Event 层：PermissionChangedEvent payload、Outbox 写入"中，PermissionChangedEvent 的 payload 字段（roleId、changedPermissions、permissionsVersion、changedAt、operatorId、affectedAccountIds）在 `2_design.md` 第 973 行有明确定义，但 task_v4.md 未列出 payload 的完整字段清单。实现者应参照设计文档定义 payload，这是常规的详细设计引用，不影响正确性。
