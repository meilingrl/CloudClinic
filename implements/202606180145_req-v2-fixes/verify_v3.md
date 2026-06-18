# 验证报告（v3）

## 结果
FAILED

## 统计
- 通过：40
- 失败：1

## 测试执行日志

```text
$ cd /root/work/backend-services && mvn -pl billing-service test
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

2026-06-18T04:11:42.962Z  INFO 399429 --- [billing-service] [           main] c.n.c.b.c.BillingControllerTest          : Starting BillingControllerTest using Java 17.0.19 with PID 399429 (started by root in /root/work/backend-services/billing-service)
2026-06-18T04:11:42.964Z  INFO 399429 --- [billing-service] [           main] c.n.c.b.c.BillingControllerTest          : No active profile set, falling back to 1 default profile: "default"
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
2026-06-18T04:11:44.800Z  WARN 399429 --- [billing-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 999c8199-61db-4e57-b100-1bdb7972e037

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-18T04:11:44.808Z  INFO 399429 --- [billing-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-18T04:11:44.932Z  INFO 399429 --- [billing-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-18T04:11:44.933Z  INFO 399429 --- [billing-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-18T04:11:44.934Z  INFO 399429 --- [billing-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-06-18T04:11:44.984Z  INFO 399429 --- [billing-service] [           main] c.n.c.b.c.BillingControllerTest          : Started BillingControllerTest in 2.377 seconds (process running for 3.182)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 3.106 s -- in com.neusoft.cloudclinic.billing.controller.[1mBillingControllerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.billing.config.[1mBillingSecurityConfigTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-18T04:11:45.498Z  INFO 399429 --- [billing-service] [           main] c.n.c.b.c.BillingSecurityConfigTest      : Starting BillingSecurityConfigTest using Java 17.0.19 with PID 399429 (started by root in /root/work/backend-services/billing-service)
2026-06-18T04:11:45.498Z  INFO 399429 --- [billing-service] [           main] c.n.c.b.c.BillingSecurityConfigTest      : No active profile set, falling back to 1 default profile: "default"
2026-06-18T04:11:45.806Z  WARN 399429 --- [billing-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 7e360878-21d5-419a-84ec-c76450019d4a

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-18T04:11:45.807Z  INFO 399429 --- [billing-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-18T04:11:45.926Z  INFO 399429 --- [billing-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-18T04:11:45.926Z  INFO 399429 --- [billing-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-18T04:11:45.927Z  INFO 399429 --- [billing-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-06-18T04:11:45.937Z  INFO 399429 --- [billing-service] [           main] c.n.c.b.c.BillingSecurityConfigTest      : Started BillingSecurityConfigTest in 0.473 seconds (process running for 4.135)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.690 s -- in com.neusoft.cloudclinic.billing.config.[1mBillingSecurityConfigTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.billing.application.[1mBillingApplicationServiceTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m20[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.490 s -- in com.neusoft.cloudclinic.billing.application.[1mBillingApplicationServiceTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.billing.application.[1mBillingServiceApplicationTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-18T04:11:46.681Z  INFO 399429 --- [billing-service] [           main] c.n.c.b.a.BillingServiceApplicationTest  : Starting BillingServiceApplicationTest using Java 17.0.19 with PID 399429 (started by root in /root/work/backend-services/billing-service)
2026-06-18T04:11:46.681Z  INFO 399429 --- [billing-service] [           main] c.n.c.b.a.BillingServiceApplicationTest  : No active profile set, falling back to 1 default profile: "default"
2026-06-18T04:11:47.025Z  INFO 399429 --- [billing-service] [           main] .s.d.r.c.RepositoryConfigurationDelegate : Bootstrapping Spring Data JPA repositories in DEFAULT mode.
2026-06-18T04:11:47.069Z  INFO 399429 --- [billing-service] [           main] .s.d.r.c.RepositoryConfigurationDelegate : Finished Spring Data repository scanning in 34 ms. Found 11 JPA repository interfaces.
2026-06-18T04:11:47.782Z  INFO 399429 --- [billing-service] [           main] com.zaxxer.hikari.HikariDataSource       : HikariPool-1 - Starting...
2026-06-18T04:11:47.964Z  INFO 399429 --- [billing-service] [           main] com.zaxxer.hikari.pool.HikariPool        : HikariPool-1 - Added connection conn0: url=jdbc:h2:mem:billing-test user=SA
2026-06-18T04:11:47.965Z  INFO 399429 --- [billing-service] [           main] com.zaxxer.hikari.HikariDataSource       : HikariPool-1 - Start completed.
2026-06-18T04:11:48.014Z  INFO 399429 --- [billing-service] [           main] org.flywaydb.core.FlywayExecutor         : Database: jdbc:h2:mem:billing-test (H2 2.3)
2026-06-18T04:11:48.057Z  INFO 399429 --- [billing-service] [           main] o.f.c.i.s.JdbcTableSchemaHistory         : Schema history table "public"."flyway_schema_history" does not exist yet
2026-06-18T04:11:48.059Z  INFO 399429 --- [billing-service] [           main] o.f.core.internal.command.DbValidate     : Successfully validated 3 migrations (execution time 00:00.015s)
2026-06-18T04:11:48.066Z  INFO 399429 --- [billing-service] [           main] o.f.c.i.s.JdbcTableSchemaHistory         : Creating Schema History table "public"."flyway_schema_history" ...
2026-06-18T04:11:48.107Z  INFO 399429 --- [billing-service] [           main] o.f.core.internal.command.DbMigrate      : Current version of schema "public": << Empty Schema >>
2026-06-18T04:11:48.125Z  INFO 399429 --- [billing-service] [           main] o.f.core.internal.command.DbMigrate      : Migrating schema "public" to version "1.0.0 - billing schema"
2026-06-18T04:11:48.180Z  INFO 399429 --- [billing-service] [           main] o.f.core.internal.command.DbMigrate      : Migrating schema "public" to version "1.1.0 - billing seed demo"
2026-06-18T04:11:48.190Z  INFO 399429 --- [billing-service] [           main] o.f.core.internal.command.DbMigrate      : Migrating schema "public" to version "1.2.0 - billing refund invoice settlement"
2026-06-18T04:11:48.273Z  INFO 399429 --- [billing-service] [           main] o.f.core.internal.command.DbMigrate      : Successfully applied 3 migrations to schema "public", now at version v1.2.0 (execution time 00:00.114s)
2026-06-18T04:11:48.343Z  INFO 399429 --- [billing-service] [           main] o.hibernate.jpa.internal.util.LogHelper  : HHH000204: Processing PersistenceUnitInfo [name: default]
2026-06-18T04:11:48.392Z  INFO 399429 --- [billing-service] [           main] org.hibernate.Version                    : HHH000412: Hibernate ORM core version 6.6.53.Final
2026-06-18T04:11:48.417Z  INFO 399429 --- [billing-service] [           main] o.h.c.internal.RegionFactoryInitiator    : HHH000026: Second-level cache disabled
2026-06-18T04:11:48.518Z  INFO 399429 --- [billing-service] [           main] o.s.o.j.p.SpringPersistenceUnitInfo      : No LoadTimeWeaver setup: ignoring JPA class transformer
2026-06-18T04:11:48.585Z  INFO 399429 --- [billing-service] [           main] org.hibernate.orm.connections.pooling    : HHH10001005: Database info:
	Database JDBC URL [Connecting through datasource 'HikariDataSource (HikariPool-1)']
	Database driver: undefined/unknown
	Database version: 2.3.232
	Autocommit mode: undefined/unknown
	Isolation level: undefined/unknown
	Minimum pool size: undefined/unknown
	Maximum pool size: undefined/unknown
2026-06-18T04:11:49.459Z  INFO 399429 --- [billing-service] [           main] o.h.e.t.j.p.i.JtaPlatformInitiator       : HHH000489: No JTA platform available (set 'hibernate.transaction.jta.platform' to enable JTA platform integration)
2026-06-18T04:11:49.484Z  INFO 399429 --- [billing-service] [           main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'
2026-06-18T04:11:49.963Z  WARN 399429 --- [billing-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 9ba21474-b180-437a-bb6c-94380839f117

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-18T04:11:49.964Z  INFO 399429 --- [billing-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-18T04:11:50.143Z  INFO 399429 --- [billing-service] [           main] o.s.b.a.e.web.EndpointLinksResolver      : Exposing 2 endpoints beneath base path '/actuator'
2026-06-18T04:11:50.598Z  INFO 399429 --- [billing-service] [           main] c.n.c.b.a.BillingServiceApplicationTest  : Started BillingServiceApplicationTest in 3.946 seconds (process running for 8.796)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 4.023 s -- in com.neusoft.cloudclinic.billing.application.[1mBillingServiceApplicationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.billing.security.[1mServiceTokenGuardTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.080 s -- in com.neusoft.cloudclinic.billing.security.[1mServiceTokenGuardTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.billing.security.[1mBillingJwtAuthenticationFilterTest[m
[[1;31mERROR[m] [1;31mTests [0;1mrun: [0;1m7[m, [1;31mFailures: [0;1;31m1[m, Errors: 0, Skipped: 0, Time elapsed: 0.047 s[1;31m <<< FAILURE![m -- in com.neusoft.cloudclinic.billing.security.[1mBillingJwtAuthenticationFilterTest[m
[[1;31mERROR[m] com.neusoft.cloudclinic.billing.security.BillingJwtAuthenticationFilterTest.bearerPrefixWithoutTokenReturnsAuthRequired -- Time elapsed: 0.010 s <<< FAILURE!
java.lang.AssertionError: 

Expecting AtomicBoolean(true) to have value:
  false
but did not.
	at com.neusoft.cloudclinic.billing.security.BillingJwtAuthenticationFilterTest.bearerPrefixWithoutTokenReturnsAuthRequired(BillingJwtAuthenticationFilterTest.java:103)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at java.base/java.util.ArrayList.forEach(ArrayList.java:1511)
	at java.base/java.util.ArrayList.forEach(ArrayList.java:1511)

[[1;34mINFO[m] 
[[1;34mINFO[m] Results:
[[1;34mINFO[m] 
[[1;31mERROR[m] [1;31mFailures: [m
[[1;31mERROR[m] [1;31m  BillingJwtAuthenticationFilterTest.bearerPrefixWithoutTokenReturnsAuthRequired:103 
Expecting AtomicBoolean(true) to have value:
  false
but did not.[m
[[1;34mINFO[m] 
[[1;31mERROR[m] [1;31mTests run: 41, Failures: 1, Errors: 0, Skipped: 0[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] [1;31mBUILD FAILURE[m
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] Total time:  10.588 s
[[1;34mINFO[m] Finished at: 2026-06-18T04:11:50Z
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;31mERROR[m] Failed to execute goal [32morg.apache.maven.plugins:maven-surefire-plugin:3.5.6:test[m [1m(default-test)[m on project [36mbilling-service[m: [1;31mThere are test failures.[m
[[1;31mERROR[m] [1;31m[m
[[1;31mERROR[m] [1;31mSee /root/work/backend-services/billing-service/target/surefire-reports for the individual test results.[m
[[1;31mERROR[m] [1;31mSee dump files (if any exist) [date].dump, [date]-jvmRun[N].dump and [date].dumpstream.[m
[[1;31mERROR[m] -> [1m[Help 1][m
[[1;31mERROR[m] 
[[1;31mERROR[m] To see the full stack trace of the errors, re-run Maven with the [1m-e[m switch.
[[1;31mERROR[m] Re-run Maven using the [1m-X[m switch to enable full debug logging.
[[1;31mERROR[m] 
[[1;31mERROR[m] For more information about the errors and possible solutions, please read the following articles:
[[1;31mERROR[m] [1m[Help 1][m http://cwiki.apache.org/confluence/display/MAVEN/MojoFailureException

```

测试命令退出码: 1
