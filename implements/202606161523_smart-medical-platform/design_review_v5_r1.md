# 设计审查报告（v5 r1）

## 审查结果
REJECTED

## 发现
- **[一般]** `SecurityMvcSupportAutoConfiguration.currentUserWebMvcConfigurer(...)` 的返回类型是 `Object`，仅说明“运行期动态代理对象”。Spring MVC 通过 `List<WebMvcConfigurer>` 发现并注册配置器时，bean 的可见类型必须能被容器稳定识别；仅靠 `Object` 返回值不足以保证该 bean 会进入 `DelegatingWebMvcConfiguration#setConfigurers(...)`，一旦未被识别，`@CurrentUser` 参数解析器就不会在 MVC 服务中生效。

## 修改要求
- 将 MVC 配置器的注册方式改成容器可稳定发现的形式，确保 `CurrentUserArgumentResolver` 必定进入 `WebMvcConfigurer` 链路。可选方向包括：显式暴露可识别的 `WebMvcConfigurer` bean、用 `FactoryBean`/`ImportBeanDefinitionRegistrar` 注册实际类型，或改为仅在 MVC 场景下使用独立配置类。
