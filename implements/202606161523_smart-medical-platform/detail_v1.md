# 详细设计（v1）

## 概述

创建 Maven 多模块父工程 `backend-services/` 及 `common-lib-core`、`common-lib` 两个模块。common-lib-core 包含 api、exception、config 三个包的公共组件，无 JPA 依赖，可被 api-gateway（WebFlux）安全引用；common-lib 继承 common-lib-core 并额外依赖 JPA。本任务只产出第一批公共组件（api/exception/config 包），不含 security、domain/event 包。

## 文件规划

| 文件路径 | 操作 | 职责 |
|---------|------|------|
| `backend-services/pom.xml` | 新建 | 父POM，继承 spring-boot-starter-parent:3.5.15，管理 BOM 和插件 |
| `backend-services/common-lib-core/pom.xml` | 新建 | common-lib-core 模块 POM，无 JPA 依赖 |
| `backend-services/common-lib/pom.xml` | 新建 | common-lib 模块 POM，继承 core 并添加 JPA 依赖 |
| `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/api/Result.java` | 新建 | 统一响应结构 |
| `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/api/ErrorCode.java` | 新建 | 错误码枚举 |
| `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/api/PageResult.java` | 新建 | 分页响应 |
| `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/api/PageRequest.java` | 新建 | 分页请求基类 |
| `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/api/ErrorDetail.java` | 新建 | 错误详情嵌套对象 |
| `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/exception/BusinessException.java` | 新建 | 业务异常 |
| `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/exception/GlobalExceptionHandler.java` | 新建 | 全局异常处理器 |
| `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/config/OpenApiConfig.java` | 新建 | Knife4j 公共配置 |
| `backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/config/JacksonConfig.java` | 新建 | Jackson 统一配置 |

## 类型定义

### Result\<T\>
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.common.api`  
**职责**：统一 API 响应封装，含 code、message、data、traceId、timestamp、error 嵌套对象

```java
public class Result<T> {
    private String code;
    private String message;
    private T data;
    private String traceId;
    private Instant timestamp;
    private ErrorDetail error;
}
```

**公开接口**：
- `static <T> Result<T> success(T data)` — 成功响应，code="SUCCESS"，message="操作成功"
- `static <T> Result<T> success(String message, T data)` — 成功响应，自定义 message
- `static <T> Result<T> failure(ErrorCode errorCode)` — 失败响应，使用 errorCode 的 code 和 message
- `static <T> Result<T> failure(ErrorCode errorCode, String message)` — 失败响应，自定义 message
- `static <T> Result<T> failureWithDetail(ErrorCode errorCode, String message, ErrorDetail errorDetail)` — 含 ErrorDetail 子对象的失败响应

**构造方式**：私有构造函数，通过静态工厂方法创建  
**类型关系**：无继承，组合 ErrorDetail

### ErrorDetail
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.common.api`  
**职责**：错误详情嵌套对象，承载 service/stage/reason/retryable/requiredAction

```java
public class ErrorDetail {
    private String service;
    private String stage;
    private String reason;
    private boolean retryable;
    private String requiredAction;
}
```

**公开接口**：
- `static ErrorDetail of(String service, String stage, String reason, boolean retryable, String requiredAction)` — 静态工厂
- getter 方法

**构造方式**：私有构造函数，通过静态工厂方法创建  
**类型关系**：无继承，被 Result 组合

### ErrorCode
**形态**：enum  
**包路径**：`com.neusoft.cloudclinic.common.api`  
**职责**：全局错误码枚举，每个错误码含 HttpStatus + message

```java
public enum ErrorCode {
    AUTH_REQUIRED(HttpStatus.UNAUTHORIZED, "未登录或登录已过期"),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "令牌已过期"),
    TOKEN_REVOKED(HttpStatus.UNAUTHORIZED, "令牌已撤销"),
    PERMISSION_VERSION_EXPIRED(HttpStatus.UNAUTHORIZED, "权限版本已过期"),
    ROLE_SWITCH_REQUIRED(HttpStatus.UNAUTHORIZED, "需要切换角色"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "无权访问"),
    SERVICE_AUTH_REQUIRED(HttpStatus.UNAUTHORIZED, "服务认证缺失"),
    SERVICE_SCOPE_DENIED(HttpStatus.FORBIDDEN, "服务权限不足"),
    SERVICE_TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "服务令牌已过期"),
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "参数校验失败"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "资源不存在"),
    STATE_CONFLICT(HttpStatus.CONFLICT, "当前状态不允许该操作"),
    IDEMPOTENCY_REPLAY(HttpStatus.CONFLICT, "幂等重放"),
    DOWNSTREAM_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "下游服务不可用"),
    AI_DEGRADED(HttpStatus.SERVICE_UNAVAILABLE, "AI 服务降级"),
    EVENT_PENDING(HttpStatus.ACCEPTED, "事件处理中"),
    CAPABILITY_NOT_READY(HttpStatus.SERVICE_UNAVAILABLE, "该能力尚未进入当前实施阶段"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "系统内部错误");
}
```

