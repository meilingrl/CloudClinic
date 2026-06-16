# 详细设计（v1）

## 概述

本轮目标是在空项目 `/root/work/medicalhealth` 下建立可编译、可运行、可扩展的前后端分离基础工程。后端采用 Spring Boot 3、Java 17、Maven、Spring Web、Spring Data JPA、Validation、MySQL Driver、Lombok、Knife4j OpenAPI3 Jakarta 与 JJWT，包名为 `com.neusoft.cloudclinic`。前端采用 Vue 3、TypeScript、Vite、Element Plus、Axios、Vue Router、Pinia。

当前轮次只实现工程骨架、统一响应、异常处理、跨域、API 文档、安全上下文占位、JWT 配置占位、前端路由/登录态/请求封装/布局/占位页面/开发代理和项目 README，不实现门诊业务闭环、真实认证、数据库实体或 AI 业务逻辑。工程必须支持后端无真实 MySQL 时完成 Maven package，前端完成 TypeScript 构建检查。

## 文件规划

### 项目根目录

| 文件路径 | 操作 | 职责 |
|---------|------|------|
| README.md | 新建 | 说明项目结构、后端启动、前端启动、构建命令、端口、环境配置项和当前骨架边界 |
| backend/ | 新建 | Spring Boot 后端 Maven 工程 |
| frontend/ | 新建 | Vue 3 + TypeScript + Vite 前端工程 |

### 后端工程

| 文件路径 | 操作 | 职责 |
|---------|------|------|
| backend/pom.xml | 新建 | Maven 项目定义、Java 17、Spring Boot 3 依赖和插件配置 |
| backend/src/main/java/com/neusoft/cloudclinic/CloudClinicApplication.java | 新建 | Spring Boot 启动类 |
| backend/src/main/resources/application.yml | 新建 | 默认激活 dev profile、应用名、端口、JPA、Knife4j、JWT、CORS、AI 占位配置 |
| backend/src/main/resources/application-dev.yml | 新建 | dev profile 配置，使用 H2 内存库保证无 MySQL 环境可编译和启动 |
| backend/src/main/resources/application-test.yml | 新建 | test profile 配置，使用 H2 内存库支持测试或 package 阶段上下文加载 |
| backend/src/main/resources/application-prod.yml | 新建 | prod profile 配置，预留 MySQL、JWT、CORS、AI 环境变量 |
| backend/src/test/java/com/neusoft/cloudclinic/CloudClinicApplicationTests.java | 新建 | Spring Boot 上下文加载测试 |
| backend/src/main/java/com/neusoft/cloudclinic/common/api/Result.java | 新建 | 统一响应泛型结构 |
| backend/src/main/java/com/neusoft/cloudclinic/common/api/PageResult.java | 新建 | 统一分页响应结构 |
| backend/src/main/java/com/neusoft/cloudclinic/common/api/ErrorCode.java | 新建 | 通用业务错误码枚举 |
| backend/src/main/java/com/neusoft/cloudclinic/common/exception/BusinessException.java | 新建 | 基础业务异常 |
| backend/src/main/java/com/neusoft/cloudclinic/common/exception/GlobalExceptionHandler.java | 新建 | 全局异常映射与统一错误响应 |
| backend/src/main/java/com/neusoft/cloudclinic/common/config/CorsProperties.java | 新建 | CORS 配置属性 |
| backend/src/main/java/com/neusoft/cloudclinic/common/config/CorsConfig.java | 新建 | 全局跨域配置 |
| backend/src/main/java/com/neusoft/cloudclinic/common/config/OpenApiConfig.java | 新建 | Knife4j/OpenAPI 基础信息与分组 |
| backend/src/main/java/com/neusoft/cloudclinic/common/security/JwtProperties.java | 新建 | JWT 配置属性 |
| backend/src/main/java/com/neusoft/cloudclinic/common/security/JwtTokenProvider.java | 新建 | JWT 生成/解析占位封装 |
| backend/src/main/java/com/neusoft/cloudclinic/common/security/CurrentUser.java | 新建 | 当前登录用户上下文数据结构 |
| backend/src/main/java/com/neusoft/cloudclinic/common/security/CurrentUserHolder.java | 新建 | ThreadLocal 当前用户占位 |
| backend/src/main/java/com/neusoft/cloudclinic/common/security/CurrentUserArgumentResolver.java | 新建 | Controller 方法参数注入当前用户占位 |
| backend/src/main/java/com/neusoft/cloudclinic/common/config/WebMvcConfig.java | 新建 | 注册 MVC 参数解析器 |
| backend/src/main/java/com/neusoft/cloudclinic/common/controller/HealthController.java | 新建 | 基础健康检查接口 |
| backend/src/main/java/com/neusoft/cloudclinic/common/controller/ApiInfoController.java | 新建 | 骨架 API 信息接口 |
| backend/src/main/java/com/neusoft/cloudclinic/auth/.gitkeep | 新建 | 预留身份权限模块包 |
| backend/src/main/java/com/neusoft/cloudclinic/catalog/.gitkeep | 新建 | 预留基础资料模块包 |
| backend/src/main/java/com/neusoft/cloudclinic/patient/.gitkeep | 新建 | 预留患者模块包 |
| backend/src/main/java/com/neusoft/cloudclinic/registration/.gitkeep | 新建 | 预留挂号候诊模块包 |
| backend/src/main/java/com/neusoft/cloudclinic/consultation/.gitkeep | 新建 | 预留医生坐诊模块包 |
| backend/src/main/java/com/neusoft/cloudclinic/visit/.gitkeep | 新建 | 预留就诊概览模块包 |
| backend/src/main/java/com/neusoft/cloudclinic/order/.gitkeep | 新建 | 预留医嘱模块包 |
| backend/src/main/java/com/neusoft/cloudclinic/treatment/.gitkeep | 新建 | 预留处置模块包 |
| backend/src/main/java/com/neusoft/cloudclinic/payment/.gitkeep | 新建 | 预留支付收费模块包 |
| backend/src/main/java/com/neusoft/cloudclinic/refund/.gitkeep | 新建 | 预留退款模块包 |
| backend/src/main/java/com/neusoft/cloudclinic/medicaltech/.gitkeep | 新建 | 预留医技模块包 |
| backend/src/main/java/com/neusoft/cloudclinic/prescription/.gitkeep | 新建 | 预留处方模块包 |
| backend/src/main/java/com/neusoft/cloudclinic/pharmacy/.gitkeep | 新建 | 预留药房模块包 |
| backend/src/main/java/com/neusoft/cloudclinic/medicalrecord/.gitkeep | 新建 | 预留病历模块包 |
| backend/src/main/java/com/neusoft/cloudclinic/archive/.gitkeep | 新建 | 预留病案归档模块包 |
| backend/src/main/java/com/neusoft/cloudclinic/ai/.gitkeep | 新建 | 预留 AI 能力模块包 |
| backend/src/main/java/com/neusoft/cloudclinic/quality/.gitkeep | 新建 | 预留质量反馈模块包 |

