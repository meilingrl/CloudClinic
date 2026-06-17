# 代码审查报告（v6 r1）

## 审查结果
REJECTED

## 发现
- **[一般]** `backend-services/catalog-service/src/test` — 详细设计明确要求交付 catalog-service 的 schema/seed、Repository、Service、Controller、auth client、OpenAPI、health、依赖隔离和 Maven 模块测试，并列出了多项具体测试类；实际交付中 `catalog-service` 没有任何 `src/test` 文件。`mvn -q -pl catalog-service -am test` 虽然通过，但未执行 catalog-service 自身测试，无法覆盖本轮关键安全链、JPA 扫描、Flyway 与内部 service token 契约。
- **[一般]** `backend-services/catalog-service/src/main/java/com/neusoft/cloudclinic/catalog/application/ScheduleApplicationService.java` — `reservePreview` 在排班不存在时直接抛 `NOT_FOUND`，与详细设计中“排班不存在、非 OPEN、剩余号源为 0、医生不可挂号或科室停用时 `available=false` 并返回原因”的契约不一致。该内部入口是后续 registration-service 的前置可用性校验，缺失排班应作为不可用快照结果处理，而不是异常中断。
- **[一般]** `backend-services/catalog-service/src/main/resources/db/migration/V1_1_0__catalog_seed_demo.sql` — seed 只为两个医生分别写入 `CURRENT_DATE + 1 DAY` 和 `CURRENT_DATE + 2 DAY` 两条 OPEN 排班，未满足详细设计“未来 7 天为上述医生写入若干 OPEN 排班，`remaining_quota > 0`”的演示数据契约。

## 修改要求（仅 REJECTED 时）
- 在 `backend-services/catalog-service/src/test/java/com/neusoft/cloudclinic/catalog/**` 补齐详细设计列出的核心测试，至少覆盖安全过滤器跳过和清理、内部 `reserve-preview` service token 校验、JPA/Flyway/seed、auth client 属性绑定与依赖隔离；确保 `mvn -q -pl catalog-service -am test` 实际执行这些测试。
- 调整 `ScheduleApplicationService.reservePreview`：排班不存在时返回 `ReservePreviewResponse(available=false, unavailableReason=...)` 形式的业务结果；保留非 OPEN、无剩余号源、科室停用、医生不可挂号等不可用原因，不扣减号源。
- 扩充 `V1_1_0__catalog_seed_demo.sql` 的排班 seed，使演示医生在未来 7 天内具备若干 OPEN 且 `remaining_quota > 0` 的排班，并保持幂等插入方式。
