# 代码审查报告（v5 r1）

## 审查结果
REJECTED

## 发现
- **[一般]** `backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/openapi/DocHtmlController.java`、`backend-services/api-gateway/pom.xml` — `/doc.html` 入口跳转到 `/swagger-ui/index.html?configUrl=/v3/api-docs/swagger-config`，但 `api-gateway` 没有引入 `springdoc`、Knife4j WebFlux UI 或任何 `webjars` 静态 UI 依赖，也没有自带对应静态资源，导致设计要求的 WebFlux 兼容文档入口实际不可用。

## 修改要求（仅 REJECTED 时）
- `backend-services/api-gateway/src/main/java/com/neusoft/cloudclinic/gateway/openapi/DocHtmlController.java:13` 与 `backend-services/api-gateway/pom.xml:18`：当前 controller 只返回 302 到 `/swagger-ui/index.html`，但模块依赖树中没有 `org.springdoc:*`、`com.github.xiaoymin:*` 或 `org.webjars:*`，`src/main/resources` 也只有 `application.yml`。这不满足详细设计中“提供 `/doc.html` 入口，返回 Knife4j WebFlux 兼容 UI 静态资源地址，或转发到 classpath 静态资源中的 `doc.html`”以及“`api-gateway` 依赖 Knife4j UI 静态资源或 WebFlux 兼容 OpenAPI 依赖”的要求。应补充 WebFlux 兼容的 Swagger/Knife4j UI 静态资源依赖，或在网关模块提供实际可访问的 `doc.html`/静态资源，并增加集成测试覆盖 `/doc.html` 跳转目标或转发目标可访问。