后端模块预留包内只需放置 `.gitkeep` 或 `package-info.java`，以保证目录结构可进入版本控制。若 Java 编译工具不处理 `.gitkeep`，不影响 Maven 构建。

### 前端工程

| 文件路径 | 操作 | 职责 |
|---------|------|------|
| frontend/package.json | 新建 | npm 脚本和依赖定义 |
| frontend/package-lock.json | 新建 | 安装依赖后生成的锁定文件 |
| frontend/index.html | 新建 | Vite HTML 入口 |
| frontend/tsconfig.json | 新建 | TypeScript 主配置 |
| frontend/tsconfig.app.json | 新建 | 应用源码 TypeScript 配置 |
| frontend/tsconfig.node.json | 新建 | Vite 配置文件 TypeScript 配置 |
| frontend/vite.config.ts | 新建 | Vue 插件、开发端口、后端代理和别名 |
| frontend/env.d.ts | 新建 | Vite 环境类型声明 |
| frontend/src/main.ts | 新建 | Vue 应用入口，注册 Pinia、Router、Element Plus |
| frontend/src/App.vue | 新建 | 根组件和路由出口 |
| frontend/src/styles/global.css | 新建 | 全局样式、布局变量和基础重置 |
| frontend/src/router/index.ts | 新建 | 路由定义、角色工作台路由和全局守卫 |
| frontend/src/stores/auth.ts | 新建 | Pinia 登录态、用户信息、token、角色和登出 |
| frontend/src/api/http.ts | 新建 | Axios 实例、请求拦截、响应拦截和错误归一 |
| frontend/src/api/types.ts | 新建 | 统一响应、登录用户、角色等前端类型 |
| frontend/src/layouts/AppLayout.vue | 新建 | 基础工作台布局、顶部栏、侧边导航和内容区 |
| frontend/src/views/LoginView.vue | 新建 | 登录页占位，支持选择角色并写入本地登录态 |
| frontend/src/views/workspaces/PatientWorkspace.vue | 新建 | 患者工作台占位 |
| frontend/src/views/workspaces/DoctorWorkspace.vue | 新建 | 门诊医生工作台占位 |
| frontend/src/views/workspaces/MedicalTechWorkspace.vue | 新建 | 检查/检验医生工作台占位 |
| frontend/src/views/workspaces/PharmacyWorkspace.vue | 新建 | 药房工作台占位 |
| frontend/src/views/workspaces/AdminWorkspace.vue | 新建 | 管理员工作台占位 |
| frontend/src/views/NotFoundView.vue | 新建 | 404 页面 |

## 后端依赖与构建配置

### Maven 坐标

**工程坐标**：`com.neusoft:cloudclinic-backend:0.0.1-SNAPSHOT`

**父工程**：`org.springframework.boot:spring-boot-starter-parent:3.5.0` 或当前可用 Spring Boot 3.5.x。

**Java 版本**：`17`

### 后端依赖

`pom.xml` 必须包含以下依赖：

| 依赖 | scope | 用途 |
|------|-------|------|
| `org.springframework.boot:spring-boot-starter-web` | compile | Spring MVC REST API |
| `org.springframework.boot:spring-boot-starter-data-jpa` | compile | JPA 与 Repository 基础 |
| `org.springframework.boot:spring-boot-starter-validation` | compile | Bean Validation |
| `com.mysql:mysql-connector-j` | runtime | MySQL 驱动 |
| `com.h2database:h2` | runtime | dev/test 内存库，保证无 MySQL 可启动与测试 |
| `org.projectlombok:lombok` | optional | 简化 Java 数据结构 |
| `com.github.xiaoymin:knife4j-openapi3-jakarta-spring-boot-starter` | compile | Knife4j OpenAPI3 Jakarta |
| `io.jsonwebtoken:jjwt-api` | compile | JWT API |
| `io.jsonwebtoken:jjwt-impl` | runtime | JWT 实现 |
| `io.jsonwebtoken:jjwt-jackson` | runtime | JWT JSON 序列化 |
| `org.springframework.boot:spring-boot-starter-test` | test | 后端测试 |

### 后端依赖版本策略

Spring Boot BOM 可管理 Spring Boot starter、MySQL Driver、H2、Lombok 与测试依赖版本；`pom.xml` 不需要为这些依赖重复声明 `<version>`。不受 Spring Boot BOM 管理的第三方依赖必须显式指定版本，并通过 Maven properties 统一维护：

