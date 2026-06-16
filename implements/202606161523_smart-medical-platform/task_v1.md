# 任务指令（v1）

## 动作
NEW

## 任务描述
创建Maven多模块父工程 `backend-services/` 及 `common-lib` 模块（第一批：api包、exception包、config包）。

具体内容：

1. **父POM** (`backend-services/pom.xml`)：
   - 继承 `spring-boot-starter-parent:3.5.15`
   - `dependencyManagement` 导入 Spring Cloud BOM `2025.0.3`、Spring AI BOM `1.1.8`
   - 统一管理 Knife4j `4.5.0`、jjwt `0.12.6` 等第三方版本
   - Maven Enforcer 插件配置：`requireJavaVersion=[17,18)`、`dependencyConvergence`、`requireUpperBoundDeps`
   - modules 包含 `common-lib-core`、`common-lib`
   - 所有子模块 groupId=`com.neusoft.cloudclinic`、基础 version=`0.0.1-SNAPSHOT`

2. **common-lib-core** (`backend-services/common-lib-core/`)：
   - 无JPA依赖，可被api-gateway（WebFlux）安全引用
   - 依赖：spring-boot-starter-web、spring-boot-starter-validation、lombok、knife4j-openapi3-jakarta-spring-boot-starter、spring-boot-starter-test
   - 包结构 `com.neusoft.cloudclinic.common`

3. **common-lib** (`backend-services/common-lib/`)：
   - 继承common-lib-core，额外依赖spring-boot-starter-data-jpa
   - 包含所有common-lib-core内容加上JPA相关类（domain/event包）
   - 业务服务（除api-gateway外）依赖此模块

4. **common-lib-core 公共组件清单**（api/exception/config包）：

   `api` 包：
   - `Result<T>`：统一响应（code、message、data、traceId、timestamp、error嵌套对象），含 success/failure 静态工厂、failureWithDetail（含 error 子对象 service/stage/reason/retryable/requiredAction）
   - `ErrorCode`：枚举，包含完整错误码：AUTH_REQUIRED、TOKEN_EXPIRED、TOKEN_REVOKED、PERMISSION_VERSION_EXPIRED、ROLE_SWITCH_REQUIRED、FORBIDDEN、SERVICE_AUTH_REQUIRED、SERVICE_SCOPE_DENIED、SERVICE_TOKEN_EXPIRED、VALIDATION_FAILED、NOT_FOUND、STATE_CONFLICT、IDEMPOTENCY_REPLAY、DOWNSTREAM_UNAVAILABLE、AI_DEGRADED、EVENT_PENDING、CAPABILITY_NOT_READY(HttpStatus.SERVICE_UNAVAILABLE, "该能力尚未进入当前实施阶段")、INTERNAL_ERROR；每个含 HttpStatus + message
   - `PageResult<T>`：分页响应（items、page、size、total）
   - `PageRequest`：分页请求基类（page、size、sortBy、sortDirection）

   `exception` 包：
   - `BusinessException`：业务异常，含 ErrorCode + detailMessage + errorDetail（service/stage/reason/retryable/requiredAction）
   - `GlobalExceptionHandler`：处理 BusinessException、MethodArgumentNotValidException、ConstraintViolationException、HttpMessageNotReadableException、通用 Exception，统一返回 Result 结构

   `config` 包：
   - `OpenApiConfig`：Knife4j公共配置
   - `JacksonConfig`：Jackson配置，明确包含：(1) 注册JavaTimeModule；(2) LocalDateTime序列化格式为`yyyy-MM-dd'T'HH:mm:ss`；(3) LocalDate序列化格式为`yyyy-MM-dd`；(4) 全局空值序列化策略NON_NULL（仅序列化非null字段）；(5) 禁用FAIL_ON_EMPTY_BEANS；(6) 配置ObjectMapper bean供所有服务统一使用

预期文件路径：
- `backend-services/pom.xml`
- `backend-services/common-lib-core/pom.xml`
- `backend-services/common-lib/pom.xml`
- `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/api/**/*.java`
- `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/exception/**/*.java`
- `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/config/**/*.java`

## 选择理由
api/exception/config 是所有微服务最基础的公共组件，无内部依赖，可独立编译验证。security包和domain/event包依赖它们，必须先完成。将common-lib拆分为common-lib-core（无JPA）和common-lib（含JPA），api-gateway依赖core模块避免JPA冲突。

## 任务上下文
摘自技术方案：
- Java 17、Spring Boot 3.5.15、Spring Cloud 2025.0.3、Spring AI 1.1.8
- Maven Enforcer：requireJavaVersion=[17,18)、dependencyConvergence、requireUpperBoundDeps
- 禁止除api-gateway外的服务引入spring-cloud-starter-gateway-*
- 禁止除api-gateway外的服务引入spring-boot-starter-webflux
- 禁止除ai-service外的服务引入Spring AI model/embedding/vector store starter
- common-lib只放通用技术组件，禁止放业务实体、Repository、跨服务领域对象或状态机
- 统一响应结构含code、message、data、traceId、timestamp、error嵌套对象
- CAPABILITY_NOT_READY(HttpStatus 503)用于未进入当前阶段的业务接口
- CORS统一由api-gateway处理，common-lib不包含CorsConfig
- JacksonConfig需明确JavaTimeModule、LocalDateTime/LocalDate格式、NON_NULL空值策略
- api-gateway使用WebFlux不依赖JPA，需通过common-lib-core隔离

## 已有代码上下文
已有 `/root/work/medicalhealth/backend` 单体骨架可参考代码风格：
- `Result.java`：统一响应结构，需扩展error嵌套对象
- `ErrorCode.java`：错误码枚举，需扩展至完整错误码列表（含CAPABILITY_NOT_READY）
- `GlobalExceptionHandler.java`：全局异常处理，可复用
- `OpenApiConfig.java`：Knife4j配置，可复用
- `CorsConfig.java`：参考但**不放入common-lib**，CORS统一由api-gateway处理

## 修订说明（v1 r1）
| 审查意见 | 修改措施 |
|---------|---------|
| [严重] plan.md仅包含R1一个任务，缺少完整任务序列骨架 | plan.md补充覆盖全部4个实施阶段的R1~R23任务序列骨架，每个任务明确阶段归属、依赖关系和预期产出 |
| [严重] R1任务粒度过大，20+类一次性产出风险高 | 将原R1拆分为3个子任务：R1（api/exception/config包）、R2（security包）、R3（domain/event包），每批可独立编译验证 |
| [一般] ErrorCode缺少CAPABILITY_NOT_READY错误码 | 在ErrorCode枚举中添加CAPABILITY_NOT_READY(HttpStatus.SERVICE_UNAVAILABLE, "该能力尚未进入当前实施阶段") |
| [一般] common-lib JPA依赖与api-gateway冲突 | 拆分common-lib为common-lib-core（无JPA）和common-lib（含JPA）两个模块，api-gateway依赖core，业务服务依赖完整lib |
| [一般] CorsConfig不应默认放入common-lib | 移除CorsConfig，CORS统一由api-gateway WebFlux处理，不在common-lib中放置任何CORS配置 |
| [轻微] JacksonConfig未说明具体配置项 | 明确6项配置：JavaTimeModule注册、LocalDateTime格式yyyy-MM-dd'T'HH:mm:ss、LocalDate格式yyyy-MM-dd、NON_NULL空值策略、禁用FAIL_ON_EMPTY_BEANS、统一ObjectMapper bean |
