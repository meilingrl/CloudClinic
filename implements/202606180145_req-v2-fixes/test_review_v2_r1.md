# 测试审查报告（v2 r1）

## 审查结果
REJECTED

## 发现
- **[严重]** `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/ApiGatewayDependencyIsolationTest.java` — 新增测试无法编译。`directDependency` 方法中对 `Optional<String>` 调用了不存在的 `contains(String)` 方法，导致 `mvn -pl api-gateway -Dtest=ApiGatewayDependencyIsolationTest test` 在 `testCompile` 阶段失败，测试套件无法运行，因而不能作为任何行为契约的有效验证。

## 修改要求（仅 REJECTED 时）
- `backend-services/api-gateway/src/test/java/com/neusoft/cloudclinic/gateway/ApiGatewayDependencyIsolationTest.java` 的 `directDependency` 方法需要修正 `Optional<String>` 的比较方式。当前代码：

  ```java
  .filter(dependency -> childText(dependency, "groupId").contains(groupId))
  .filter(dependency -> childText(dependency, "artifactId").contains(artifactId))
  ```

  编译失败，因为 JDK `Optional` 没有 `contains` 方法。应改为可编译且语义明确的比较，例如 `childText(...).filter(groupId::equals).isPresent()` 或 `childText(...).map(groupId::equals).orElse(false)`。修正后必须重新执行新增测试命令，确认至少 `mvn -pl api-gateway -Dtest=ApiGatewayDependencyIsolationTest test` 可以通过编译并实际运行测试。
