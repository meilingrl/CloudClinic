# 验证报告（v7）

## 结果
PASSED

## 统计
- 通过：96
- 失败：0

## 测试执行日志
[[1;34mINFO[m] Scanning for projects...
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--------------------< [0;36mcom.neusoft:billing-service[0;1m >---------------------[m
[[1;34mINFO[m] [1mBuilding billing-service 0.0.1-SNAPSHOT[m
[[1;34mINFO[m] [1m--------------------------------[ jar ]---------------------------------[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-enforcer-plugin:3.5.0:enforce[m [1m(enforce-versions)[m @ [36mbilling-service[0;1m ---[m
[[1;34mINFO[m] Rule 0: org.apache.maven.enforcer.rules.version.RequireJavaVersion passed
[[1;34mINFO[m] Rule 1: org.apache.maven.enforcer.rules.dependency.DependencyConvergence passed
[[1;34mINFO[m] Ignoring requireUpperBoundDeps in org.yaml:snakeyaml
[[1;34mINFO[m] Rule 2: org.apache.maven.enforcer.rules.dependency.RequireUpperBoundDeps passed
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-resources-plugin:3.3.1:resources[m [1m(default-resources)[m @ [36mbilling-service[0;1m ---[m
[[1;34mINFO[m] Copying 1 resource from src/main/resources to target/classes
[[1;34mINFO[m] Copying 3 resources from src/main/resources to target/classes
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-compiler-plugin:3.14.1:compile[m [1m(default-compile)[m @ [36mbilling-service[0;1m ---[m
[[1;34mINFO[m] Nothing to compile - all classes are up to date.
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-resources-plugin:3.3.1:testResources[m [1m(default-testResources)[m @ [36mbilling-service[0;1m ---[m
[[1;34mINFO[m] skip non existing resourceDirectory /root/work/backend-services/billing-service/src/test/resources
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-compiler-plugin:3.14.1:testCompile[m [1m(default-testCompile)[m @ [36mbilling-service[0;1m ---[m
[[1;34mINFO[m] Nothing to compile - all classes are up to date.
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-surefire-plugin:3.5.6:test[m [1m(default-test)[m @ [36mbilling-service[0;1m ---[m
[[1;34mINFO[m] Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[[1;34mINFO[m] 
[[1;34mINFO[m] -------------------------------------------------------
[[1;34mINFO[m]  T E S T S
[[1;34mINFO[m] -------------------------------------------------------
[[1;34mINFO[m] Running com.neusoft.cloudclinic.billing.controller.[1mBillingControllerTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-18T06:23:16.066Z  INFO 475364 --- [billing-service] [           main] c.n.c.b.c.BillingControllerTest          : Starting BillingControllerTest using Java 17.0.19 with PID 475364 (started by root in /root/work/backend-services/billing-service)
2026-06-18T06:23:16.069Z  INFO 475364 --- [billing-service] [           main] c.n.c.b.c.BillingControllerTest          : No active profile set, falling back to 1 default profile: "default"
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
2026-06-18T06:23:17.780Z  WARN 475364 --- [billing-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 30fa6b98-d9e2-4479-a2df-f70e787db823

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-18T06:23:17.786Z  INFO 475364 --- [billing-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-18T06:23:17.882Z  INFO 475364 --- [billing-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-18T06:23:17.883Z  INFO 475364 --- [billing-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-18T06:23:17.884Z  INFO 475364 --- [billing-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-06-18T06:23:17.910Z  INFO 475364 --- [billing-service] [           main] c.n.c.b.c.BillingControllerTest          : Started BillingControllerTest in 2.193 seconds (process running for 3.076)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m13[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.906 s -- in com.neusoft.cloudclinic.billing.controller.[1mBillingControllerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.billing.config.[1mBillingSecurityConfigTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-18T06:23:18.421Z  INFO 475364 --- [billing-service] [           main] c.n.c.b.c.BillingSecurityConfigTest      : Starting BillingSecurityConfigTest using Java 17.0.19 with PID 475364 (started by root in /root/work/backend-services/billing-service)
2026-06-18T06:23:18.422Z  INFO 475364 --- [billing-service] [           main] c.n.c.b.c.BillingSecurityConfigTest      : No active profile set, falling back to 1 default profile: "default"
2026-06-18T06:23:18.749Z  WARN 475364 --- [billing-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 5a3d3a06-7e91-4e5e-afa1-1f9bd8cb6269

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-18T06:23:18.750Z  INFO 475364 --- [billing-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-18T06:23:18.850Z  INFO 475364 --- [billing-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-18T06:23:18.850Z  INFO 475364 --- [billing-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-18T06:23:18.851Z  INFO 475364 --- [billing-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-06-18T06:23:18.858Z  INFO 475364 --- [billing-service] [           main] c.n.c.b.c.BillingSecurityConfigTest      : Started BillingSecurityConfigTest in 0.47 seconds (process running for 4.025)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.652 s -- in com.neusoft.cloudclinic.billing.config.[1mBillingSecurityConfigTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.billing.application.[1mBillingApplicationServiceTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m60[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.620 s -- in com.neusoft.cloudclinic.billing.application.[1mBillingApplicationServiceTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.billing.application.[1mBillingInvoiceAuditingIntegrationTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-18T06:23:19.701Z  INFO 475364 --- [billing-service] [           main] .a.BillingInvoiceAuditingIntegrationTest : Starting BillingInvoiceAuditingIntegrationTest using Java 17.0.19 with PID 475364 (started by root in /root/work/backend-services/billing-service)
2026-06-18T06:23:19.701Z  INFO 475364 --- [billing-service] [           main] .a.BillingInvoiceAuditingIntegrationTest : No active profile set, falling back to 1 default profile: "default"
2026-06-18T06:23:20.100Z  INFO 475364 --- [billing-service] [           main] .s.d.r.c.RepositoryConfigurationDelegate : Bootstrapping Spring Data JPA repositories in DEFAULT mode.
2026-06-18T06:23:20.147Z  INFO 475364 --- [billing-service] [           main] .s.d.r.c.RepositoryConfigurationDelegate : Finished Spring Data repository scanning in 38 ms. Found 11 JPA repository interfaces.
2026-06-18T06:23:20.818Z  INFO 475364 --- [billing-service] [           main] com.zaxxer.hikari.HikariDataSource       : HikariPool-1 - Starting...
2026-06-18T06:23:20.994Z  INFO 475364 --- [billing-service] [           main] com.zaxxer.hikari.pool.HikariPool        : HikariPool-1 - Added connection conn0: url=jdbc:h2:mem:billing-invoice-audit-test user=SA
2026-06-18T06:23:20.996Z  INFO 475364 --- [billing-service] [           main] com.zaxxer.hikari.HikariDataSource       : HikariPool-1 - Start completed.
2026-06-18T06:23:21.038Z  INFO 475364 --- [billing-service] [           main] org.flywaydb.core.FlywayExecutor         : Database: jdbc:h2:mem:billing-invoice-audit-test (H2 2.3)
2026-06-18T06:23:21.078Z  INFO 475364 --- [billing-service] [           main] o.f.c.i.s.JdbcTableSchemaHistory         : Schema history table "public"."flyway_schema_history" does not exist yet
2026-06-18T06:23:21.080Z  INFO 475364 --- [billing-service] [           main] o.f.core.internal.command.DbValidate     : Successfully validated 3 migrations (execution time 00:00.014s)
2026-06-18T06:23:21.088Z  INFO 475364 --- [billing-service] [           main] o.f.c.i.s.JdbcTableSchemaHistory         : Creating Schema History table "public"."flyway_schema_history" ...
2026-06-18T06:23:21.125Z  INFO 475364 --- [billing-service] [           main] o.f.core.internal.command.DbMigrate      : Current version of schema "public": << Empty Schema >>
2026-06-18T06:23:21.139Z  INFO 475364 --- [billing-service] [           main] o.f.core.internal.command.DbMigrate      : Migrating schema "public" to version "1.0.0 - billing schema"
2026-06-18T06:23:21.179Z  INFO 475364 --- [billing-service] [           main] o.f.core.internal.command.DbMigrate      : Migrating schema "public" to version "1.1.0 - billing seed demo"
2026-06-18T06:23:21.190Z  INFO 475364 --- [billing-service] [           main] o.f.core.internal.command.DbMigrate      : Migrating schema "public" to version "1.2.0 - billing refund invoice settlement"
2026-06-18T06:23:21.264Z  INFO 475364 --- [billing-service] [           main] o.f.core.internal.command.DbMigrate      : Successfully applied 3 migrations to schema "public", now at version v1.2.0 (execution time 00:00.094s)
2026-06-18T06:23:21.344Z  INFO 475364 --- [billing-service] [           main] o.hibernate.jpa.internal.util.LogHelper  : HHH000204: Processing PersistenceUnitInfo [name: default]
2026-06-18T06:23:21.395Z  INFO 475364 --- [billing-service] [           main] org.hibernate.Version                    : HHH000412: Hibernate ORM core version 6.6.53.Final
2026-06-18T06:23:21.430Z  INFO 475364 --- [billing-service] [           main] o.h.c.internal.RegionFactoryInitiator    : HHH000026: Second-level cache disabled
2026-06-18T06:23:21.537Z  INFO 475364 --- [billing-service] [           main] o.s.o.j.p.SpringPersistenceUnitInfo      : No LoadTimeWeaver setup: ignoring JPA class transformer
2026-06-18T06:23:21.629Z  INFO 475364 --- [billing-service] [           main] org.hibernate.orm.connections.pooling    : HHH10001005: Database info:
	Database JDBC URL [Connecting through datasource 'HikariDataSource (HikariPool-1)']
	Database driver: undefined/unknown
	Database version: 2.3.232
	Autocommit mode: undefined/unknown
	Isolation level: undefined/unknown
	Minimum pool size: undefined/unknown
	Maximum pool size: undefined/unknown
2026-06-18T06:23:22.380Z  INFO 475364 --- [billing-service] [           main] o.h.e.t.j.p.i.JtaPlatformInitiator       : HHH000489: No JTA platform available (set 'hibernate.transaction.jta.platform' to enable JTA platform integration)
2026-06-18T06:23:22.404Z  INFO 475364 --- [billing-service] [           main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'
2026-06-18T06:23:22.843Z  WARN 475364 --- [billing-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 140dcf32-ca65-4b96-ba18-93acd9859a48

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-18T06:23:22.844Z  INFO 475364 --- [billing-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-18T06:23:23.010Z  INFO 475364 --- [billing-service] [           main] o.s.b.a.e.web.EndpointLinksResolver      : Exposing 2 endpoints beneath base path '/actuator'
2026-06-18T06:23:23.511Z  INFO 475364 --- [billing-service] [           main] .a.BillingInvoiceAuditingIntegrationTest : Started BillingInvoiceAuditingIntegrationTest in 3.839 seconds (process running for 8.677)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 4.283 s -- in com.neusoft.cloudclinic.billing.application.[1mBillingInvoiceAuditingIntegrationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.billing.application.[1mBillingServiceApplicationTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-18T06:23:23.961Z  INFO 475364 --- [billing-service] [           main] c.n.c.b.a.BillingServiceApplicationTest  : Starting BillingServiceApplicationTest using Java 17.0.19 with PID 475364 (started by root in /root/work/backend-services/billing-service)
2026-06-18T06:23:23.961Z  INFO 475364 --- [billing-service] [           main] c.n.c.b.a.BillingServiceApplicationTest  : No active profile set, falling back to 1 default profile: "default"
2026-06-18T06:23:24.113Z  INFO 475364 --- [billing-service] [           main] .s.d.r.c.RepositoryConfigurationDelegate : Bootstrapping Spring Data JPA repositories in DEFAULT mode.
2026-06-18T06:23:24.124Z  INFO 475364 --- [billing-service] [           main] .s.d.r.c.RepositoryConfigurationDelegate : Finished Spring Data repository scanning in 10 ms. Found 11 JPA repository interfaces.
2026-06-18T06:23:24.310Z  INFO 475364 --- [billing-service] [           main] com.zaxxer.hikari.HikariDataSource       : HikariPool-2 - Starting...
2026-06-18T06:23:24.313Z  INFO 475364 --- [billing-service] [           main] com.zaxxer.hikari.pool.HikariPool        : HikariPool-2 - Added connection conn10: url=jdbc:h2:mem:billing-test user=SA
2026-06-18T06:23:24.313Z  INFO 475364 --- [billing-service] [           main] com.zaxxer.hikari.HikariDataSource       : HikariPool-2 - Start completed.
2026-06-18T06:23:24.316Z  INFO 475364 --- [billing-service] [           main] org.flywaydb.core.FlywayExecutor         : Database: jdbc:h2:mem:billing-test (H2 2.3)
2026-06-18T06:23:24.319Z  INFO 475364 --- [billing-service] [           main] o.f.c.i.s.JdbcTableSchemaHistory         : Schema history table "public"."flyway_schema_history" does not exist yet
2026-06-18T06:23:24.320Z  INFO 475364 --- [billing-service] [           main] o.f.core.internal.command.DbValidate     : Successfully validated 3 migrations (execution time 00:00.001s)
2026-06-18T06:23:24.321Z  INFO 475364 --- [billing-service] [           main] o.f.c.i.s.JdbcTableSchemaHistory         : Creating Schema History table "public"."flyway_schema_history" ...
2026-06-18T06:23:24.326Z  INFO 475364 --- [billing-service] [           main] o.f.core.internal.command.DbMigrate      : Current version of schema "public": << Empty Schema >>
2026-06-18T06:23:24.331Z  INFO 475364 --- [billing-service] [           main] o.f.core.internal.command.DbMigrate      : Migrating schema "public" to version "1.0.0 - billing schema"
2026-06-18T06:23:24.348Z  INFO 475364 --- [billing-service] [           main] o.f.core.internal.command.DbMigrate      : Migrating schema "public" to version "1.1.0 - billing seed demo"
2026-06-18T06:23:24.355Z  INFO 475364 --- [billing-service] [           main] o.f.core.internal.command.DbMigrate      : Migrating schema "public" to version "1.2.0 - billing refund invoice settlement"
2026-06-18T06:23:24.397Z  INFO 475364 --- [billing-service] [           main] o.f.core.internal.command.DbMigrate      : Successfully applied 3 migrations to schema "public", now at version v1.2.0 (execution time 00:00.051s)
2026-06-18T06:23:24.414Z  INFO 475364 --- [billing-service] [           main] o.hibernate.jpa.internal.util.LogHelper  : HHH000204: Processing PersistenceUnitInfo [name: default]
2026-06-18T06:23:24.416Z  INFO 475364 --- [billing-service] [           main] o.h.c.internal.RegionFactoryInitiator    : HHH000026: Second-level cache disabled
2026-06-18T06:23:24.422Z  INFO 475364 --- [billing-service] [           main] o.s.o.j.p.SpringPersistenceUnitInfo      : No LoadTimeWeaver setup: ignoring JPA class transformer
2026-06-18T06:23:24.424Z  INFO 475364 --- [billing-service] [           main] org.hibernate.orm.connections.pooling    : HHH10001005: Database info:
	Database JDBC URL [Connecting through datasource 'HikariDataSource (HikariPool-2)']
	Database driver: undefined/unknown
	Database version: 2.3.232
	Autocommit mode: undefined/unknown
	Isolation level: undefined/unknown
	Minimum pool size: undefined/unknown
	Maximum pool size: undefined/unknown
2026-06-18T06:23:24.536Z  INFO 475364 --- [billing-service] [           main] o.h.e.t.j.p.i.JtaPlatformInitiator       : HHH000489: No JTA platform available (set 'hibernate.transaction.jta.platform' to enable JTA platform integration)
2026-06-18T06:23:24.541Z  INFO 475364 --- [billing-service] [           main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'
2026-06-18T06:23:24.656Z  WARN 475364 --- [billing-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 1e3e51a2-6c82-41d6-b1a0-e7a7ce4bd108

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-18T06:23:24.657Z  INFO 475364 --- [billing-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-18T06:23:24.758Z  INFO 475364 --- [billing-service] [           main] o.s.b.a.e.web.EndpointLinksResolver      : Exposing 2 endpoints beneath base path '/actuator'
2026-06-18T06:23:24.918Z  INFO 475364 --- [billing-service] [           main] c.n.c.b.a.BillingServiceApplicationTest  : Started BillingServiceApplicationTest in 0.974 seconds (process running for 10.084)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.005 s -- in com.neusoft.cloudclinic.billing.application.[1mBillingServiceApplicationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.billing.security.[1mServiceTokenGuardTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.088 s -- in com.neusoft.cloudclinic.billing.security.[1mServiceTokenGuardTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.billing.security.[1mBillingJwtAuthenticationFilterTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.041 s -- in com.neusoft.cloudclinic.billing.security.[1mBillingJwtAuthenticationFilterTest[m
[[1;34mINFO[m] 
[[1;34mINFO[m] Results:
[[1;34mINFO[m] 
[[1;34mINFO[m] [1;32mTests run: 96, Failures: 0, Errors: 0, Skipped: 0[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] [1;32mBUILD SUCCESS[m
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] Total time:  11.953 s
[[1;34mINFO[m] Finished at: 2026-06-18T06:23:25Z
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