**公开接口**：
- `String code()` — 返回枚举名称
- `String message()` — 返回描述消息
- `HttpStatus httpStatus()` — 返回对应 HTTP 状态码

**构造方式**：枚举常量  
**类型关系**：无继承，被 BusinessException 和 Result 引用

### PageResult\<T\>
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.common.api`  
**职责**：分页响应封装

```java
public class PageResult<T> {
    private List<T> items;
    private int page;
    private int size;
    private long total;
}
```

**公开接口**：
- `static <T> PageResult<T> of(List<T> items, long total, int page, int size)` — 静态工厂，空安全
- getter 方法

**构造方式**：私有构造函数，通过静态工厂方法创建  
**类型关系**：无继承

### PageRequest
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.common.api`  
**职责**：分页请求基类，含 page/size/sortBy/sortDirection

```java
public class PageRequest {
    private int page = 1;
    private int size = 20;
    private String sortBy;
    private String sortDirection = "ASC";
}
```

**公开接口**：
- getter/setter 方法
- `org.springframework.data.domain.Pageable toPageable()` — 转换为 Spring Data Pageable（注意：此方法仅在 common-lib 中可用，因 common-lib-core 无 JPA 依赖；在 common-lib-core 中不提供此方法）

**构造方式**：默认构造函数  
**类型关系**：无继承

> **设计决策**：PageRequest 在 common-lib-core 中定义为基础 DTO（仅含 page/size/sortBy/sortDirection 字段和 getter/setter），不引入 `org.springframework.data.domain.Pageable` 依赖。common-lib 模块后续可在 domain 包中扩展带 `toPageable()` 的子类或工具方法。

### BusinessException
**形态**：class  
**包路径**：`com.neusoft.cloudclinic.common.exception`  
**职责**：业务异常，携带 ErrorCode + detailMessage + ErrorDetail

```java
public class BusinessException extends RuntimeException {
    private final ErrorCode errorCode;
    private final String detailMessage;
    private final ErrorDetail errorDetail;
}
```

**公开接口**：
- `BusinessException(ErrorCode errorCode)` — 仅 errorCode，detailMessage 取 errorCode.message()，errorDetail 为 null
- `BusinessException(ErrorCode errorCode, String detailMessage)` — 自定义消息，errorDetail 为 null
- `BusinessException(ErrorCode errorCode, String detailMessage, ErrorDetail errorDetail)` — 完整构造
- `ErrorCode getErrorCode()`
- `String getDetailMessage()`
- `ErrorDetail getErrorDetail()`

**构造方式**：公开构造函数  
**类型关系**：继承 RuntimeException，组合 ErrorCode 和 ErrorDetail

### GlobalExceptionHandler
**形态**：class（@RestControllerAdvice）  
**包路径**：`com.neusoft.cloudclinic.common.exception`  
**职责**：全局异常处理，统一返回 Result 结构

```java
@RestControllerAdvice
public class GlobalExceptionHandler
```

**公开接口**（@ExceptionHandler 方法）：
- `ResponseEntity<Result<Void>> handleBusinessException(BusinessException ex)` — 从 BusinessException 取 ErrorCode，若 errorDetail 非空则调用 `Result.failureWithDetail()`，否则调用 `Result.failure()`
- `ResponseEntity<Result<Void>> handleMethodArgumentNotValid(MethodArgumentNotValidException ex)` — 拼接字段错误，返回 VALIDATION_FAILED
- `ResponseEntity<Result<Void>> handleConstraintViolation(ConstraintViolationException ex)` — 拼接约束违反，返回 VALIDATION_FAILED
- `ResponseEntity<Result<Void>> handleHttpMessageNotReadable(HttpMessageNotReadableException ex)` — 返回 VALIDATION_FAILED，message="请求体无法解析"
- `ResponseEntity<Result<Void>> handleException(Exception ex)` — 返回 INTERNAL_ERROR，不暴露异常消息

**构造方式**：Spring 自动扫描  
**类型关系**：无继承

### OpenApiConfig
**形态**：class（@Configuration）  
**包路径**：`com.neusoft.cloudclinic.common.config`  
**职责**：Knife4j/OpenAPI 公共配置，提供 OpenAPI bean

```java
@Configuration
public class OpenApiConfig
```

**公开接口**：
- `@Bean OpenAPI cloudClinicOpenAPI()` — 返回基础 OpenAPI 实例，title="智慧云脑诊疗平台 API"，version="0.0.1"，description="智慧云脑诊疗平台 API 文档"

> **设计决策**：common-lib-core 只提供 OpenAPI bean 定义。各业务服务在自己的 config 包中定义 `GroupedOpenApi` bean，因为分组路径因服务而异，不适合在公共 lib 中统一配置。原单体骨架中的 `commonApi()`、`authApi()`、`businessApi()` 分组不放入 common-lib-core。

### JacksonConfig
**形态**：class（@Configuration）  
**包路径**：`com.neusoft.cloudclinic.common.config`  
**职责**：Jackson ObjectMapper 统一配置

```java
@Configuration
public class JacksonConfig
```

