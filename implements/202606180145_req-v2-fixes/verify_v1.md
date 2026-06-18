# 验证报告（v1）

## 结果
FAILED

## 统计
- 通过：0
- 失败：1

## 测试执行日志

```bash
$ cd /root/work/backend-services
$ mvn -pl api-gateway -Dtest=GatewayAuthenticationFilterTest test
```

```text
[[1;34mINFO[m] Scanning for projects...
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m----------------------< [0;36mcom.neusoft:api-gateway[0;1m >-----------------------[m
[[1;34mINFO[m] [1mBuilding api-gateway 0.0.1-SNAPSHOT[m
[[1;34mINFO[m] [1m--------------------------------[ jar ]---------------------------------[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-enforcer-plugin:3.5.0:enforce[m [1m(enforce-versions)[m @ [36mapi-gateway[0;1m ---[m
[[1;34mINFO[m] Rule 0: org.apache.maven.enforcer.rules.version.RequireJavaVersion passed
[[1;34mINFO[m] Ignoring requireUpperBoundDeps in org.yaml:snakeyaml
[[1;34mINFO[m] Rule 2: org.apache.maven.enforcer.rules.dependency.RequireUpperBoundDeps passed
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] [1;31mBUILD FAILURE[m
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] Total time:  1.534 s
[[1;34mINFO[m] Finished at: 2026-06-18T02:22:13Z
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;31mERROR[m] Failed to execute goal [32morg.apache.maven.plugins:maven-enforcer-plugin:3.5.0:enforce[m [1m(enforce-versions)[m on project [36mapi-gateway[m: [1;31m[m
[[1;31mERROR[m] [1;31mRule 1: org.apache.maven.enforcer.rules.dependency.DependencyConvergence failed with message:[m
[[1;31mERROR[m] [1;31mFailed while enforcing releasability.[m
[[1;31mERROR[m] [1;31m[m
[[1;31mERROR[m] [1;31mDependency convergence error for org.webjars:swagger-ui:jar:5.10.3 paths to dependency are:[m
[[1;31mERROR[m] [1;31m+-com.neusoft:api-gateway:jar:0.0.1-SNAPSHOT[m
[[1;31mERROR[m] [1;31m  +-com.neusoft:common-lib-core:jar:0.0.1-SNAPSHOT:compile[m
[[1;31mERROR[m] [1;31m    +-com.github.xiaoymin:knife4j-openapi3-jakarta-spring-boot-starter:jar:4.5.0:compile[m
[[1;31mERROR[m] [1;31m      +-org.springdoc:springdoc-openapi-starter-webmvc-ui:jar:2.3.0:compile[m
[[1;31mERROR[m] [1;31m        +-org.webjars:swagger-ui:jar:5.10.3:compile[m
[[1;31mERROR[m] [1;31mand[m
[[1;31mERROR[m] [1;31m+-com.neusoft:api-gateway:jar:0.0.1-SNAPSHOT[m
[[1;31mERROR[m] [1;31m  +-org.webjars:swagger-ui:jar:5.32.2:compile[m
[[1;31mERROR[m] [1;31m[m
[[1;31mERROR[m] -> [1m[Help 1][m
[[1;31mERROR[m] 
[[1;31mERROR[m] To see the full stack trace of the errors, re-run Maven with the [1m-e[m switch.
[[1;31mERROR[m] Re-run Maven using the [1m-X[m switch to enable full debug logging.
[[1;31mERROR[m] 
[[1;31mERROR[m] For more information about the errors and possible solutions, please read the following articles:
[[1;31mERROR[m] [1m[Help 1][m http://cwiki.apache.org/confluence/display/MAVEN/MojoExecutionException

```

[exit code: 1]