| property | 版本 | 适用依赖 | 说明 |
|----------|------|----------|------|
| `knife4j.version` | `4.5.0` | `com.github.xiaoymin:knife4j-openapi3-jakarta-spring-boot-starter` | Knife4j OpenAPI3 Jakarta starter，适配 Spring Boot 3 / Jakarta |
| `jjwt.version` | `0.12.6` | `io.jsonwebtoken:jjwt-api`、`io.jsonwebtoken:jjwt-impl`、`io.jsonwebtoken:jjwt-jackson` | 三个 JJWT 构件必须使用同一版本，避免 API 与运行时实现不一致 |

`pom.xml` 的 `<properties>` 必须至少包含：

| property | 值 |
|----------|----|
| `java.version` | `17` |
| `knife4j.version` | `4.5.0` |
| `jjwt.version` | `0.12.6` |

上述四个不受 Spring Boot BOM 管理的依赖在 `<dependency>` 中必须显式使用 `${knife4j.version}` 或 `${jjwt.version}`。编码阶段不得省略这些版本，也不得让 Coder 临时猜测版本。

### Maven 插件

`pom.xml` 必须使用 `spring-boot-maven-plugin`，并配置排除 Lombok 打包。Maven 编译插件使用 Java 17。无需在本轮引入 Flyway、MapStruct、Spring Security 或真实 AI SDK。

## 后端类型定义

### CloudClinicApplication

**形态**：class  
**包路径**：`com.neusoft.cloudclinic`  
**职责**：后端应用启动入口。

**类型签名定义**：`public class CloudClinicApplication`

**公开接口**：

| 方法签名 | 说明 |
|---------|------|
| `public static void main(String[] args)` | 启动 Spring Boot 应用 |

**构造方式**：由 JVM 调用静态入口。  
**类型关系**：标注 `@SpringBootApplication`。

### Result<T>

**形态**：class  
**包路径**：`com.neusoft.cloudclinic.common.api`  
**职责**：所有 REST API 的统一响应结构。

**字段定义**：

| 字段名 | 类型 | 约束 | 说明 |
|-------|------|------|------|
| `code` | `String` | 非空 | 业务响应码，成功为 `SUCCESS` |
| `message` | `String` | 非空 | 响应消息 |
| `data` | `T` | 可空 | 响应数据 |
| `traceId` | `String` | 可空 | 请求追踪标识，本轮可用 UUID 占位 |
| `timestamp` | `Instant` | 非空 | 响应生成时间 |

**公开接口**：

| 方法签名 | 说明 |
|---------|------|
| `public static <T> Result<T> success(T data)` | 返回成功响应 |
| `public static <T> Result<T> success(String message, T data)` | 返回带自定义消息的成功响应 |
| `public static <T> Result<T> failure(String code, String message)` | 返回失败响应 |
| `public static <T> Result<T> failure(String code, String message, String traceId)` | 返回带 traceId 的失败响应 |

**构造方式**：静态工厂方法。  
**类型关系**：被所有 Controller 返回值复用。

### PageResult<T>

**形态**：class  
**包路径**：`com.neusoft.cloudclinic.common.api`  
**职责**：列表分页响应结构。

**字段定义**：

| 字段名 | 类型 | 约束 | 说明 |
|-------|------|------|------|
| `records` | `List<T>` | 非空 | 当前页记录 |
| `total` | `long` | 非负 | 总记录数 |
| `page` | `int` | 大于等于 1 | 当前页码 |
| `size` | `int` | 大于等于 1 | 每页大小 |

**公开接口**：

| 方法签名 | 说明 |
|---------|------|
| `public static <T> PageResult<T> of(List<T> records, long total, int page, int size)` | 创建分页结构 |

**构造方式**：静态工厂方法。  
**类型关系**：作为 `Result<PageResult<T>>` 的 `data` 使用。

### ErrorCode

**形态**：enum  
**包路径**：`com.neusoft.cloudclinic.common.api`  
**职责**：通用业务错误码定义。

**枚举值**：

| 枚举值 | 默认 HTTP 状态 | 默认消息 |
|-------|----------------|---------|
| `BAD_REQUEST` | 400 | 请求参数错误 |
| `UNAUTHORIZED` | 401 | 未登录或登录已过期 |
| `FORBIDDEN` | 403 | 无权访问 |
| `NOT_FOUND` | 404 | 资源不存在 |
| `CONFLICT` | 409 | 当前状态不允许该操作 |
| `VALIDATION_FAILED` | 400 | 参数校验失败 |
| `INTERNAL_ERROR` | 500 | 系统内部错误 |
| `AI_SERVICE_UNAVAILABLE` | 503 | AI 服务暂不可用 |

**公开接口**：

| 方法签名 | 说明 |
|---------|------|
| `public String code()` | 返回响应码字符串 |
| `public String message()` | 返回默认消息 |
| `public HttpStatus httpStatus()` | 返回默认 HTTP 状态 |

**构造方式**：枚举常量。  
**类型关系**：被 `BusinessException` 和 `GlobalExceptionHandler` 使用。

### BusinessException

**形态**：class  
**包路径**：`com.neusoft.cloudclinic.common.exception`  
**职责**：业务异常基类，用于状态冲突、资源缺失、权限不足等可预期错误。

**字段定义**：

| 字段名 | 类型 | 约束 | 说明 |
|-------|------|------|------|
| `errorCode` | `ErrorCode` | 非空 | 错误码枚举 |
| `detailMessage` | `String` | 可空 | 覆盖默认消息的业务说明 |

**公开接口**：

| 方法签名 | 说明 |
|---------|------|
| `public BusinessException(ErrorCode errorCode)` | 使用默认消息创建异常 |
| `public BusinessException(ErrorCode errorCode, String message)` | 使用自定义消息创建异常 |
| `public ErrorCode getErrorCode()` | 获取错误码 |
| `public String getDetailMessage()` | 获取业务消息 |

