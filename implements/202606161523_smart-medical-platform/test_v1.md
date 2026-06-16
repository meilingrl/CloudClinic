# 测试报告（v1）

## 概述
基于详细设计的行为契约，为 common-lib-core 模块 8 个 Java 类型编写了单元测试。测试基于公开接口行为，不依赖实现细节。

## 测试文件清单

| 测试文件 | 被测类型 | 用例数 |
|---------|---------|--------|
| `common-lib-core/src/test/java/com/neusoft/cloudclinic/common/api/ResultTest.java` | Result\<T\> | 14 |
| `common-lib-core/src/test/java/com/neusoft/cloudclinic/common/api/ErrorCodeTest.java` | ErrorCode | 4 |
| `common-lib-core/src/test/java/com/neusoft/cloudclinic/common/api/ErrorDetailTest.java` | ErrorDetail | 3 |
| `common-lib-core/src/test/java/com/neusoft/cloudclinic/common/api/PageResultTest.java` | PageResult\<T\> | 10 |
| `common-lib-core/src/test/java/com/neusoft/cloudclinic/common/api/PageRequestTest.java` | PageRequest | 8 |
| `common-lib-core/src/test/java/com/neusoft/cloudclinic/common/exception/BusinessExceptionTest.java` | BusinessException | 10 |
| `common-lib-core/src/test/java/com/neusoft/cloudclinic/common/exception/GlobalExceptionHandlerTest.java` | GlobalExceptionHandler | 11 |
| `common-lib-core/src/test/java/com/neusoft/cloudclinic/common/config/OpenApiConfigTest.java` | OpenApiConfig | 3 |
| `common-lib-core/src/test/java/com/neusoft/cloudclinic/common/config/JacksonConfigTest.java` | JacksonConfig | 5 |

## 覆盖维度说明

### 正常路径
- Result.success/failure 各工厂方法的字段正确性
- ErrorCode.code()/message()/httpStatus() 返回值
- ErrorDetail.of() 工厂方法字段赋值
- PageResult.of() 正常参数赋值
- PageRequest 默认值和 getter/setter
- BusinessException 三种构造函数的字段赋值
- GlobalExceptionHandler 各 handler 的 HTTP 状态码和 Result 结构
- OpenApiConfig bean 的 title/version/description
- JacksonConfig 的序列化格式、特性开关

### 边界条件
- PageResult.of() items=null → 空List
- PageResult.of() page/size/total 的下界保护（0、负数）
- Result.success(null) data 为 null
- ErrorDetail 字段为 null
- GlobalExceptionHandler 字段错误为空时回退到默认消息

### 错误路径
- GlobalExceptionHandler.handleException() 不暴露异常消息，固定返回 INTERNAL_ERROR
- GlobalExceptionHandler.handleHttpMessageNotReadable() 返回 "请求体无法解析"

### 状态交互
- Result.success 和 failure 产生不同 traceId
- BusinessException 有 ErrorDetail 时 GlobalExceptionHandler 走 failureWithDetail 路径
- BusinessException 无 ErrorDetail 时走 failure 路径

## 行为契约覆盖

| 行为契约 | 对应用例 |
|---------|---------|
| Result.success() code="SUCCESS"，message="操作成功" | ResultTest.SuccessWithData |
| Result.failure() data 永远为 null | ResultTest.FailureWithErrorCode |
| ErrorCode.code() 返回枚举名称 | ErrorCodeTest.codeReturnsEnumName |
| PageResult.of() items 空安全、total/page/size 下界保护 | PageResultTest.StaticFactory |
| PageRequest 默认 page=1, size=20, sortDirection="ASC" | PageRequestTest.Defaults |
| BusinessException 不可变 | BusinessExceptionTest.Immutability |
| GlobalExceptionHandler 字段错误格式 fieldName: defaultMessage，多个用 ; 连接 | GlobalExceptionHandlerTest.HandleMethodArgumentNotValid |
| GlobalExceptionHandler 约束违反格式 propertyPath: message | GlobalExceptionHandlerTest.HandleConstraintViolation |
| JacksonConfig ObjectMapper 为 @Primary | JacksonConfigTest.beanIsPrimary |
