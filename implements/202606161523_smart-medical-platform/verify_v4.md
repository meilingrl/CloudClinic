# 验证报告（v4）

## 结果
PASSED

## 统计
- 通过：427
- 失败：0

## 测试执行日志

```text
[[1;34mINFO[m] Scanning for projects...
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] [1mReactor Build Order:[m
[[1;34mINFO[m] 
[[1;34mINFO[m] backend-services                                                   [pom]
[[1;34mINFO[m] common-lib-core                                                    [jar]
[[1;34mINFO[m] common-lib                                                         [jar]
[[1;34mINFO[m] auth-service                                                       [jar]
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--------------------< [0;36mcom.neusoft:backend-services[0;1m >--------------------[m
[[1;34mINFO[m] [1mBuilding backend-services 0.0.1-SNAPSHOT                           [1/4][m
[[1;34mINFO[m] [1m--------------------------------[ pom ]---------------------------------[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-enforcer-plugin:3.5.0:enforce[m [1m(enforce-versions)[m @ [36mbackend-services[0;1m ---[m
[[1;34mINFO[m] Rule 0: org.apache.maven.enforcer.rules.version.RequireJavaVersion passed
[[1;34mINFO[m] Rule 1: org.apache.maven.enforcer.rules.dependency.DependencyConvergence passed
[[1;34mINFO[m] Rule 2: org.apache.maven.enforcer.rules.dependency.RequireUpperBoundDeps passed
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--------------------< [0;36mcom.neusoft:common-lib-core[0;1m >---------------------[m
[[1;34mINFO[m] [1mBuilding common-lib-core 0.0.1-SNAPSHOT                            [2/4][m
[[1;34mINFO[m] [1m--------------------------------[ jar ]---------------------------------[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-enforcer-plugin:3.5.0:enforce[m [1m(enforce-versions)[m @ [36mcommon-lib-core[0;1m ---[m
[[1;34mINFO[m] Rule 1: org.apache.maven.enforcer.rules.dependency.DependencyConvergence passed
[[1;34mINFO[m] Ignoring requireUpperBoundDeps in org.yaml:snakeyaml
[[1;34mINFO[m] Rule 2: org.apache.maven.enforcer.rules.dependency.RequireUpperBoundDeps passed
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-resources-plugin:3.3.1:resources[m [1m(default-resources)[m @ [36mcommon-lib-core[0;1m ---[m
[[1;34mINFO[m] Copying 0 resource from src/main/resources to target/classes
[[1;34mINFO[m] Copying 1 resource from src/main/resources to target/classes
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-compiler-plugin:3.14.1:compile[m [1m(default-compile)[m @ [36mcommon-lib-core[0;1m ---[m
[[1;34mINFO[m] Nothing to compile - all classes are up to date.
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-resources-plugin:3.3.1:testResources[m [1m(default-testResources)[m @ [36mcommon-lib-core[0;1m ---[m
[[1;34mINFO[m] skip non existing resourceDirectory /root/work/backend-services/common-lib-core/src/test/resources
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-compiler-plugin:3.14.1:testCompile[m [1m(default-testCompile)[m @ [36mcommon-lib-core[0;1m ---[m
[[1;34mINFO[m] Nothing to compile - all classes are up to date.
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-surefire-plugin:3.5.6:test[m [1m(default-test)[m @ [36mcommon-lib-core[0;1m ---[m
[[1;34mINFO[m] Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[[1;34mINFO[m] 
[[1;34mINFO[m] -------------------------------------------------------
[[1;34mINFO[m]  T E S T S
[[1;34mINFO[m] -------------------------------------------------------
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.config.[1mJacksonConfigTest[m
[[1;34mINFO[m] Running [1mJavaTimeModule 注册[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.014 s -- in [1mJavaTimeModule 注册[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.275 s -- in com.neusoft.cloudclinic.common.config.[1mJacksonConfigTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.config.[1mOpenApiConfigTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.014 s -- in com.neusoft.cloudclinic.common.config.[1mOpenApiConfigTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mResultTest[m
[[1;34mINFO[m] Running [1m状态交互：success 和 failure 的 traceId 不同[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.020 s -- in [1m状态交互：success 和 failure 的 traceId 不同[m
[[1;34mINFO[m] Running [1mfailureWithDetail(ErrorCode, String, ErrorDetail)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.015 s -- in [1mfailureWithDetail(ErrorCode, String, ErrorDetail)[m
[[1;34mINFO[m] Running [1mfailure(ErrorCode, String message)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in [1mfailure(ErrorCode, String message)[m
[[1;34mINFO[m] Running [1mfailure(ErrorCode)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.014 s -- in [1mfailure(ErrorCode)[m
[[1;34mINFO[m] Running [1msuccess(String message, T data)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in [1msuccess(String message, T data)[m
[[1;34mINFO[m] Running [1msuccess(T data)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.018 s -- in [1msuccess(T data)[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.102 s -- in com.neusoft.cloudclinic.common.api.[1mResultTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mPageRequestTest[m
[[1;34mINFO[m] Running [1mgetter/setter[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in [1mgetter/setter[m
[[1;34mINFO[m] Running [1m默认值[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in [1m默认值[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.018 s -- in com.neusoft.cloudclinic.common.api.[1mPageRequestTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mErrorDetailTest[m
[[1;34mINFO[m] Running [1m静态工厂方法 of()[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1m静态工厂方法 of()[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in com.neusoft.cloudclinic.common.api.[1mErrorDetailTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mPageResultTest[m
[[1;34mINFO[m] Running [1m静态工厂方法 of()[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.021 s -- in [1m静态工厂方法 of()[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.021 s -- in com.neusoft.cloudclinic.common.api.[1mPageResultTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mErrorCodeTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in com.neusoft.cloudclinic.common.api.[1mErrorCodeTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.exception.[1mBusinessExceptionTest[m
[[1;34mINFO[m] Running [1m不可变性[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1m不可变性[m
[[1;34mINFO[m] Running [1m构造函数：BusinessException(ErrorCode, String, ErrorDetail)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m构造函数：BusinessException(ErrorCode, String, ErrorDetail)[m
[[1;34mINFO[m] Running [1m构造函数：BusinessException(ErrorCode, String)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1m构造函数：BusinessException(ErrorCode, String)[m
[[1;34mINFO[m] Running [1m构造函数：BusinessException(ErrorCode)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1m构造函数：BusinessException(ErrorCode)[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.028 s -- in com.neusoft.cloudclinic.common.exception.[1mBusinessExceptionTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.exception.[1mGlobalExceptionHandlerTest[m
[[1;34mINFO[m] Running [1mhandleException[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in [1mhandleException[m
[[1;34mINFO[m] Running [1mhandleHttpMessageNotReadable[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1mhandleHttpMessageNotReadable[m
[[1;34mINFO[m] Running [1mhandleConstraintViolation[m
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.955 s -- in [1mhandleConstraintViolation[m
[[1;34mINFO[m] Running [1mhandleMethodArgumentNotValid[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.022 s -- in [1mhandleMethodArgumentNotValid[m
[[1;34mINFO[m] Running [1mhandleBusinessException[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.016 s -- in [1mhandleBusinessException[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.038 s -- in com.neusoft.cloudclinic.common.exception.[1mGlobalExceptionHandlerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mSecurityAutoConfigurationTest[m
[[1;34mINFO[m] Running [1maddArgumentResolvers 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.610 s -- in [1maddArgumentResolvers 行为契约[m
[[1;34mINFO[m] Running [1mBean 创建行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.030 s -- in [1mBean 创建行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.647 s -- in com.neusoft.cloudclinic.common.security.[1mSecurityAutoConfigurationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mServiceTokenProviderTest[m
[[1;34mINFO[m] Running [1mServiceTokenProperties 默认值行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in [1mServiceTokenProperties 默认值行为契约[m
[[1;34mINFO[m] Running [1m构造前置条件行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in [1m构造前置条件行为契约[m
[[1;34mINFO[m] Running [1mparseClaims 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.119 s -- in [1mparseClaims 行为契约[m
[[1;34mINFO[m] Running [1mvalidateScope 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.031 s -- in [1mvalidateScope 行为契约[m
[[1;34mINFO[m] Running [1mparseAndValidate 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.558 s -- in [1mparseAndValidate 行为契约[m
[[1;34mINFO[m] Running [1mgenerateToken 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.035 s -- in [1mgenerateToken 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.774 s -- in com.neusoft.cloudclinic.common.security.[1mServiceTokenProviderTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mCurrentUserInfoTest[m
[[1;34mINFO[m] Running [1m全参构造行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in [1m全参构造行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in com.neusoft.cloudclinic.common.security.[1mCurrentUserInfoTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mCurrentUserHolderTest[m
[[1;34mINFO[m] Running [1m线程隔离行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1m线程隔离行为契约[m
[[1;34mINFO[m] Running [1mclear 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in [1mclear 行为契约[m
[[1;34mINFO[m] Running [1mset/get 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1mset/get 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.014 s -- in com.neusoft.cloudclinic.common.security.[1mCurrentUserHolderTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mJwtTokenProviderTest[m
[[1;34mINFO[m] Running [1mJwtProperties 默认值行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in [1mJwtProperties 默认值行为契约[m
[[1;34mINFO[m] Running [1m构造前置条件行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.017 s -- in [1m构造前置条件行为契约[m
[[1;34mINFO[m] Running [1mnullable claims 字段边界条件[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.035 s -- in [1mnullable claims 字段边界条件[m
[[1;34mINFO[m] Running [1mclaims 字段提取行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m11[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.055 s -- in [1mclaims 字段提取行为契约[m
[[1;34mINFO[m] Running [1mvalidateToken 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.522 s -- in [1mvalidateToken 行为契约[m
[[1;34mINFO[m] Running [1mparseClaims 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in [1mparseClaims 行为契约[m
[[1;34mINFO[m] Running [1mparseToken 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.521 s -- in [1mparseToken 行为契约[m
[[1;34mINFO[m] Running [1mgenerateAccessToken 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m9[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.034 s -- in [1mgenerateAccessToken 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 3.204 s -- in com.neusoft.cloudclinic.common.security.[1mJwtTokenProviderTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mCurrentUserArgumentResolverTest[m
[[1;34mINFO[m] Running [1mresolveArgument 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.156 s -- in [1mresolveArgument 行为契约[m
[[1;34mINFO[m] Running [1msupportsParameter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1msupportsParameter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.162 s -- in com.neusoft.cloudclinic.common.security.[1mCurrentUserArgumentResolverTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mSecurityConstantsTest[m
[[1;34mINFO[m] Running [1m私有构造行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1m私有构造行为契约[m
[[1;34mINFO[m] Running [1m常量值行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m11[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m常量值行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in com.neusoft.cloudclinic.common.security.[1mSecurityConstantsTest[m
[[1;34mINFO[m] 
[[1;34mINFO[m] Results:
[[1;34mINFO[m] 
[[1;34mINFO[m] [1;32mTests run: 183, Failures: 0, Errors: 0, Skipped: 0[m
[[1;34mINFO[m] 
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m-----------------------< [0;36mcom.neusoft:common-lib[0;1m >-----------------------[m
[[1;34mINFO[m] [1mBuilding common-lib 0.0.1-SNAPSHOT                                 [3/4][m
[[1;34mINFO[m] [1m--------------------------------[ jar ]---------------------------------[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-enforcer-plugin:3.5.0:enforce[m [1m(enforce-versions)[m @ [36mcommon-lib[0;1m ---[m
[[1;34mINFO[m] Rule 1: org.apache.maven.enforcer.rules.dependency.DependencyConvergence passed
[[1;34mINFO[m] Ignoring requireUpperBoundDeps in org.yaml:snakeyaml
[[1;34mINFO[m] Rule 2: org.apache.maven.enforcer.rules.dependency.RequireUpperBoundDeps passed
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-resources-plugin:3.3.1:resources[m [1m(default-resources)[m @ [36mcommon-lib[0;1m ---[m
[[1;34mINFO[m] Copying 0 resource from src/main/resources to target/classes
[[1;34mINFO[m] Copying 1 resource from src/main/resources to target/classes
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-compiler-plugin:3.14.1:compile[m [1m(default-compile)[m @ [36mcommon-lib[0;1m ---[m
[[1;34mINFO[m] Nothing to compile - all classes are up to date.
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-resources-plugin:3.3.1:testResources[m [1m(default-testResources)[m @ [36mcommon-lib[0;1m ---[m
[[1;34mINFO[m] skip non existing resourceDirectory /root/work/backend-services/common-lib/src/test/resources
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-compiler-plugin:3.14.1:testCompile[m [1m(default-testCompile)[m @ [36mcommon-lib[0;1m ---[m
[[1;34mINFO[m] Nothing to compile - all classes are up to date.
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-surefire-plugin:3.5.6:test[m [1m(default-test)[m @ [36mcommon-lib[0;1m ---[m
[[1;34mINFO[m] Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[[1;34mINFO[m] 
[[1;34mINFO[m] -------------------------------------------------------
[[1;34mINFO[m]  T E S T S
[[1;34mINFO[m] -------------------------------------------------------
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.config.[1mJpaAutoConfigurationTest[m
[[1;34mINFO[m] Running [1m状态交互：AuditorAware 不抛异常契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.084 s -- in [1m状态交互：AuditorAware 不抛异常契约[m
[[1;34mINFO[m] Running [1m边界条件：CurrentUserHolder 无用户时行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in [1m边界条件：CurrentUserHolder 无用户时行为契约[m
[[1;34mINFO[m] Running [1m正常路径：CurrentUserHolder 有用户时行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1m正常路径：CurrentUserHolder 有用户时行为契约[m
[[1;34mINFO[m] Running [1m正常路径：auditorAware Bean 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in [1m正常路径：auditorAware Bean 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.134 s -- in com.neusoft.cloudclinic.common.config.[1mJpaAutoConfigurationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.event.[1mEventEnvelopeTest[m
[[1;34mINFO[m] Running [1m不可变数据载体契约：EventEnvelope 无状态变化方法[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1m不可变数据载体契约：EventEnvelope 无状态变化方法[m
[[1;34mINFO[m] Running [1m泛型行为契约：payload 类型安全[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1m泛型行为契约：payload 类型安全[m
[[1;34mINFO[m] Running [1m正常路径：setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1m正常路径：setter 行为契约[m
[[1;34mINFO[m] Running [1m边界条件：无参构造行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m边界条件：无参构造行为契约[m
[[1;34mINFO[m] Running [1m正常路径：全参构造行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1m正常路径：全参构造行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.040 s -- in com.neusoft.cloudclinic.common.event.[1mEventEnvelopeTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mBaseEntityTest[m
[[1;34mINFO[m] Running [1m状态交互：子类实例独立，互不影响[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1m状态交互：子类实例独立，互不影响[m
[[1;34mINFO[m] Running [1m后置条件：子类继承 BaseEntity 的公开接口[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1m后置条件：子类继承 BaseEntity 的公开接口[m
[[1;34mINFO[m] Running [1m前置条件：新建实例所有审计字段为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in [1m前置条件：新建实例所有审计字段为 null[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.021 s -- in com.neusoft.cloudclinic.common.domain.[1mBaseEntityTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mOperationAuditTest[m
[[1;34mINFO[m] Running [1m状态交互：OperationAudit 完整审计记录构建[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m状态交互：OperationAudit 完整审计记录构建[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.023 s -- in com.neusoft.cloudclinic.common.domain.[1mOperationAuditTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mOutboxEventTest[m
[[1;34mINFO[m] Running [1mOutboxStatus 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.017 s -- in [1mOutboxStatus 枚举行为契约[m
[[1;34mINFO[m] Running [1m状态交互：OutboxEvent 状态推进契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in [1m状态交互：OutboxEvent 状态推进契约[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m15[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.014 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.053 s -- in com.neusoft.cloudclinic.common.domain.[1mOutboxEventTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mOutboxDeliveryTest[m
[[1;34mINFO[m] Running [1mArchiveImpact 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in [1mArchiveImpact 枚举行为契约[m
[[1;34mINFO[m] Running [1mDeliveryStatus 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in [1mDeliveryStatus 枚举行为契约[m
[[1;34mINFO[m] Running [1m状态交互：OutboxDelivery 投递状态推进契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m9[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1m状态交互：OutboxDelivery 投递状态推进契约[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m9[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m14[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.014 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.055 s -- in com.neusoft.cloudclinic.common.domain.[1mOutboxDeliveryTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mIdempotencyRecordTest[m
[[1;34mINFO[m] Running [1mIdempotencyStatus 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1mIdempotencyStatus 枚举行为契约[m
[[1;34mINFO[m] Running [1m状态交互：IdempotencyRecord 状态推进契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in [1m状态交互：IdempotencyRecord 状态推进契约[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.001 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.022 s -- in com.neusoft.cloudclinic.common.domain.[1mIdempotencyRecordTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mInboxEventTest[m
[[1;34mINFO[m] Running [1mInboxStatus 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in [1mInboxStatus 枚举行为契约[m
[[1;34mINFO[m] Running [1m状态交互：InboxEvent 状态推进契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in [1m状态交互：InboxEvent 状态推进契约[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m16[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.031 s -- in com.neusoft.cloudclinic.common.domain.[1mInboxEventTest[m
[[1;34mINFO[m] 
[[1;34mINFO[m] Results:
[[1;34mINFO[m] 
[[1;34mINFO[m] [1;32mTests run: 184, Failures: 0, Errors: 0, Skipped: 0[m
[[1;34mINFO[m] 
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m----------------------< [0;36mcom.neusoft:auth-service[0;1m >----------------------[m
[[1;34mINFO[m] [1mBuilding auth-service 0.0.1-SNAPSHOT                               [4/4][m
[[1;34mINFO[m] [1m--------------------------------[ jar ]---------------------------------[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-enforcer-plugin:3.5.0:enforce[m [1m(enforce-versions)[m @ [36mauth-service[0;1m ---[m
[[1;34mINFO[m] Rule 1: org.apache.maven.enforcer.rules.dependency.DependencyConvergence passed
[[1;34mINFO[m] Ignoring requireUpperBoundDeps in org.yaml:snakeyaml
[[1;34mINFO[m] Rule 2: org.apache.maven.enforcer.rules.dependency.RequireUpperBoundDeps passed
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-resources-plugin:3.3.1:resources[m [1m(default-resources)[m @ [36mauth-service[0;1m ---[m
[[1;34mINFO[m] Copying 1 resource from src/main/resources to target/classes
[[1;34mINFO[m] Copying 2 resources from src/main/resources to target/classes
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-compiler-plugin:3.14.1:compile[m [1m(default-compile)[m @ [36mauth-service[0;1m ---[m
[[1;34mINFO[m] Nothing to compile - all classes are up to date.
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-resources-plugin:3.3.1:testResources[m [1m(default-testResources)[m @ [36mauth-service[0;1m ---[m
[[1;34mINFO[m] skip non existing resourceDirectory /root/work/backend-services/auth-service/src/test/resources
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-compiler-plugin:3.14.1:testCompile[m [1m(default-testCompile)[m @ [36mauth-service[0;1m ---[m
[[1;34mINFO[m] Nothing to compile - all classes are up to date.
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-surefire-plugin:3.5.6:test[m [1m(default-test)[m @ [36mauth-service[0;1m ---[m
[[1;34mINFO[m] Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[[1;34mINFO[m] 
[[1;34mINFO[m] -------------------------------------------------------
[[1;34mINFO[m]  T E S T S
[[1;34mINFO[m] -------------------------------------------------------
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.controller.[1mInternalAuthControllerTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T04:32:19.054Z  INFO 105928 --- [auth-service] [           main] c.n.c.a.c.InternalAuthControllerTest     : Starting InternalAuthControllerTest using Java 17.0.19 with PID 105928 (started by root in /root/work/backend-services/auth-service)
2026-06-17T04:32:19.058Z  INFO 105928 --- [auth-service] [           main] c.n.c.a.c.InternalAuthControllerTest     : No active profile set, falling back to 1 default profile: "default"
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
2026-06-17T04:32:21.104Z  WARN 105928 --- [auth-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 644b4046-938a-40d1-83ee-deb9d8b17e61

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-17T04:32:21.111Z  INFO 105928 --- [auth-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-17T04:32:21.258Z  INFO 105928 --- [auth-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-17T04:32:21.259Z  INFO 105928 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-17T04:32:21.261Z  INFO 105928 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-06-17T04:32:21.288Z  INFO 105928 --- [auth-service] [           main] c.n.c.a.c.InternalAuthControllerTest     : Started InternalAuthControllerTest in 2.569 seconds (process running for 3.47)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 3.270 s -- in com.neusoft.cloudclinic.auth.controller.[1mInternalAuthControllerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.controller.[1mAuthControllerTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T04:32:21.787Z  INFO 105928 --- [auth-service] [           main] c.n.c.a.controller.AuthControllerTest    : Starting AuthControllerTest using Java 17.0.19 with PID 105928 (started by root in /root/work/backend-services/auth-service)
2026-06-17T04:32:21.788Z  INFO 105928 --- [auth-service] [           main] c.n.c.a.controller.AuthControllerTest    : No active profile set, falling back to 1 default profile: "default"
2026-06-17T04:32:22.084Z  WARN 105928 --- [auth-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 141c69ef-30b9-4d56-a78d-8d302d5b71f6

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-17T04:32:22.085Z  INFO 105928 --- [auth-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-17T04:32:22.097Z  INFO 105928 --- [auth-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-17T04:32:22.097Z  INFO 105928 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-17T04:32:22.098Z  INFO 105928 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
2026-06-17T04:32:22.109Z  INFO 105928 --- [auth-service] [           main] c.n.c.a.controller.AuthControllerTest    : Started AuthControllerTest in 0.364 seconds (process running for 4.29)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.562 s -- in com.neusoft.cloudclinic.auth.controller.[1mAuthControllerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.config.[1mAuthSecurityConfigTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T04:32:22.332Z  INFO 105928 --- [auth-service] [           main] c.n.c.a.config.AuthSecurityConfigTest    : Starting AuthSecurityConfigTest using Java 17.0.19 with PID 105928 (started by root in /root/work/backend-services/auth-service)
2026-06-17T04:32:22.332Z  INFO 105928 --- [auth-service] [           main] c.n.c.a.config.AuthSecurityConfigTest    : No active profile set, falling back to 1 default profile: "default"
2026-06-17T04:32:22.759Z  WARN 105928 --- [auth-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: f3086e8c-e8fa-4c0b-aae3-b31f0c2931a5

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-17T04:32:22.760Z  INFO 105928 --- [auth-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-17T04:32:22.904Z  INFO 105928 --- [auth-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-17T04:32:22.905Z  INFO 105928 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-17T04:32:22.906Z  INFO 105928 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-06-17T04:32:22.917Z  INFO 105928 --- [auth-service] [           main] c.n.c.a.config.AuthSecurityConfigTest    : Started AuthSecurityConfigTest in 0.615 seconds (process running for 5.098)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.744 s -- in com.neusoft.cloudclinic.auth.config.[1mAuthSecurityConfigTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.[1mAuthServiceApplicationTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.036 s -- in com.neusoft.cloudclinic.auth.[1mAuthServiceApplicationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.domain.[1mRoleDefinitionTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in com.neusoft.cloudclinic.auth.domain.[1mRoleDefinitionTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.domain.[1mPermissionDefinitionTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.001 s -- in com.neusoft.cloudclinic.auth.domain.[1mPermissionDefinitionTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.domain.[1mUserAccountTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in com.neusoft.cloudclinic.auth.domain.[1mUserAccountTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.domain.[1mRefreshTokenTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in com.neusoft.cloudclinic.auth.domain.[1mRefreshTokenTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.application.[1mServiceTokenGuardTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.096 s -- in com.neusoft.cloudclinic.auth.application.[1mServiceTokenGuardTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.application.[1mAuthApplicationServiceTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m23[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.549 s -- in com.neusoft.cloudclinic.auth.application.[1mAuthApplicationServiceTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.security.[1mCurrentUserAuthenticationTokenTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.001 s -- in com.neusoft.cloudclinic.auth.security.[1mCurrentUserAuthenticationTokenTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.security.[1mJsonAuthenticationEntryPointTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in com.neusoft.cloudclinic.auth.security.[1mJsonAuthenticationEntryPointTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.security.[1mAuthJwtAuthenticationFilterTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.056 s -- in com.neusoft.cloudclinic.auth.security.[1mAuthJwtAuthenticationFilterTest[m
[[1;34mINFO[m] 
[[1;34mINFO[m] Results:
[[1;34mINFO[m] 
[[1;34mINFO[m] [1;32mTests run: 67, Failures: 0, Errors: 0, Skipped: 0[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] [1mReactor Summary for backend-services 0.0.1-SNAPSHOT:[m
[[1;34mINFO[m] 
[[1;34mINFO[m] backend-services ................................... [1;32mSUCCESS[m [  0.230 s]
[[1;34mINFO[m] common-lib-core .................................... [1;32mSUCCESS[m [  8.818 s]
[[1;34mINFO[m] common-lib ......................................... [1;32mSUCCESS[m [  1.074 s]
[[1;34mINFO[m] auth-service ....................................... [1;32mSUCCESS[m [  6.157 s]
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] [1;32mBUILD SUCCESS[m
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] Total time:  16.591 s
[[1;34mINFO[m] Finished at: 2026-06-17T04:32:23Z
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m

```
