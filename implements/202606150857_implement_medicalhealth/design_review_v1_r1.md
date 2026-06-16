# 设计审查报告（v1 r1）

## 审查结果
REJECTED

## 发现

- **[一般]** — `backend/pom.xml` 的设计没有为不受 Spring Boot BOM 管理的关键依赖指定版本，尤其是 `com.github.xiaoymin:knife4j-openapi3-jakarta-spring-boot-starter` 与 `io.jsonwebtoken:*`。这些依赖若不显式声明版本，Maven 构建会直接失败；若由编码者临时猜测版本，也可能选到与 Spring Boot 3/Jakarta 不兼容的版本。

## 修改要求（仅 REJECTED 时）

- 补充后端 Maven 依赖版本策略：明确 Knife4j OpenAPI3 Jakarta starter 与 JJWT 三个构件的可用版本，最好通过 `<properties>` 统一声明，例如 `knife4j.version`、`jjwt.version`，并说明三项 JJWT 依赖使用同一版本。修订后应保证编码者无需猜测即可写出可解析、可编译的 `pom.xml`。