**构造方式**：应用服务或 Controller 主动抛出。  
**类型关系**：继承 `RuntimeException`。

### GlobalExceptionHandler

**形态**：class  
**包路径**：`com.neusoft.cloudclinic.common.exception`  
**职责**：将异常统一转换为 `Result<Void>`。

**公开接口**：

| 方法签名 | HTTP 状态 | 说明 |
|---------|-----------|------|
| `public ResponseEntity<Result<Void>> handleBusinessException(BusinessException ex)` | 来自 `ErrorCode` | 业务异常 |
| `public ResponseEntity<Result<Void>> handleMethodArgumentNotValid(MethodArgumentNotValidException ex)` | 400 | `@Valid` 请求体校验失败 |
| `public ResponseEntity<Result<Void>> handleConstraintViolation(ConstraintViolationException ex)` | 400 | 请求参数校验失败 |
| `public ResponseEntity<Result<Void>> handleHttpMessageNotReadable(HttpMessageNotReadableException ex)` | 400 | 请求体无法解析 |
| `public ResponseEntity<Result<Void>> handleException(Exception ex)` | 500 | 未预期异常 |

**构造方式**：Spring Bean。  
**类型关系**：标注 `@RestControllerAdvice`。

### CorsProperties

**形态**：class  
**包路径**：`com.neusoft.cloudclinic.common.config`  
**职责**：绑定跨域配置。

**配置前缀**：`cloudclinic.cors`

**字段定义**：

| 字段名 | 类型 | 默认值 | 说明 |
|-------|------|--------|------|
| `allowedOrigins` | `List<String>` | `["http://localhost:5173"]` | 允许来源 |
| `allowedMethods` | `List<String>` | `["GET","POST","PUT","PATCH","DELETE","OPTIONS"]` | 允许方法 |
| `allowedHeaders` | `List<String>` | `["*"]` | 允许请求头 |
| `allowCredentials` | `boolean` | `true` | 是否允许凭证 |
| `maxAge` | `long` | `3600` | 预检缓存秒数 |

**公开接口**：标准 getter/setter 或 Lombok `@Data`。  
**构造方式**：Spring `@ConfigurationProperties`。  
**类型关系**：被 `CorsConfig` 使用。

### CorsConfig

**形态**：class  
**包路径**：`com.neusoft.cloudclinic.common.config`  
**职责**：注册全局 CORS 规则。

**公开接口**：

| 方法签名 | 说明 |
|---------|------|
| `public WebMvcConfigurer corsConfigurer(CorsProperties properties)` | 返回配置 `/api/**` 的 CORS 规则 |

**构造方式**：Spring Bean。  
**类型关系**：标注 `@Configuration`、`@EnableConfigurationProperties(CorsProperties.class)`。

### OpenApiConfig

**形态**：class  
**包路径**：`com.neusoft.cloudclinic.common.config`  
**职责**：配置 OpenAPI 基础信息和 Knife4j 分组。

**公开接口**：

| 方法签名 | 说明 |
|---------|------|
| `public OpenAPI cloudClinicOpenAPI()` | 返回平台 API 标题、版本和描述 |
| `public GroupedOpenApi commonApi()` | `/api/common/**` 分组 |
| `public GroupedOpenApi authApi()` | `/api/auth/**` 和 `/api/patient/**` 分组占位 |
| `public GroupedOpenApi businessApi()` | 其他业务 `/api/**` 分组占位 |

**构造方式**：Spring Bean。  
**类型关系**：依赖 `io.swagger.v3.oas.models.OpenAPI` 与 `org.springdoc.core.models.GroupedOpenApi`。

### JwtProperties

**形态**：class  
**包路径**：`com.neusoft.cloudclinic.common.security`  
**职责**：绑定 JWT 占位配置。

**配置前缀**：`cloudclinic.jwt`

**字段定义**：

| 字段名 | 类型 | 默认值 | 说明 |
|-------|------|--------|------|
| `secret` | `String` | dev 环境长随机字符串 | JWT HMAC 密钥 |
| `issuer` | `String` | `cloudclinic` | 签发方 |
| `expireMinutes` | `long` | `120` | token 有效分钟 |

**公开接口**：标准 getter/setter 或 Lombok `@Data`。  
**构造方式**：Spring `@ConfigurationProperties`。  
**类型关系**：被 `JwtTokenProvider` 使用。

### JwtTokenProvider

**形态**：class  
**包路径**：`com.neusoft.cloudclinic.common.security`  
**职责**：JWT 生成和解析占位封装，为后续真实认证模块提供统一入口。

**公开接口**：

| 方法签名 | 说明 |
|---------|------|
| `public String generateToken(CurrentUser user)` | 根据当前用户生成 JWT |
| `public CurrentUser parseToken(String token)` | 解析 token 并返回当前用户 |
| `public Instant calculateExpiresAt()` | 根据配置计算过期时间 |

**构造方式**：Spring Bean 构造注入 `JwtProperties`。  
**类型关系**：标注 `@Component`、`@EnableConfigurationProperties(JwtProperties.class)` 可由配置类启用。

**行为边界**：本轮不注册 JWT 过滤器，不强制鉴权；该类必须可被单元测试或后续认证模块直接复用。

### CurrentUser

**形态**：record 或 class  
**包路径**：`com.neusoft.cloudclinic.common.security`  
**职责**：表达请求当前操作者上下文。

**字段定义**：

