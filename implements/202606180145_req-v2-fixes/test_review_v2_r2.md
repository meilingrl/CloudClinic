# 测试审查报告（v2 r2）

## 审查结果
REJECTED

## 发现
- **[严重]** `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/ApiGatewayDependencyIsolationTest.java` — 新增测试在实际执行时失败，无法作为有效验证门禁。`swaggerUiComesOnlyFromDirectDependencyWithParentManagedVersion` 断言 Swagger UI artifact 只能出现一次，但 `effectiveClasspathArtifacts()` 将 `surefire.test.class.path` 与 `java.class.path` 直接拼接后不去重，同一个 `swagger-ui-5.32.2.jar` 会被计数两次，导致 `mvn -pl api-gateway -Dtest=ApiGatewayDependencyIsolationTest test` 失败。

## 修改要求（仅 REJECTED 时）
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/ApiGatewayDependencyIsolationTest.java` 第 97-100 行和第 127-135 行需要修正 classpath artifact 采集与唯一性判断。当前测试把 Surefire 提供的 `surefire.test.class.path` 和 JVM 的 `java.class.path` 混合统计，未按实际路径或 artifact 去重，导致同一 jar 由运行器重复暴露时被误判为重复依赖。应改为基于单一权威 classpath 来源检查，或在合并后先按绝对路径去重，再按 artifact/version 验证；修正后必须重新执行 `mvn -pl api-gateway -Dtest=ApiGatewayDependencyIsolationTest test`，确认新增测试可稳定通过并能真实检出多版本 Swagger UI。

执行验证结果：

```text
mvn -pl api-gateway -Dtest=ApiGatewayDependencyIsolationTest test
Tests run: 4, Failures: 1, Errors: 0, Skipped: 0
ApiGatewayDependencyIsolationTest.swaggerUiComesOnlyFromDirectDependencyWithParentManagedVersion
actual: ["swagger-ui-5.32.2.jar", "swagger-ui-5.32.2.jar"]
expected: ["swagger-ui-5.32.2.jar"]
```
