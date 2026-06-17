# 计划审查报告（v7 r1）

## 审查结果
REJECTED

## 发现

- **[一般]** 当前计划对 `patient-service` 只写了患者档案、预问诊、兼容登录/挂号入口和基础 AI 追问，没有把任务文件里明确要求的安全与内部协作边界纳入计划决策，包括 `CurrentUserHolder` 清理、`/api/internal/patient/**` 的 service token guard、`patient.preconsultation.bind` / `patient.summary.read` scope，以及 `patient-service` 作为 BFF 调 `auth-service` 但不签发第二套 token 的约束。若按现计划推进，后续实现很容易只做外部接口而漏掉必需的内部治理和线程上下文清理。

- **[一般]** 计划没有显式覆盖 `GET /api/patient/profile`、`PUT /api/patient/profile`、内部绑定/摘要读取接口、以及 `ai-service` 未就绪时的 mock/degraded 持久化分支，只停留在“预问诊会话、多轮 AI 追问、分诊结果”的抽象描述。这个粒度不足以约束后续代码和测试，容易导致接口集合、降级行为和 DTO 同构要求被遗漏。

## 修改要求

- 把 `patient-service` 的计划条目补全到与任务文件一致，至少明确写入用户 JWT 解析与清理、内部 service token 边界、scope 约束、BFF 登录不自签 token、以及 `profile`/内部接口/降级分支的实现和测试范围。
- 明确本轮测试与验证项，覆盖 controller、application service、repository/Flyway、auth client、catalog/ai 降级边界、security 跳过规则、service token guard、Knife4j/health 和模块接入，避免后续实现只满足接口表面而缺少关键契约。