| 字段名 | 类型 | 约束 | 说明 |
|-------|------|------|------|
| `accountId` | `Long` | 可空 | 账号 id |
| `profileId` | `Long` | 可空 | 资料 id |
| `patientId` | `Long` | 可空 | 患者 id |
| `staffId` | `Long` | 可空 | 员工 id |
| `departmentId` | `Long` | 可空 | 科室 id |
| `activeRole` | `String` | 可空 | 当前激活角色 |
| `roles` | `Set<String>` | 非空 | 账号角色集合 |
| `expiresAt` | `Instant` | 可空 | token 过期时间 |

**公开接口**：

| 方法签名 | 说明 |
|---------|------|
| `public static CurrentUser anonymous()` | 返回匿名占位用户 |
| `public boolean hasRole(String role)` | 判断是否具备角色 |
| `public boolean isAuthenticated()` | 判断是否存在 accountId |

**构造方式**：JWT 解析、测试或匿名工厂。  
**类型关系**：被 `CurrentUserHolder`、`CurrentUserArgumentResolver` 和后续业务服务使用。

### CurrentUserHolder

**形态**：final class  
**包路径**：`com.neusoft.cloudclinic.common.security`  
**职责**：提供当前用户 ThreadLocal 占位。

**公开接口**：

| 方法签名 | 说明 |
|---------|------|
| `public static void set(CurrentUser currentUser)` | 设置当前用户 |
| `public static CurrentUser get()` | 获取当前用户，未设置时返回匿名用户 |
| `public static void clear()` | 清理当前用户 |

**构造方式**：私有构造。  
**类型关系**：后续 JWT 过滤器写入，当前轮次仅作为占位。

### CurrentUserArgumentResolver

**形态**：class  
**包路径**：`com.neusoft.cloudclinic.common.security`  
**职责**：允许 Controller 方法参数声明 `CurrentUser`。

**公开接口**：

| 方法签名 | 说明 |
|---------|------|
| `public boolean supportsParameter(MethodParameter parameter)` | 参数类型为 `CurrentUser` 时返回 true |
| `public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer, NativeWebRequest webRequest, WebDataBinderFactory binderFactory)` | 返回 `CurrentUserHolder.get()` |

**构造方式**：Spring Bean。  
**类型关系**：实现 `HandlerMethodArgumentResolver`。

### WebMvcConfig

**形态**：class  
**包路径**：`com.neusoft.cloudclinic.common.config`  
**职责**：注册 MVC 扩展。

**公开接口**：

| 方法签名 | 说明 |
|---------|------|
| `public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers)` | 注册 `CurrentUserArgumentResolver` |

**构造方式**：构造注入 `CurrentUserArgumentResolver`。  
**类型关系**：实现 `WebMvcConfigurer`。

### HealthController

**形态**：class  
**包路径**：`com.neusoft.cloudclinic.common.controller`  
**职责**：提供基础健康检查接口。

**公开接口**：

| 方法签名 | HTTP | 路径 | 返回 |
|---------|------|------|------|
| `public Result<Map<String, Object>> health()` | GET | `/api/health` | 应用名、状态、时间、profile |

**构造方式**：Spring Bean。  
**类型关系**：标注 `@RestController`、`@RequestMapping("/api")`、OpenAPI `@Tag`。

### ApiInfoController

**形态**：class  
**包路径**：`com.neusoft.cloudclinic.common.controller`  
**职责**：提供当前骨架能力说明，便于前端联通验证。

**公开接口**：

| 方法签名 | HTTP | 路径 | 返回 |
|---------|------|------|------|
| `public Result<Map<String, Object>> info()` | GET | `/api/info` | 项目名、版本、模块列表、当前状态 |

**构造方式**：Spring Bean。  
**类型关系**：标注 `@RestController`、`@RequestMapping("/api")`、OpenAPI `@Tag`。

## 后端配置契约

### application.yml

必须包含以下配置节点：

| 配置项 | 类型 | 说明 |
|-------|------|------|
| `spring.application.name` | string | `cloudclinic-backend` |
| `spring.profiles.active` | string | 默认 `dev` |
| `server.port` | number | 默认 `8080` |
| `spring.jpa.open-in-view` | boolean | `false` |
| `spring.jpa.hibernate.ddl-auto` | string | dev/test 可用 `none` 或 `update` |
| `knife4j.enable` | boolean | `true` |
| `springdoc.api-docs.enabled` | boolean | `true` |
| `springdoc.swagger-ui.enabled` | boolean | `true` |
| `cloudclinic.jwt.secret` | string | dev/test 默认值，prod 从环境变量读取 |
| `cloudclinic.jwt.issuer` | string | `cloudclinic` |
| `cloudclinic.jwt.expire-minutes` | number | `120` |
| `cloudclinic.cors.allowed-origins` | list | 至少包含 `http://localhost:5173` |
| `cloudclinic.ai.mock-enabled` | boolean | 默认 `true` |
| `cloudclinic.ai.base-url` | string | 可空占位 |
| `cloudclinic.ai.api-key` | string | 可空占位 |
| `cloudclinic.ai.timeout-seconds` | number | 默认 `30` |

### dev/test 数据源

dev/test profile 必须使用 H2 内存数据库：

| 配置项 | 值 |
|-------|----|
| `spring.datasource.url` | `jdbc:h2:mem:cloudclinic;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1` |
| `spring.datasource.driver-class-name` | `org.h2.Driver` |
| `spring.datasource.username` | `sa` |
| `spring.datasource.password` | 空字符串 |
| `spring.jpa.database-platform` | `org.hibernate.dialect.H2Dialect` |

### prod 数据源

prod profile 必须预留 MySQL 环境变量：

| 配置项 | 默认表达式 |
|-------|-----------|
| `spring.datasource.url` | `${CLOUDCLINIC_DATASOURCE_URL:jdbc:mysql://localhost:3306/cloudclinic?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai}` |
| `spring.datasource.username` | `${CLOUDCLINIC_DATASOURCE_USERNAME:root}` |
| `spring.datasource.password` | `${CLOUDCLINIC_DATASOURCE_PASSWORD:}` |

