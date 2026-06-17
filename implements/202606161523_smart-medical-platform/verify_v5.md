# 验证报告（v5）

## 结果
PASSED

## 统计
- 通过：486
- 失败：0

## 测试执行日志

```bash
cd /root/work/backend-services
mvn -q -pl common-lib-core,auth-service,api-gateway -am test
```

```text
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T08:17:33.545Z  INFO 150519 --- [auth-service] [           main] c.n.c.a.c.InternalAuthControllerTest     : Starting InternalAuthControllerTest using Java 17.0.19 with PID 150519 (started by root in /root/work/backend-services/auth-service)
2026-06-17T08:17:33.548Z  INFO 150519 --- [auth-service] [           main] c.n.c.a.c.InternalAuthControllerTest     : No active profile set, falling back to 1 default profile: "default"
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
2026-06-17T08:17:35.400Z  WARN 150519 --- [auth-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: da483efe-8a4a-4719-ae2d-7a552a8fa0e0

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-17T08:17:35.408Z  INFO 150519 --- [auth-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-17T08:17:35.565Z  INFO 150519 --- [auth-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-17T08:17:35.566Z  INFO 150519 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-17T08:17:35.568Z  INFO 150519 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-06-17T08:17:35.601Z  INFO 150519 --- [auth-service] [           main] c.n.c.a.c.InternalAuthControllerTest     : Started InternalAuthControllerTest in 2.411 seconds (process running for 3.295)

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T08:17:36.142Z  INFO 150519 --- [auth-service] [           main] c.n.c.a.controller.AuthControllerTest    : Starting AuthControllerTest using Java 17.0.19 with PID 150519 (started by root in /root/work/backend-services/auth-service)
2026-06-17T08:17:36.143Z  INFO 150519 --- [auth-service] [           main] c.n.c.a.controller.AuthControllerTest    : No active profile set, falling back to 1 default profile: "default"
2026-06-17T08:17:36.446Z  WARN 150519 --- [auth-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 004a9adf-c42e-49d4-903d-5971bfed086e

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-17T08:17:36.449Z  INFO 150519 --- [auth-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-17T08:17:36.467Z  INFO 150519 --- [auth-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-17T08:17:36.467Z  INFO 150519 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-17T08:17:36.467Z  INFO 150519 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
2026-06-17T08:17:36.475Z  INFO 150519 --- [auth-service] [           main] c.n.c.a.controller.AuthControllerTest    : Started AuthControllerTest in 0.38 seconds (process running for 4.169)

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T08:17:36.685Z  INFO 150519 --- [auth-service] [           main] c.n.c.a.config.AuthSecurityConfigTest    : Starting AuthSecurityConfigTest using Java 17.0.19 with PID 150519 (started by root in /root/work/backend-services/auth-service)
2026-06-17T08:17:36.686Z  INFO 150519 --- [auth-service] [           main] c.n.c.a.config.AuthSecurityConfigTest    : No active profile set, falling back to 1 default profile: "default"
2026-06-17T08:17:37.167Z  WARN 150519 --- [auth-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 144341a3-5a5e-43b5-9133-3aeb21ef8cdc

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-17T08:17:37.168Z  INFO 150519 --- [auth-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-17T08:17:37.272Z  INFO 150519 --- [auth-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-17T08:17:37.273Z  INFO 150519 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-17T08:17:37.274Z  INFO 150519 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-06-17T08:17:37.285Z  INFO 150519 --- [auth-service] [           main] c.n.c.a.config.AuthSecurityConfigTest    : Started AuthSecurityConfigTest in 0.63 seconds (process running for 4.98)

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T08:17:40.264Z  INFO 150651 --- [api-gateway] [           main] c.n.c.g.ws.SessionControlWebSocketTest   : Starting SessionControlWebSocketTest using Java 17.0.19 with PID 150651 (started by root in /root/work/backend-services/api-gateway)
2026-06-17T08:17:40.267Z  INFO 150651 --- [api-gateway] [           main] c.n.c.g.ws.SessionControlWebSocketTest   : No active profile set, falling back to 1 default profile: "default"
2026-06-17T08:17:41.686Z  INFO 150651 --- [api-gateway] [           main] o.s.cloud.context.scope.GenericScope     : BeanFactory id=6fec51e5-08d3-32b1-9d93-789b9dc8f318
2026-06-17T08:17:43.046Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [After]
2026-06-17T08:17:43.047Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Before]
2026-06-17T08:17:43.047Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Between]
2026-06-17T08:17:43.047Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Cookie]
2026-06-17T08:17:43.047Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Header]
2026-06-17T08:17:43.047Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Host]
2026-06-17T08:17:43.047Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Method]
2026-06-17T08:17:43.047Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Path]
2026-06-17T08:17:43.047Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Query]
2026-06-17T08:17:43.047Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [ReadBody]
2026-06-17T08:17:43.047Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [RemoteAddr]
2026-06-17T08:17:43.047Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [XForwardedRemoteAddr]
2026-06-17T08:17:43.047Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Weight]
2026-06-17T08:17:43.047Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [CloudFoundryRouteService]
2026-06-17T08:17:43.301Z  INFO 150651 --- [api-gateway] [           main] o.s.b.a.e.web.EndpointLinksResolver      : Exposing 1 endpoint beneath base path '/actuator'
2026-06-17T08:17:43.647Z  INFO 150651 --- [api-gateway] [           main] o.s.b.web.embedded.netty.NettyWebServer  : Netty started on port 38153 (http)
2026-06-17T08:17:43.737Z  INFO 150651 --- [api-gateway] [           main] c.n.c.g.ws.SessionControlWebSocketTest   : Started SessionControlWebSocketTest in 3.857 seconds (process running for 5.059)
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T08:17:45.328Z  INFO 150651 --- [api-gateway] [           main] c.n.c.gateway.RouteConfigurationTest     : Starting RouteConfigurationTest using Java 17.0.19 with PID 150651 (started by root in /root/work/backend-services/api-gateway)
2026-06-17T08:17:45.329Z  INFO 150651 --- [api-gateway] [           main] c.n.c.gateway.RouteConfigurationTest     : No active profile set, falling back to 1 default profile: "default"
2026-06-17T08:17:46.122Z  INFO 150651 --- [api-gateway] [           main] o.s.cloud.context.scope.GenericScope     : BeanFactory id=974adb3a-c7ce-3f03-97fa-5ac071e61fe3
2026-06-17T08:17:46.449Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [After]
2026-06-17T08:17:46.449Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Before]
2026-06-17T08:17:46.449Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Between]
2026-06-17T08:17:46.449Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Cookie]
2026-06-17T08:17:46.449Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Header]
2026-06-17T08:17:46.449Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Host]
2026-06-17T08:17:46.449Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Method]
2026-06-17T08:17:46.450Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Path]
2026-06-17T08:17:46.450Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Query]
2026-06-17T08:17:46.450Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [ReadBody]
2026-06-17T08:17:46.450Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [RemoteAddr]
2026-06-17T08:17:46.450Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [XForwardedRemoteAddr]
2026-06-17T08:17:46.451Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Weight]
2026-06-17T08:17:46.451Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [CloudFoundryRouteService]
2026-06-17T08:17:46.527Z  INFO 150651 --- [api-gateway] [           main] o.s.b.a.e.web.EndpointLinksResolver      : Exposing 1 endpoint beneath base path '/actuator'
2026-06-17T08:17:46.589Z  INFO 150651 --- [api-gateway] [           main] o.s.b.web.embedded.netty.NettyWebServer  : Netty started on port 46785 (http)
2026-06-17T08:17:46.650Z  INFO 150651 --- [api-gateway] [           main] c.n.c.gateway.RouteConfigurationTest     : Started RouteConfigurationTest in 1.439 seconds (process running for 7.975)

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T08:17:46.942Z  INFO 150651 --- [api-gateway] [           main] c.n.c.g.openapi.DocHtmlControllerTest    : Starting DocHtmlControllerTest using Java 17.0.19 with PID 150651 (started by root in /root/work/backend-services/api-gateway)
2026-06-17T08:17:46.942Z  INFO 150651 --- [api-gateway] [           main] c.n.c.g.openapi.DocHtmlControllerTest    : No active profile set, falling back to 1 default profile: "default"
2026-06-17T08:17:47.259Z  INFO 150651 --- [api-gateway] [           main] o.s.cloud.context.scope.GenericScope     : BeanFactory id=49eeccf0-e838-30b7-8078-8f68cb03b3e8
2026-06-17T08:17:47.407Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [After]
2026-06-17T08:17:47.407Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Before]
2026-06-17T08:17:47.407Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Between]
2026-06-17T08:17:47.407Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Cookie]
2026-06-17T08:17:47.407Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Header]
2026-06-17T08:17:47.407Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Host]
2026-06-17T08:17:47.407Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Method]
2026-06-17T08:17:47.407Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Path]
2026-06-17T08:17:47.407Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Query]
2026-06-17T08:17:47.407Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [ReadBody]
2026-06-17T08:17:47.407Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [RemoteAddr]
2026-06-17T08:17:47.407Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [XForwardedRemoteAddr]
2026-06-17T08:17:47.407Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Weight]
2026-06-17T08:17:47.408Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [CloudFoundryRouteService]
2026-06-17T08:17:47.463Z  INFO 150651 --- [api-gateway] [           main] o.s.b.a.e.web.EndpointLinksResolver      : Exposing 1 endpoint beneath base path '/actuator'
2026-06-17T08:17:47.556Z  INFO 150651 --- [api-gateway] [           main] o.s.b.web.embedded.netty.NettyWebServer  : Netty started on port 38839 (http)
2026-06-17T08:17:47.596Z  INFO 150651 --- [api-gateway] [           main] c.n.c.g.openapi.DocHtmlControllerTest    : Started DocHtmlControllerTest in 0.692 seconds (process running for 8.921)

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T08:17:47.778Z  INFO 150651 --- [api-gateway] [           main] c.n.c.g.NotificationWebSocketAuthTest    : Starting NotificationWebSocketAuthTest using Java 17.0.19 with PID 150651 (started by root in /root/work/backend-services/api-gateway)
2026-06-17T08:17:47.778Z  INFO 150651 --- [api-gateway] [           main] c.n.c.g.NotificationWebSocketAuthTest    : No active profile set, falling back to 1 default profile: "default"
2026-06-17T08:17:48.082Z  INFO 150651 --- [api-gateway] [           main] o.s.cloud.context.scope.GenericScope     : BeanFactory id=49eeccf0-e838-30b7-8078-8f68cb03b3e8
2026-06-17T08:17:48.218Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [After]
2026-06-17T08:17:48.219Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Before]
2026-06-17T08:17:48.219Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Between]
2026-06-17T08:17:48.219Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Cookie]
2026-06-17T08:17:48.219Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Header]
2026-06-17T08:17:48.219Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Host]
2026-06-17T08:17:48.219Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Method]
2026-06-17T08:17:48.219Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Path]
2026-06-17T08:17:48.219Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Query]
2026-06-17T08:17:48.219Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [ReadBody]
2026-06-17T08:17:48.219Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [RemoteAddr]
2026-06-17T08:17:48.219Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [XForwardedRemoteAddr]
2026-06-17T08:17:48.219Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Weight]
2026-06-17T08:17:48.219Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [CloudFoundryRouteService]
2026-06-17T08:17:48.274Z  INFO 150651 --- [api-gateway] [           main] o.s.b.a.e.web.EndpointLinksResolver      : Exposing 1 endpoint beneath base path '/actuator'
2026-06-17T08:17:48.329Z  INFO 150651 --- [api-gateway] [           main] o.s.b.web.embedded.netty.NettyWebServer  : Netty started on port 35239 (http)
2026-06-17T08:17:48.344Z  INFO 150651 --- [api-gateway] [           main] c.n.c.g.NotificationWebSocketAuthTest    : Started NotificationWebSocketAuthTest in 0.612 seconds (process running for 9.668)

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T08:17:48.936Z  INFO 150651 --- [api-gateway] [           main] c.n.c.g.SseStreamAccessTokenBypassTest   : Starting SseStreamAccessTokenBypassTest using Java 17.0.19 with PID 150651 (started by root in /root/work/backend-services/api-gateway)
2026-06-17T08:17:48.937Z  INFO 150651 --- [api-gateway] [           main] c.n.c.g.SseStreamAccessTokenBypassTest   : No active profile set, falling back to 1 default profile: "default"
2026-06-17T08:17:49.264Z  INFO 150651 --- [api-gateway] [           main] o.s.cloud.context.scope.GenericScope     : BeanFactory id=49eeccf0-e838-30b7-8078-8f68cb03b3e8
2026-06-17T08:17:49.419Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [After]
2026-06-17T08:17:49.419Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Before]
2026-06-17T08:17:49.419Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Between]
2026-06-17T08:17:49.420Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Cookie]
2026-06-17T08:17:49.420Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Header]
2026-06-17T08:17:49.420Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Host]
2026-06-17T08:17:49.420Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Method]
2026-06-17T08:17:49.420Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Path]
2026-06-17T08:17:49.420Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Query]
2026-06-17T08:17:49.420Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [ReadBody]
2026-06-17T08:17:49.420Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [RemoteAddr]
2026-06-17T08:17:49.420Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [XForwardedRemoteAddr]
2026-06-17T08:17:49.420Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Weight]
2026-06-17T08:17:49.420Z  INFO 150651 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [CloudFoundryRouteService]
2026-06-17T08:17:49.481Z  INFO 150651 --- [api-gateway] [           main] o.s.b.a.e.web.EndpointLinksResolver      : Exposing 1 endpoint beneath base path '/actuator'
2026-06-17T08:17:49.556Z  INFO 150651 --- [api-gateway] [           main] o.s.b.web.embedded.netty.NettyWebServer  : Netty started on port 36045 (http)
2026-06-17T08:17:49.573Z  INFO 150651 --- [api-gateway] [           main] c.n.c.g.SseStreamAccessTokenBypassTest   : Started SseStreamAccessTokenBypassTest in 0.662 seconds (process running for 10.897)

```
