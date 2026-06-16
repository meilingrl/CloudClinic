# 设计审查报告（v2 r2）

## 审查结果
APPROVED

## 发现

- **[轻微]** SecurityAutoConfiguration 实现 WebMvcConfigurer，而 api-gateway 基于 WebFlux（Reactive），不使用 Spring MVC 的 DispatcherServlet 和 HandlerMethodArgumentResolver 体系。当 api-gateway 引入 common-lib-core 时，SecurityAutoConfiguration 会尝试注册 CurrentUserArgumentResolver，虽不会报错（WebFlux 忽略 WebMvcConfigurer），但属于无效配置。长期可考虑将 AutoConfiguration 拆分为 core（Provider Bean）和 mvc（ArgumentResolver）两个配置类，通过 @ConditionalOnWebApplication(type = Type.SERVLET) 隔离。当前不影响正确性，仅增加少量无用 Bean。

- **[轻微]** CurrentUserArgumentResolver.resolveArgument 中 token 解析失败返回 null，Controller 参数类型为 CurrentUserInfo 时 Spring 不会对 null 做额外处理，但业务代码若未做 null 检查将直接 NPE。设计声明"由调用方做 null 检查"是合理的，但可在 CurrentUserInfo 上补充 Javadoc 说明可空性，降低遗漏风险。不影响设计正确性。

- **[轻微]** CurrentUserHolder 使用普通 ThreadLocal。在异步 Servlet 请求处理（如 DeferredResult、CompletableFuture）场景下，ThreadLocal 会在线程切换后丢失。当前门诊流程未涉及异步 Servlet，暂不影响正确性，后续若引入需改用 InheritableThreadLocal 或 RequestContextListener。
