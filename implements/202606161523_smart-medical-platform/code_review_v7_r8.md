# 代码审查报告（v7 r8）

## 审查结果
REJECTED

## 发现
- **[一般]** `backend-services/patient-service/src/test/java` — 详细设计明确要求本轮交付 patient-service 的 controller、service、repository/Flyway、安全、Knife4j/health、依赖隔离和 Maven 模块测试，但当前仓库中该目录不存在，导致 patient-service 的关键行为缺少约定中的测试覆盖。
- **[一般]** `backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/**/*Patient*Login*.java` — 详细设计要求补齐内部患者登录的 Controller/Application/Security/DTO 测试；当前 auth-service 现有测试未覆盖这组专用类，内部患者登录链路没有按设计完成测试交付。

## 修改要求（仅 REJECTED 时）
- 补齐 `patient-service` 的测试源码，至少覆盖控制器、应用服务、repository/Flyway、安全、Knife4j/health、依赖隔离与模块装配。
- 补齐 `auth-service` 的内部患者登录测试，覆盖 controller、application、security 和 DTO 的成功、拒绝、错误映射路径。
