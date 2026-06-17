# 设计审查报告（v6 r4）

## 审查结果
REJECTED

## 发现
- **[一般]** — `AuthClientProperties` 仅定义为 `@ConfigurationProperties(prefix = "services.auth")`，但设计没有要求在启动类或配置类中通过 `@EnableConfigurationProperties(AuthClientProperties.class)` / `@ConfigurationPropertiesScan` 注册该属性类，也没有要求在类上声明 `@Component`。`AuthServiceClientConfig` 又依赖该配置生成 `RestClient` baseUrl。按当前规格实现时，Spring 容器不会创建 `AuthClientProperties` bean，`catalog-service` 启动会因依赖缺失失败，内部 auth-service 客户端也无法配置。

## 修改要求（仅 REJECTED 时）
- 对 `AuthClientProperties` 的注册方式作出明确设计：例如在 `CatalogServiceApplication` 增加 `@EnableConfigurationProperties(AuthClientProperties.class)`，或新增配置类负责 `@EnableConfigurationProperties`，或使用项目接受的等价注册方式。同步在测试设计中覆盖默认 `services.auth.base-url=http://auth-service:8101` 可绑定并能注入 `AuthServiceClientConfig`。