## 前端依赖与构建配置

### npm 包

`package.json` 必须包含以下依赖：

| 包名 | 类型 | 用途 |
|------|------|------|
| `@vitejs/plugin-vue` | devDependency | Vite Vue 插件 |
| `vite` | devDependency | 开发服务器和构建 |
| `typescript` | devDependency | TypeScript 编译 |
| `vue-tsc` | devDependency | Vue 类型检查 |
| `vue` | dependency | Vue 3 |
| `vue-router` | dependency | 前端路由 |
| `pinia` | dependency | 状态管理 |
| `axios` | dependency | HTTP 请求 |
| `element-plus` | dependency | UI 组件库 |
| `@element-plus/icons-vue` | dependency | Element Plus 图标 |

### npm 脚本

| 脚本 | 命令 | 说明 |
|------|------|------|
| `dev` | `vite --host 0.0.0.0` | 本地开发服务 |
| `build` | `vue-tsc -b && vite build` | 类型检查并构建 |
| `type-check` | `vue-tsc -b` | 单独类型检查 |
| `preview` | `vite preview --host 0.0.0.0` | 预览构建产物 |

### Vite 配置

`vite.config.ts` 必须满足：

| 配置项 | 值 |
|-------|----|
| `plugins` | `[vue()]` |
| `server.port` | `5173` |
| `server.proxy["/api"].target` | `http://localhost:8080` |
| `server.proxy["/api"].changeOrigin` | `true` |
| `resolve.alias["@"]` | `fileURLToPath(new URL("./src", import.meta.url))` |

## 前端类型定义

### ApiResponse<T>

**形态**：interface  
**包路径**：`frontend/src/api/types.ts`  
**职责**：匹配后端 `Result<T>`。

**类型签名定义**：

| 字段名 | 类型 | 说明 |
|-------|------|------|
| `code` | `string` | 业务码 |
| `message` | `string` | 消息 |
| `data` | `T` | 响应数据 |
| `traceId` | `string \| null` | 追踪标识 |
| `timestamp` | `string` | ISO 时间 |

### UserRole

**形态**：type union  
**包路径**：`frontend/src/api/types.ts`  
**职责**：前端角色枚举类型。

**类型签名定义**：`"PATIENT" | "DOCTOR" | "MEDICAL_TECH" | "PHARMACY" | "ADMIN"`

### AuthUser

**形态**：interface  
**包路径**：`frontend/src/api/types.ts`  
**职责**：前端登录用户状态。

**字段定义**：

| 字段名 | 类型 | 说明 |
|-------|------|------|
| `accountId` | `number \| null` | 账号 id |
| `displayName` | `string` | 展示名称 |
| `roles` | `UserRole[]` | 拥有角色 |
| `activeRole` | `UserRole` | 当前角色 |
| `workspaceEntry` | `string` | 工作台路由 |

### LoginForm

**形态**：interface  
**包路径**：`frontend/src/api/types.ts`  
**职责**：登录页占位表单。

**字段定义**：

| 字段名 | 类型 | 说明 |
|-------|------|------|
| `username` | `string` | 用户名 |
| `password` | `string` | 密码 |
| `role` | `UserRole` | 本地模拟角色 |

### NavigationItem

**形态**：interface  
**包路径**：`frontend/src/api/types.ts`  
**职责**：布局侧边菜单项。

**字段定义**：

| 字段名 | 类型 | 说明 |
|-------|------|------|
| `label` | `string` | 菜单名称 |
| `routeName` | `string` | 路由名 |
| `role` | `UserRole` | 适用角色 |

## 前端模块设计

### http

**形态**：module  
**包路径**：`frontend/src/api/http.ts`  
**职责**：集中管理 Axios 实例、token 注入和错误归一。

**导出接口**：

| 签名 | 说明 |
|------|------|
| `export const http: AxiosInstance` | 已配置 baseURL 的 Axios 实例 |
| `export async function get<T>(url: string, config?: AxiosRequestConfig): Promise<T>` | GET 请求并返回 `data` |
| `export async function post<T>(url: string, body?: unknown, config?: AxiosRequestConfig): Promise<T>` | POST 请求并返回 `data` |

**行为契约**：

- `baseURL` 固定为 `/api`，由 Vite 代理转发。
- 请求拦截器从 `localStorage.getItem("cloudclinic.token")` 读取 token，存在时写入 `Authorization: Bearer {token}`。
- 响应拦截器接收后端 `ApiResponse<T>`，当 `code === "SUCCESS"` 时返回 `data`。
- 当 HTTP 状态为 401 时清理本地 token，并跳转登录页或抛出含 `status=401` 的错误。
- 其他错误统一转换为 `Error`，错误消息优先取后端 `message`。

### useAuthStore

**形态**：Pinia setup store 或 options store  
**包路径**：`frontend/src/stores/auth.ts`  
**职责**：保存登录态、当前用户、角色和模拟登录/登出行为。

**状态定义**：

| 状态名 | 类型 | 初始值 | 说明 |
|-------|------|--------|------|
| `token` | `string` | 从 localStorage 恢复或空字符串 | JWT 或模拟 token |
| `user` | `AuthUser \| null` | 从 localStorage 恢复或 null | 当前用户 |

**getters**：

| 签名 | 说明 |
|------|------|
| `isAuthenticated: boolean` | `token` 和 `user` 均存在 |
| `activeRole: UserRole \| null` | 当前角色 |
| `workspaceEntry: string` | 当前角色入口，未登录为 `/login` |

**actions**：