**公开接口**：
- `@Bean ObjectMapper objectMapper()` — 配置并返回 ObjectMapper，包含以下 6 项配置：
  1. `registerModule(new JavaTimeModule())` — 注册 JavaTimeModule
  2. `configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)` — 禁用时间戳格式
  3. LocalDateTime 序列化格式 `yyyy-MM-dd'T'HH:mm:ss`（通过 `JavaTimeModule` 上设置 `LocalDateTimeSerializer`）
  4. LocalDate 序列化格式 `yyyy-MM-dd`（通过 `JavaTimeModule` 上设置 `LocalDateSerializer`）
  5. `setSerializationInclusion(JsonInclude.Include.NON_NULL)` — 全局空值策略 NON_NULL
  6. `configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false)` — 禁用 FAIL_ON_EMPTY_BEANS

**构造方式**：Spring 自动扫描  
**类型关系**：无继承

## 错误处理

- 业务异常统一使用 `BusinessException`，携带 `ErrorCode` + 可选 `detailMessage` + 可选 `ErrorDetail`
- `GlobalExceptionHandler` 捕获所有异常类型并转换为 `Result<Void>` 统一响应结构
- BusinessException 中若有 ErrorDetail，通过 `Result.failureWithDetail()` 返回含 error 子对象的响应
- 通用 Exception 处理不暴露异常堆栈信息，固定返回 INTERNAL_ERROR

## 行为契约

- `Result.success()` 的 code 固定为 "SUCCESS"，traceId 由 `UUID.randomUUID()` 生成，timestamp 为 `Instant.now()`
- `Result.failure()` 的 traceId 同上；data 永远为 null
- `ErrorCode.code()` 返回枚举名称字符串
- `PageResult.of()` 保证 items 非 null（null 转为空 List）、total/page/size 有下界保护
- `PageRequest` 默认 page=1, size=20, sortDirection="ASC"
- `BusinessException` 不可变：errorCode、detailMessage、errorDetail 均为 final
- `GlobalExceptionHandler` 对 MethodArgumentNotValidException 的字段错误格式为 `fieldName: defaultMessage`，多个用 `; ` 连接
- `GlobalExceptionHandler` 对 ConstraintViolationException 的格式为 `propertyPath: message`，多个用 `; ` 连接
- `JacksonConfig` 的 ObjectMapper bean 为 `@Primary`，确保覆盖 Spring Boot 自动配置

## 依赖关系

### Maven 依赖关系

```
spring-boot-starter-parent:3.5.15
  └── backend-services (pom)
        ├── common-lib-core (jar)
        │     ├── spring-boot-starter-web
        │     ├── spring-boot-starter-validation
        │     ├── lombok
        │     ├── knife4j-openapi3-jakarta-spring-boot-starter:4.5.0
        │     └── spring-boot-starter-test
        └── common-lib (jar)
              ├── common-lib-core (同版本)
              └── spring-boot-starter-data-jpa
```

### 父POM dependencyManagement

| 依赖 | 版本 | 说明 |
|------|------|------|
| spring-cloud-dependencies | 2025.0.3 | BOM import, type=pom, scope=import |
| spring-ai-bom | 1.1.8 | BOM import, type=pom, scope=import |
| knife4j-openapi3-jakarta-spring-boot-starter | 4.5.0 | 第三方版本管理 |
| jjwt-api | 0.12.6 | 第三方版本管理 |
| jjwt-impl | 0.12.6 | 第三方版本管理，scope=runtime |
| jjwt-jackson | 0.12.6 | 第三方版本管理，scope=runtime |

### 父POM Maven Enforcer 配置

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-enforcer-plugin</artifactId>
    <executions>
        <execution>
            <id>enforce-versions</id>
            <goals><goal>enforce</goal></goals>
            <configuration>
                <rules>
                    <requireJavaVersion>
                        <version>[17,18)</version>
                    </requireJavaVersion>
                    <dependencyConvergence/>
                    <requireUpperBoundDeps/>
                </rules>
            </configuration>
        </execution>
    </executions>
</plugin>
```

### 类型依赖关系

```
ErrorCode ←── BusinessException ←── GlobalExceptionHandler
    ↑                ↑
    └── Result ←─────┘
         ↑
    ErrorDetail
```

- `Result` 依赖 `ErrorCode`（failure 工厂方法）和 `ErrorDetail`（failureWithDetail 工厂方法）
- `BusinessException` 依赖 `ErrorCode` 和 `ErrorDetail`
- `GlobalExceptionHandler` 依赖 `BusinessException`、`ErrorCode`、`Result`

### 暴露给后续任务的公开接口

- `Result<T>` — 所有 Controller 的返回类型
- `ErrorCode` — 所有服务异常抛出和错误响应的枚举来源
- `ErrorDetail` — 需要携带详细错误信息时的嵌套对象
- `PageResult<T>` — 分页接口返回类型
- `PageRequest` — 分页请求基类
- `BusinessException` — 所有服务抛出业务异常的基类
- `GlobalExceptionHandler` — 所有服务自动生效的全局异常处理
- `OpenApiConfig` — 所有服务共享的 OpenAPI 基础配置
- `JacksonConfig` — 所有服务共享的 Jackson 序列化配置