| 签名 | 说明 |
|------|------|
| `login(form: LoginForm): Promise<void>` | 本轮用本地模拟登录，生成 mock token 和 `AuthUser` |
| `logout(): void` | 清理 store 和 localStorage |
| `restore(): void` | 从 localStorage 恢复登录态 |
| `switchRole(role: UserRole): void` | 切换到用户已有角色并更新入口 |

**行为契约**：

- 本轮登录不调用后端认证接口，后续认证模块可将 `login` 替换为 `/api/auth/login`。
- localStorage key 固定为 `cloudclinic.token` 与 `cloudclinic.user`。
- 模拟角色到工作台映射：`PATIENT -> /workspace/patient`，`DOCTOR -> /workspace/doctor`，`MEDICAL_TECH -> /workspace/medical-tech`，`PHARMACY -> /workspace/pharmacy`，`ADMIN -> /workspace/admin`。

### Router

**形态**：Vue Router module  
**包路径**：`frontend/src/router/index.ts`  
**职责**：路由注册、认证守卫和角色工作台入口。

**路由定义**：

| path | name | component | meta |
|------|------|-----------|------|
| `/` | `home` | redirect | 重定向至当前工作台或 `/login` |
| `/login` | `login` | `LoginView` | `guestOnly: true` |
| `/workspace` | `workspace` | `AppLayout` | `requiresAuth: true`，重定向至当前角色入口 |
| `/workspace/patient` | `patient-workspace` | `PatientWorkspace` | `requiresAuth: true, roles: ["PATIENT"]` |
| `/workspace/doctor` | `doctor-workspace` | `DoctorWorkspace` | `requiresAuth: true, roles: ["DOCTOR"]` |
| `/workspace/medical-tech` | `medical-tech-workspace` | `MedicalTechWorkspace` | `requiresAuth: true, roles: ["MEDICAL_TECH"]` |
| `/workspace/pharmacy` | `pharmacy-workspace` | `PharmacyWorkspace` | `requiresAuth: true, roles: ["PHARMACY"]` |
| `/workspace/admin` | `admin-workspace` | `AdminWorkspace` | `requiresAuth: true, roles: ["ADMIN"]` |
| `/:pathMatch(.*)*` | `not-found` | `NotFoundView` | 无 |

**行为契约**：

- 未登录访问 `requiresAuth` 路由时跳转 `/login`。
- 已登录访问 `/login` 时跳转当前工作台。
- 角色不匹配时跳转当前角色工作台。
- 根路径根据 `authStore.workspaceEntry` 决定跳转目标。

### AppLayout

**形态**：Vue SFC  
**包路径**：`frontend/src/layouts/AppLayout.vue`  
**职责**：提供所有角色工作台共用的布局。

**公开属性**：无。

**内部状态**：

| 名称 | 类型 | 说明 |
|------|------|------|
| `navigationItems` | `NavigationItem[]` | 当前角色可见菜单 |

**行为契约**：

- 顶部显示平台名称、当前用户名、当前角色和退出按钮。
- 侧边栏根据当前角色显示一个工作台入口，本轮不展示未实现业务菜单。
- 主内容区域使用 `<router-view />`。
- 退出按钮调用 `authStore.logout()` 并跳转 `/login`。

### LoginView

**形态**：Vue SFC  
**包路径**：`frontend/src/views/LoginView.vue`  
**职责**：提供基础登录占位界面。

**表单字段**：

| 字段 | 类型 | 校验 |
|------|------|------|
| `username` | `string` | 必填 |
| `password` | `string` | 必填 |
| `role` | `UserRole` | 必填 |

**行为契约**：

- 默认角色为 `PATIENT`。
- 点击登录后调用 `authStore.login(form)`。
- 登录成功后跳转对应工作台。
- 使用 Element Plus 表单、输入框、选择器和按钮。

### 工作台占位页面

**形态**：Vue SFC  
**包路径**：`frontend/src/views/workspaces/*.vue`  
**职责**：展示各角色当前骨架状态和后续模块入口占位。

**页面契约**：

| 页面 | 标题 | 占位模块 |
|------|------|----------|
| PatientWorkspace | 患者工作台 | AI 预问诊、挂号、缴费、处方、病历 |
| DoctorWorkspace | 门诊医生工作台 | 候诊队列、初诊、AI 辅助、医嘱、处方、病历 |
| MedicalTechWorkspace | 医技工作台 | 检查任务、检验任务、AI 初步报告、结果录入 |
| PharmacyWorkspace | 药房工作台 | 待发药、发药确认、退药、库存 |
| AdminWorkspace | 管理工作台 | 科室、医生、药品、项目、模板、权限 |

## 错误处理

### 后端

- 参数校验错误由 `GlobalExceptionHandler` 转为 `Result<Void>`，HTTP 400，`code=VALIDATION_FAILED`。
- 业务异常由 `BusinessException` 携带的 `ErrorCode` 决定 HTTP 状态和响应码。
- 未预期异常转为 HTTP 500，`code=INTERNAL_ERROR`，不向前端暴露堆栈。
- 当前轮次没有真实鉴权过滤器，`UNAUTHORIZED` 与 `FORBIDDEN` 只作为后续模块和 JWT 工具的错误码预留。
- `traceId` 当前轮次可用 `UUID.randomUUID().toString()` 生成；后续可替换为日志 MDC。

### 前端

- Axios 响应拦截器只把成功响应的 `data` 交给调用方。
- 后端业务失败、网络失败和代理失败统一抛出 `Error`，消息可用于 Element Plus 提示。
- 401 错误清理登录态。
- 登录页本轮使用模拟登录，不因后端认证接口未实现而阻塞前端构建与演示。

## 行为契约

### 后端构建与启动

- 在 `/root/work/medicalhealth/backend` 执行 `mvn test` 应通过。
- 若环境 Maven 下载依赖成功，`mvn -q -DskipTests package` 应通过。
- dev/test profile 不连接真实 MySQL。
- `GET /api/health` 返回 `Result<Map<String,Object>>`，`code=SUCCESS`。
- `GET /api/info` 返回模块列表，其中必须包含 `common`、`auth`、`catalog`、`patient`、`registration`、`consultation`、`visit`、`order`、`treatment`、`payment`、`refund`、`medicaltech`、`prescription`、`pharmacy`、`medicalrecord`、`archive`、`ai`、`quality`。
- Knife4j 入口 `/doc.html` 和 OpenAPI JSON `/v3/api-docs` 在应用启动后可访问。

### 前端构建与启动

- 在 `/root/work/medicalhealth/frontend` 执行 `npm run type-check` 应通过。
- `npm run build` 应通过并生成 `dist`。
- `npm run dev` 默认监听 `5173`。
- 前端请求 `/api/**` 经 Vite proxy 转发至 `http://localhost:8080`。
- 未登录访问工作台路由跳转到 `/login`。
- 登录页选择不同角色后进入对应工作台。
- 刷新页面后从 localStorage 恢复登录态。

### 样式与交互

- 前端第一屏直接是登录或工作台，不做营销落地页。
- Element Plus 全局注册。
- 页面采用紧凑工作台风格：顶部栏、侧边栏、内容区。
- 工作台占位内容必须明确体现目标角色和后续业务入口，但不实现业务表单和流程。
- 文本不能溢出按钮或卡片容器，移动端宽度下布局应退化为单列。

## 依赖关系

### 后端内部依赖

- `HealthController` 和 `ApiInfoController` 依赖 `Result`。
- `GlobalExceptionHandler` 依赖 `Result`、`ErrorCode`、`BusinessException`。
- `CorsConfig` 依赖 `CorsProperties`。
- `JwtTokenProvider` 依赖 `JwtProperties` 和 `CurrentUser`。
- `WebMvcConfig` 依赖 `CurrentUserArgumentResolver`。
- 当前轮次业务模块包之间无运行时依赖，仅预留目录。

### 前端内部依赖

- `main.ts` 依赖 `App.vue`、router、Pinia、Element Plus、全局样式。
- `router/index.ts` 依赖 `useAuthStore` 和工作台页面组件。
- `http.ts` 依赖 `ApiResponse` 类型与 localStorage token。
- `AppLayout.vue` 依赖 `useAuthStore`、`NavigationItem` 类型和 Vue Router。
- `LoginView.vue` 依赖 `useAuthStore`、Element Plus 和 `LoginForm` 类型。

### 前后端联调依赖

- 前端开发代理路径 `/api` 对应后端 Controller 的 `/api` 前缀。
- 后端 CORS 允许 `http://localhost:5173`。
- 前后端统一响应结构以 `Result<T>` / `ApiResponse<T>` 对齐。
- JWT token 存储 key 为 `cloudclinic.token`，后续真实认证模块继续复用。

## README 契约

根目录 `README.md` 必须包含：

| 章节 | 内容 |
|------|------|
| 项目简介 | 智慧云脑诊疗平台教学项目，当前为基础工程骨架 |
| 目录结构 | `backend` 与 `frontend` 说明 |
| 后端启动 | `cd backend && mvn spring-boot:run`，默认端口 `8080` |
| 后端构建 | `mvn test` 与 `mvn -q -DskipTests package` |
| 前端启动 | `cd frontend && npm install && npm run dev`，默认端口 `5173` |
| 前端构建 | `npm run type-check` 与 `npm run build` |
| 配置项 | MySQL、JWT、CORS、AI 的主要环境变量或 YAML 节点 |
| API 文档 | `/doc.html` 与 `/v3/api-docs` |
| 当前边界 | 本轮仅骨架，真实业务、认证、数据库表和 AI 调用后续实现 |

## 验收标准

- `/root/work/medicalhealth/backend/pom.xml` 存在且声明任务要求的后端依赖。
- `/root/work/medicalhealth/backend/src/main/java/com/neusoft/cloudclinic/CloudClinicApplication.java` 存在。
- 后端 `common`、`auth`、`catalog`、`patient`、`registration`、`consultation`、`visit`、`order`、`treatment`、`payment`、`refund`、`medicaltech`、`prescription`、`pharmacy`、`medicalrecord`、`archive`、`ai`、`quality` 包路径存在。
- 后端统一响应、分页结构、全局异常、业务异常、CORS、OpenAPI、JWT 配置、当前用户上下文占位类型存在。
- 后端 dev/test profile 不依赖真实 MySQL 即可完成 `mvn test` 或 `mvn -q -DskipTests package`。
- `/root/work/medicalhealth/frontend/package.json` 存在且声明 Vue 3、TypeScript、Vite、Element Plus、Axios、Vue Router、Pinia。
- 前端路由、Pinia 登录态 store、Axios 实例、Element Plus 注册、基础布局、登录页、角色工作台占位和 Vite proxy 存在。
- 前端 `npm run type-check` 或 `npm run build` 通过。
- 根目录 `README.md` 存在并覆盖启动、构建、端口和配置说明。

## 修订说明（v1 r2)

| 审查意见 | 修改措施 |
|---------|---------|
| `backend/pom.xml` 未明确不受 Spring Boot BOM 管理的 Knife4j 与 JJWT 版本，可能导致 Maven 构建失败或版本兼容性由编码者猜测。 | 在「后端依赖与构建配置」中新增「后端依赖版本策略」，明确 `knife4j.version=4.5.0`、`jjwt.version=0.12.6`，要求 Knife4j starter 显式使用 `${knife4j.version}`，三个 JJWT 构件统一使用 `${jjwt.version}`，并说明 Spring Boot BOM 管理的依赖无需重复声明版本。 |
