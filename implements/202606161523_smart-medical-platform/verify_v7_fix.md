# 验证报告（v7_fix）

## 结果
PASSED

## 统计
- 通过：588
- 失败：0
- 跳过：1

## 测试执行日志

执行目录：/root/work/backend-services
实际命令：mvn -pl patient-service,auth-service -am test -DskipITs

[[1;34mINFO[m] Scanning for projects...
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] [1mReactor Build Order:[m
[[1;34mINFO[m] 
[[1;34mINFO[m] backend-services                                                   [pom]
[[1;34mINFO[m] common-lib-core                                                    [jar]
[[1;34mINFO[m] common-lib                                                         [jar]
[[1;34mINFO[m] auth-service                                                       [jar]
[[1;34mINFO[m] patient-service                                                    [jar]
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--------------------< [0;36mcom.neusoft:backend-services[0;1m >--------------------[m
[[1;34mINFO[m] [1mBuilding backend-services 0.0.1-SNAPSHOT                           [1/5][m
[[1;34mINFO[m] [1m--------------------------------[ pom ]---------------------------------[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-enforcer-plugin:3.5.0:enforce[m [1m(enforce-versions)[m @ [36mbackend-services[0;1m ---[m
[[1;34mINFO[m] Rule 0: org.apache.maven.enforcer.rules.version.RequireJavaVersion passed
[[1;34mINFO[m] Rule 1: org.apache.maven.enforcer.rules.dependency.DependencyConvergence passed
[[1;34mINFO[m] Rule 2: org.apache.maven.enforcer.rules.dependency.RequireUpperBoundDeps passed
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--------------------< [0;36mcom.neusoft:common-lib-core[0;1m >---------------------[m
[[1;34mINFO[m] [1mBuilding common-lib-core 0.0.1-SNAPSHOT                            [2/5][m
[[1;34mINFO[m] [1m--------------------------------[ jar ]---------------------------------[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-enforcer-plugin:3.5.0:enforce[m [1m(enforce-versions)[m @ [36mcommon-lib-core[0;1m ---[m
[[1;34mINFO[m] Rule 1: org.apache.maven.enforcer.rules.dependency.DependencyConvergence passed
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
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in [1mJavaTimeModule 注册[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.263 s -- in com.neusoft.cloudclinic.common.config.[1mJacksonConfigTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.config.[1mOpenApiConfigTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.013 s -- in com.neusoft.cloudclinic.common.config.[1mOpenApiConfigTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.[1mDependencyIsolationTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in com.neusoft.cloudclinic.common.[1mDependencyIsolationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mResultTest[m
[[1;34mINFO[m] Running [1m状态交互：success 和 failure 的 traceId 不同[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.021 s -- in [1m状态交互：success 和 failure 的 traceId 不同[m
[[1;34mINFO[m] Running [1mfailureWithDetail(ErrorCode, String, ErrorDetail)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in [1mfailureWithDetail(ErrorCode, String, ErrorDetail)[m
[[1;34mINFO[m] Running [1mfailure(ErrorCode, String message)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1mfailure(ErrorCode, String message)[m
[[1;34mINFO[m] Running [1mfailure(ErrorCode)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in [1mfailure(ErrorCode)[m
[[1;34mINFO[m] Running [1msuccess(String message, T data)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1msuccess(String message, T data)[m
[[1;34mINFO[m] Running [1msuccess(T data)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.015 s -- in [1msuccess(T data)[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.076 s -- in com.neusoft.cloudclinic.common.api.[1mResultTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mPageRequestTest[m
[[1;34mINFO[m] Running [1mgetter/setter[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1mgetter/setter[m
[[1;34mINFO[m] Running [1m默认值[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1m默认值[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.016 s -- in com.neusoft.cloudclinic.common.api.[1mPageRequestTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mErrorDetailTest[m
[[1;34mINFO[m] Running [1m静态工厂方法 of()[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in [1m静态工厂方法 of()[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in com.neusoft.cloudclinic.common.api.[1mErrorDetailTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mPageResultTest[m
[[1;34mINFO[m] Running [1m静态工厂方法 of()[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.023 s -- in [1m静态工厂方法 of()[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.025 s -- in com.neusoft.cloudclinic.common.api.[1mPageResultTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mErrorCodeTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in com.neusoft.cloudclinic.common.api.[1mErrorCodeTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.exception.[1mBusinessExceptionTest[m
[[1;34mINFO[m] Running [1m不可变性[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1m不可变性[m
[[1;34mINFO[m] Running [1m构造函数：BusinessException(ErrorCode, String, ErrorDetail)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1m构造函数：BusinessException(ErrorCode, String, ErrorDetail)[m
[[1;34mINFO[m] Running [1m构造函数：BusinessException(ErrorCode, String)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m构造函数：BusinessException(ErrorCode, String)[m
[[1;34mINFO[m] Running [1m构造函数：BusinessException(ErrorCode)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1m构造函数：BusinessException(ErrorCode)[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.019 s -- in com.neusoft.cloudclinic.common.exception.[1mBusinessExceptionTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.exception.[1mCommonMvcExceptionAutoConfigurationTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.203 s -- in com.neusoft.cloudclinic.common.exception.[1mCommonMvcExceptionAutoConfigurationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.exception.[1mGlobalExceptionHandlerTest[m
[[1;34mINFO[m] Running [1mhandleException[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in [1mhandleException[m
[[1;34mINFO[m] Running [1mhandleHttpMessageNotReadable[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1mhandleHttpMessageNotReadable[m
[[1;34mINFO[m] Running [1mhandleConstraintViolation[m
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.723 s -- in [1mhandleConstraintViolation[m
[[1;34mINFO[m] Running [1mhandleMethodArgumentNotValid[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.020 s -- in [1mhandleMethodArgumentNotValid[m
[[1;34mINFO[m] Running [1mhandleBusinessException[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in [1mhandleBusinessException[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.779 s -- in com.neusoft.cloudclinic.common.exception.[1mGlobalExceptionHandlerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mSecurityAutoConfigurationTest[m
[[1;34mINFO[m] Running [1mBean 创建行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.222 s -- in [1mBean 创建行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.226 s -- in com.neusoft.cloudclinic.common.security.[1mSecurityAutoConfigurationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mServiceTokenProviderTest[m
[[1;34mINFO[m] Running [1mServiceTokenProperties 默认值行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1mServiceTokenProperties 默认值行为契约[m
[[1;34mINFO[m] Running [1m构造前置条件行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in [1m构造前置条件行为契约[m
[[1;34mINFO[m] Running [1mparseClaims 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.118 s -- in [1mparseClaims 行为契约[m
[[1;34mINFO[m] Running [1mvalidateScope 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.024 s -- in [1mvalidateScope 行为契约[m
[[1;34mINFO[m] Running [1mparseAndValidate 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.543 s -- in [1mparseAndValidate 行为契约[m
[[1;34mINFO[m] Running [1mgenerateToken 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.025 s -- in [1mgenerateToken 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.737 s -- in com.neusoft.cloudclinic.common.security.[1mServiceTokenProviderTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mCurrentUserInfoTest[m
[[1;34mINFO[m] Running [1m全参构造行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1m全参构造行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in com.neusoft.cloudclinic.common.security.[1mCurrentUserInfoTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mCurrentUserHolderTest[m
[[1;34mINFO[m] Running [1m线程隔离行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1m线程隔离行为契约[m
[[1;34mINFO[m] Running [1mclear 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in [1mclear 行为契约[m
[[1;34mINFO[m] Running [1mset/get 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1mset/get 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.018 s -- in com.neusoft.cloudclinic.common.security.[1mCurrentUserHolderTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mJwtTokenProviderTest[m
[[1;34mINFO[m] Running [1mJwtProperties 默认值行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in [1mJwtProperties 默认值行为契约[m
[[1;34mINFO[m] Running [1m构造前置条件行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1m构造前置条件行为契约[m
[[1;34mINFO[m] Running [1mnullable claims 字段边界条件[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.013 s -- in [1mnullable claims 字段边界条件[m
[[1;34mINFO[m] Running [1mclaims 字段提取行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m11[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.025 s -- in [1mclaims 字段提取行为契约[m
[[1;34mINFO[m] Running [1mvalidateToken 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.510 s -- in [1mvalidateToken 行为契约[m
[[1;34mINFO[m] Running [1mparseClaims 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.001 s -- in [1mparseClaims 行为契约[m
[[1;34mINFO[m] Running [1mparseToken 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.522 s -- in [1mparseToken 行为契约[m
[[1;34mINFO[m] Running [1mgenerateAccessToken 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m9[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.016 s -- in [1mgenerateAccessToken 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 3.099 s -- in com.neusoft.cloudclinic.common.security.[1mJwtTokenProviderTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mCurrentUserArgumentResolverTest[m
[[1;34mINFO[m] Running [1mresolveArgument 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.138 s -- in [1mresolveArgument 行为契约[m
[[1;34mINFO[m] Running [1msupportsParameter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1msupportsParameter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.147 s -- in com.neusoft.cloudclinic.common.security.[1mCurrentUserArgumentResolverTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mSecurityConstantsTest[m
[[1;34mINFO[m] Running [1m私有构造行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1m私有构造行为契约[m
[[1;34mINFO[m] Running [1m常量值行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m11[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m常量值行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in com.neusoft.cloudclinic.common.security.[1mSecurityConstantsTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mCurrentUserWebMvcConfigurerFactoryBeanTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in com.neusoft.cloudclinic.common.security.[1mCurrentUserWebMvcConfigurerFactoryBeanTest[m
[[1;34mINFO[m] 
[[1;34mINFO[m] Results:
[[1;34mINFO[m] 
[[1;34mINFO[m] [1;32mTests run: 190, Failures: 0, Errors: 0, Skipped: 0[m
[[1;34mINFO[m] 
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m-----------------------< [0;36mcom.neusoft:common-lib[0;1m >-----------------------[m
[[1;34mINFO[m] [1mBuilding common-lib 0.0.1-SNAPSHOT                                 [3/5][m
[[1;34mINFO[m] [1m--------------------------------[ jar ]---------------------------------[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-enforcer-plugin:3.5.0:enforce[m [1m(enforce-versions)[m @ [36mcommon-lib[0;1m ---[m
[[1;34mINFO[m] Rule 1: org.apache.maven.enforcer.rules.dependency.DependencyConvergence passed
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
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.070 s -- in [1m状态交互：AuditorAware 不抛异常契约[m
[[1;34mINFO[m] Running [1m边界条件：CurrentUserHolder 无用户时行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in [1m边界条件：CurrentUserHolder 无用户时行为契约[m
[[1;34mINFO[m] Running [1m正常路径：CurrentUserHolder 有用户时行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in [1m正常路径：CurrentUserHolder 有用户时行为契约[m
[[1;34mINFO[m] Running [1m正常路径：auditorAware Bean 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1m正常路径：auditorAware Bean 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.124 s -- in com.neusoft.cloudclinic.common.config.[1mJpaAutoConfigurationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.event.[1mEventEnvelopeTest[m
[[1;34mINFO[m] Running [1m不可变数据载体契约：EventEnvelope 无状态变化方法[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in [1m不可变数据载体契约：EventEnvelope 无状态变化方法[m
[[1;34mINFO[m] Running [1m泛型行为契约：payload 类型安全[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in [1m泛型行为契约：payload 类型安全[m
[[1;34mINFO[m] Running [1m正常路径：setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1m正常路径：setter 行为契约[m
[[1;34mINFO[m] Running [1m边界条件：无参构造行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m边界条件：无参构造行为契约[m
[[1;34mINFO[m] Running [1m正常路径：全参构造行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1m正常路径：全参构造行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.046 s -- in com.neusoft.cloudclinic.common.event.[1mEventEnvelopeTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mBaseEntityTest[m
[[1;34mINFO[m] Running [1m状态交互：子类实例独立，互不影响[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m状态交互：子类实例独立，互不影响[m
[[1;34mINFO[m] Running [1m后置条件：子类继承 BaseEntity 的公开接口[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1m后置条件：子类继承 BaseEntity 的公开接口[m
[[1;34mINFO[m] Running [1m前置条件：新建实例所有审计字段为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in [1m前置条件：新建实例所有审计字段为 null[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.020 s -- in com.neusoft.cloudclinic.common.domain.[1mBaseEntityTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mOperationAuditTest[m
[[1;34mINFO[m] Running [1m状态交互：OperationAudit 完整审计记录构建[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in [1m状态交互：OperationAudit 完整审计记录构建[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.029 s -- in com.neusoft.cloudclinic.common.domain.[1mOperationAuditTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mOutboxEventTest[m
[[1;34mINFO[m] Running [1mOutboxStatus 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.016 s -- in [1mOutboxStatus 枚举行为契约[m
[[1;34mINFO[m] Running [1m状态交互：OutboxEvent 状态推进契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.013 s -- in [1m状态交互：OutboxEvent 状态推进契约[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m15[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.018 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.059 s -- in com.neusoft.cloudclinic.common.domain.[1mOutboxEventTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mOutboxDeliveryTest[m
[[1;34mINFO[m] Running [1mArchiveImpact 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1mArchiveImpact 枚举行为契约[m
[[1;34mINFO[m] Running [1mDeliveryStatus 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1mDeliveryStatus 枚举行为契约[m
[[1;34mINFO[m] Running [1m状态交互：OutboxDelivery 投递状态推进契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m9[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in [1m状态交互：OutboxDelivery 投递状态推进契约[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m9[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m14[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.052 s -- in com.neusoft.cloudclinic.common.domain.[1mOutboxDeliveryTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mIdempotencyRecordTest[m
[[1;34mINFO[m] Running [1mIdempotencyStatus 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1mIdempotencyStatus 枚举行为契约[m
[[1;34mINFO[m] Running [1m状态交互：IdempotencyRecord 状态推进契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1m状态交互：IdempotencyRecord 状态推进契约[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.023 s -- in com.neusoft.cloudclinic.common.domain.[1mIdempotencyRecordTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mInboxEventTest[m
[[1;34mINFO[m] Running [1mInboxStatus 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in [1mInboxStatus 枚举行为契约[m
[[1;34mINFO[m] Running [1m状态交互：InboxEvent 状态推进契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in [1m状态交互：InboxEvent 状态推进契约[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m16[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.039 s -- in com.neusoft.cloudclinic.common.domain.[1mInboxEventTest[m
[[1;34mINFO[m] 
[[1;34mINFO[m] Results:
[[1;34mINFO[m] 
[[1;34mINFO[m] [1;32mTests run: 184, Failures: 0, Errors: 0, Skipped: 0[m
[[1;34mINFO[m] 
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m----------------------< [0;36mcom.neusoft:auth-service[0;1m >----------------------[m
[[1;34mINFO[m] [1mBuilding auth-service 0.0.1-SNAPSHOT                               [4/5][m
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
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.controller.[1mInternalPatientAuthControllerTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T16:30:11.112Z  INFO 277106 --- [auth-service] [           main] .c.a.c.InternalPatientAuthControllerTest : Starting InternalPatientAuthControllerTest using Java 17.0.19 with PID 277106 (started by root in /root/work/backend-services/auth-service)
2026-06-17T16:30:11.114Z  INFO 277106 --- [auth-service] [           main] .c.a.c.InternalPatientAuthControllerTest : No active profile set, falling back to 1 default profile: "default"
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
2026-06-17T16:30:12.799Z  WARN 277106 --- [auth-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 1a84995d-52d1-4492-8f17-0b74c8c6cc95

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-17T16:30:12.806Z  INFO 277106 --- [auth-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-17T16:30:12.925Z  INFO 277106 --- [auth-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-17T16:30:12.925Z  INFO 277106 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-17T16:30:12.927Z  INFO 277106 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-06-17T16:30:12.950Z  INFO 277106 --- [auth-service] [           main] .c.a.c.InternalPatientAuthControllerTest : Started InternalPatientAuthControllerTest in 2.175 seconds (process running for 3.058)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.747 s -- in com.neusoft.cloudclinic.auth.controller.[1mInternalPatientAuthControllerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.controller.[1mInternalAuthControllerTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T16:30:13.350Z  INFO 277106 --- [auth-service] [           main] c.n.c.a.c.InternalAuthControllerTest     : Starting InternalAuthControllerTest using Java 17.0.19 with PID 277106 (started by root in /root/work/backend-services/auth-service)
2026-06-17T16:30:13.351Z  INFO 277106 --- [auth-service] [           main] c.n.c.a.c.InternalAuthControllerTest     : No active profile set, falling back to 1 default profile: "default"
2026-06-17T16:30:13.645Z  WARN 277106 --- [auth-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 6036cc75-674b-48e4-9a02-d53f06f23824

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-17T16:30:13.646Z  INFO 277106 --- [auth-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-17T16:30:13.659Z  INFO 277106 --- [auth-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-17T16:30:13.660Z  INFO 277106 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-17T16:30:13.660Z  INFO 277106 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
2026-06-17T16:30:13.667Z  INFO 277106 --- [auth-service] [           main] c.n.c.a.c.InternalAuthControllerTest     : Started InternalAuthControllerTest in 0.353 seconds (process running for 3.775)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.568 s -- in com.neusoft.cloudclinic.auth.controller.[1mInternalAuthControllerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.controller.[1mAuthControllerTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T16:30:13.901Z  INFO 277106 --- [auth-service] [           main] c.n.c.a.controller.AuthControllerTest    : Starting AuthControllerTest using Java 17.0.19 with PID 277106 (started by root in /root/work/backend-services/auth-service)
2026-06-17T16:30:13.901Z  INFO 277106 --- [auth-service] [           main] c.n.c.a.controller.AuthControllerTest    : No active profile set, falling back to 1 default profile: "default"
2026-06-17T16:30:14.077Z  WARN 277106 --- [auth-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: b5bcdc1d-344d-40f8-98d5-308aea924c67

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-17T16:30:14.078Z  INFO 277106 --- [auth-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-17T16:30:14.093Z  INFO 277106 --- [auth-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-17T16:30:14.093Z  INFO 277106 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-17T16:30:14.094Z  INFO 277106 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-06-17T16:30:14.101Z  INFO 277106 --- [auth-service] [           main] c.n.c.a.controller.AuthControllerTest    : Started AuthControllerTest in 0.226 seconds (process running for 4.209)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.385 s -- in com.neusoft.cloudclinic.auth.controller.[1mAuthControllerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.config.[1mAuthSecurityConfigTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T16:30:14.281Z  INFO 277106 --- [auth-service] [           main] c.n.c.a.config.AuthSecurityConfigTest    : Starting AuthSecurityConfigTest using Java 17.0.19 with PID 277106 (started by root in /root/work/backend-services/auth-service)
2026-06-17T16:30:14.281Z  INFO 277106 --- [auth-service] [           main] c.n.c.a.config.AuthSecurityConfigTest    : No active profile set, falling back to 1 default profile: "default"
2026-06-17T16:30:14.599Z  WARN 277106 --- [auth-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: a2217f2c-ee68-4b69-b1b8-d18633d58543

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-17T16:30:14.600Z  INFO 277106 --- [auth-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-17T16:30:14.672Z  INFO 277106 --- [auth-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-17T16:30:14.672Z  INFO 277106 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-17T16:30:14.673Z  INFO 277106 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-06-17T16:30:14.679Z  INFO 277106 --- [auth-service] [           main] c.n.c.a.config.AuthSecurityConfigTest    : Started AuthSecurityConfigTest in 0.42 seconds (process running for 4.788)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.513 s -- in com.neusoft.cloudclinic.auth.config.[1mAuthSecurityConfigTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.[1mAuthServiceApplicationTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.032 s -- in com.neusoft.cloudclinic.auth.[1mAuthServiceApplicationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.[1mCommonLibCoreMvcAutoConfigurationIntegrationTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.060 s -- in com.neusoft.cloudclinic.auth.[1mCommonLibCoreMvcAutoConfigurationIntegrationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.dto.[1mInternalPatientLoginResponseTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in com.neusoft.cloudclinic.auth.dto.[1mInternalPatientLoginResponseTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.dto.[1mInternalPatientLoginRequestTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in com.neusoft.cloudclinic.auth.dto.[1mInternalPatientLoginRequestTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.domain.[1mRoleDefinitionTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in com.neusoft.cloudclinic.auth.domain.[1mRoleDefinitionTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.domain.[1mPermissionDefinitionTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in com.neusoft.cloudclinic.auth.domain.[1mPermissionDefinitionTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.domain.[1mUserAccountTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in com.neusoft.cloudclinic.auth.domain.[1mUserAccountTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.domain.[1mRefreshTokenTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in com.neusoft.cloudclinic.auth.domain.[1mRefreshTokenTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.application.[1mPatientInternalLoginServiceTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.197 s -- in com.neusoft.cloudclinic.auth.application.[1mPatientInternalLoginServiceTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.application.[1mServiceTokenGuardTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.085 s -- in com.neusoft.cloudclinic.auth.application.[1mServiceTokenGuardTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.application.[1mAuthApplicationServiceTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m23[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.276 s -- in com.neusoft.cloudclinic.auth.application.[1mAuthApplicationServiceTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.security.[1mCurrentUserAuthenticationTokenTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.001 s -- in com.neusoft.cloudclinic.auth.security.[1mCurrentUserAuthenticationTokenTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.security.[1mJsonAuthenticationEntryPointTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in com.neusoft.cloudclinic.auth.security.[1mJsonAuthenticationEntryPointTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.security.[1mAuthJwtAuthenticationFilterTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.036 s -- in com.neusoft.cloudclinic.auth.security.[1mAuthJwtAuthenticationFilterTest[m
[[1;34mINFO[m] 
[[1;34mINFO[m] Results:
[[1;34mINFO[m] 
[[1;34mINFO[m] [1;32mTests run: 94, Failures: 0, Errors: 0, Skipped: 0[m
[[1;34mINFO[m] 
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--------------------< [0;36mcom.neusoft:patient-service[0;1m >---------------------[m
[[1;34mINFO[m] [1mBuilding patient-service 0.0.1-SNAPSHOT                            [5/5][m
[[1;34mINFO[m] [1m--------------------------------[ jar ]---------------------------------[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-enforcer-plugin:3.5.0:enforce[m [1m(enforce-versions)[m @ [36mpatient-service[0;1m ---[m
[[1;34mINFO[m] Rule 1: org.apache.maven.enforcer.rules.dependency.DependencyConvergence passed
[[1;34mINFO[m] Ignoring requireUpperBoundDeps in org.yaml:snakeyaml
[[1;34mINFO[m] Rule 2: org.apache.maven.enforcer.rules.dependency.RequireUpperBoundDeps passed
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-resources-plugin:3.3.1:resources[m [1m(default-resources)[m @ [36mpatient-service[0;1m ---[m
[[1;34mINFO[m] Copying 1 resource from src/main/resources to target/classes
[[1;34mINFO[m] Copying 2 resources from src/main/resources to target/classes
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-compiler-plugin:3.14.1:compile[m [1m(default-compile)[m @ [36mpatient-service[0;1m ---[m
[[1;34mINFO[m] Nothing to compile - all classes are up to date.
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-resources-plugin:3.3.1:testResources[m [1m(default-testResources)[m @ [36mpatient-service[0;1m ---[m
[[1;34mINFO[m] skip non existing resourceDirectory /root/work/backend-services/patient-service/src/test/resources
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-compiler-plugin:3.14.1:testCompile[m [1m(default-testCompile)[m @ [36mpatient-service[0;1m ---[m
[[1;34mINFO[m] Nothing to compile - all classes are up to date.
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-surefire-plugin:3.5.6:test[m [1m(default-test)[m @ [36mpatient-service[0;1m ---[m
[[1;34mINFO[m] Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[[1;34mINFO[m] 
[[1;34mINFO[m] -------------------------------------------------------
[[1;34mINFO[m]  T E S T S
[[1;34mINFO[m] -------------------------------------------------------
[[1;34mINFO[m] Running com.neusoft.cloudclinic.patient.[1mPatientServiceApplicationTest[m
[[1;33mWARNING[m] [1;33mTests [0;1mrun: [0;1m1[m, Failures: 0, Errors: 0, [1;33mSkipped: [0;1;33m1[m, Time elapsed: 0.008 s -- in com.neusoft.cloudclinic.patient.[1mPatientServiceApplicationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.patient.controller.[1mPatientProfileControllerTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T16:30:16.777Z  INFO 277225 --- [patient-service] [           main] c.n.c.p.c.PatientProfileControllerTest   : Starting PatientProfileControllerTest using Java 17.0.19 with PID 277225 (started by root in /root/work/backend-services/patient-service)
2026-06-17T16:30:16.780Z  INFO 277225 --- [patient-service] [           main] c.n.c.p.c.PatientProfileControllerTest   : No active profile set, falling back to 1 default profile: "default"
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
2026-06-17T16:30:18.332Z  WARN 277225 --- [patient-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 5f6812b9-9f6d-4175-ad99-90c8184655bf

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-17T16:30:18.339Z  INFO 277225 --- [patient-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-17T16:30:18.464Z  INFO 277225 --- [patient-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-17T16:30:18.464Z  INFO 277225 --- [patient-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-17T16:30:18.466Z  INFO 277225 --- [patient-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-06-17T16:30:18.492Z  INFO 277225 --- [patient-service] [           main] c.n.c.p.c.PatientProfileControllerTest   : Started PatientProfileControllerTest in 2.028 seconds (process running for 2.862)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.571 s -- in com.neusoft.cloudclinic.patient.controller.[1mPatientProfileControllerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.patient.controller.[1mPreConsultationControllerTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T16:30:18.868Z  INFO 277225 --- [patient-service] [           main] c.n.c.p.c.PreConsultationControllerTest  : Starting PreConsultationControllerTest using Java 17.0.19 with PID 277225 (started by root in /root/work/backend-services/patient-service)
2026-06-17T16:30:18.869Z  INFO 277225 --- [patient-service] [           main] c.n.c.p.c.PreConsultationControllerTest  : No active profile set, falling back to 1 default profile: "default"
2026-06-17T16:30:19.160Z  WARN 277225 --- [patient-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 367cac2b-fa34-4d9a-ad58-0df4679f3d98

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-17T16:30:19.160Z  INFO 277225 --- [patient-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-17T16:30:19.174Z  INFO 277225 --- [patient-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-17T16:30:19.174Z  INFO 277225 --- [patient-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-17T16:30:19.175Z  INFO 277225 --- [patient-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-06-17T16:30:19.183Z  INFO 277225 --- [patient-service] [           main] c.n.c.p.c.PreConsultationControllerTest  : Started PreConsultationControllerTest in 0.35 seconds (process running for 3.553)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.440 s -- in com.neusoft.cloudclinic.patient.controller.[1mPreConsultationControllerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.patient.controller.[1mPatientCompatControllerTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T16:30:19.295Z  INFO 277225 --- [patient-service] [           main] c.n.c.p.c.PatientCompatControllerTest    : Starting PatientCompatControllerTest using Java 17.0.19 with PID 277225 (started by root in /root/work/backend-services/patient-service)
2026-06-17T16:30:19.295Z  INFO 277225 --- [patient-service] [           main] c.n.c.p.c.PatientCompatControllerTest    : No active profile set, falling back to 1 default profile: "default"
2026-06-17T16:30:19.474Z  WARN 277225 --- [patient-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 96d6c403-1c0c-4910-8621-88b64e182079

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-17T16:30:19.475Z  INFO 277225 --- [patient-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-17T16:30:19.489Z  INFO 277225 --- [patient-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-17T16:30:19.490Z  INFO 277225 --- [patient-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-17T16:30:19.490Z  INFO 277225 --- [patient-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
2026-06-17T16:30:19.496Z  INFO 277225 --- [patient-service] [           main] c.n.c.p.c.PatientCompatControllerTest    : Started PatientCompatControllerTest in 0.226 seconds (process running for 3.867)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.333 s -- in com.neusoft.cloudclinic.patient.controller.[1mPatientCompatControllerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.patient.controller.[1mTriageCompatControllerTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T16:30:19.624Z  INFO 277225 --- [patient-service] [           main] c.n.c.p.c.TriageCompatControllerTest     : Starting TriageCompatControllerTest using Java 17.0.19 with PID 277225 (started by root in /root/work/backend-services/patient-service)
2026-06-17T16:30:19.624Z  INFO 277225 --- [patient-service] [           main] c.n.c.p.c.TriageCompatControllerTest     : No active profile set, falling back to 1 default profile: "default"
2026-06-17T16:30:19.759Z  WARN 277225 --- [patient-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: ee50bf58-2210-4966-9877-d0ef461b8eac

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-17T16:30:19.760Z  INFO 277225 --- [patient-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-17T16:30:19.771Z  INFO 277225 --- [patient-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-17T16:30:19.771Z  INFO 277225 --- [patient-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-17T16:30:19.771Z  INFO 277225 --- [patient-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
2026-06-17T16:30:19.776Z  INFO 277225 --- [patient-service] [           main] c.n.c.p.c.TriageCompatControllerTest     : Started TriageCompatControllerTest in 0.172 seconds (process running for 4.146)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.212 s -- in com.neusoft.cloudclinic.patient.controller.[1mTriageCompatControllerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.patient.controller.[1mInternalPatientControllerTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T16:30:19.836Z  INFO 277225 --- [patient-service] [           main] c.n.c.p.c.InternalPatientControllerTest  : Starting InternalPatientControllerTest using Java 17.0.19 with PID 277225 (started by root in /root/work/backend-services/patient-service)
2026-06-17T16:30:19.836Z  INFO 277225 --- [patient-service] [           main] c.n.c.p.c.InternalPatientControllerTest  : No active profile set, falling back to 1 default profile: "default"
2026-06-17T16:30:19.981Z  WARN 277225 --- [patient-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 8dafb8de-9758-4cc6-9a51-62c8d34fe89f

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-17T16:30:19.982Z  INFO 277225 --- [patient-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-17T16:30:19.990Z  INFO 277225 --- [patient-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-17T16:30:19.991Z  INFO 277225 --- [patient-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-17T16:30:19.991Z  INFO 277225 --- [patient-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
2026-06-17T16:30:19.997Z  INFO 277225 --- [patient-service] [           main] c.n.c.p.c.InternalPatientControllerTest  : Started InternalPatientControllerTest in 0.178 seconds (process running for 4.368)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.268 s -- in com.neusoft.cloudclinic.patient.controller.[1mInternalPatientControllerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.patient.infrastructure.catalog.[1mCatalogClientTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m9[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.101 s -- in com.neusoft.cloudclinic.patient.infrastructure.catalog.[1mCatalogClientTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.patient.infrastructure.ai.[1mMockDegradedPreConsultationAiClientTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m12[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.017 s -- in com.neusoft.cloudclinic.patient.infrastructure.ai.[1mMockDegradedPreConsultationAiClientTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.patient.infrastructure.auth.[1mAuthServiceClientTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.167 s -- in com.neusoft.cloudclinic.patient.infrastructure.auth.[1mAuthServiceClientTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.patient.config.[1mPatientSecurityConfigTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T16:30:20.392Z  INFO 277225 --- [patient-service] [           main] c.n.c.p.c.PatientSecurityConfigTest      : Starting PatientSecurityConfigTest using Java 17.0.19 with PID 277225 (started by root in /root/work/backend-services/patient-service)
2026-06-17T16:30:20.393Z  INFO 277225 --- [patient-service] [           main] c.n.c.p.c.PatientSecurityConfigTest      : No active profile set, falling back to 1 default profile: "default"
2026-06-17T16:30:20.573Z  WARN 277225 --- [patient-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 16933ebe-9f13-40f5-a18a-e691f5617a7d

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-17T16:30:20.574Z  INFO 277225 --- [patient-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-17T16:30:20.632Z  INFO 277225 --- [patient-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-17T16:30:20.632Z  INFO 277225 --- [patient-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-17T16:30:20.633Z  INFO 277225 --- [patient-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-06-17T16:30:20.637Z  INFO 277225 --- [patient-service] [           main] c.n.c.p.c.PatientSecurityConfigTest      : Started PatientSecurityConfigTest in 0.26 seconds (process running for 5.008)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.299 s -- in com.neusoft.cloudclinic.patient.config.[1mPatientSecurityConfigTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.patient.application.[1mPreConsultationApplicationServiceTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m18[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.663 s -- in com.neusoft.cloudclinic.patient.application.[1mPreConsultationApplicationServiceTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.patient.application.[1mPatientLoginApplicationServiceTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m9[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.045 s -- in com.neusoft.cloudclinic.patient.application.[1mPatientLoginApplicationServiceTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.patient.application.[1mPatientApplicationServiceTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m12[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.036 s -- in com.neusoft.cloudclinic.patient.application.[1mPatientApplicationServiceTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.patient.security.[1mJsonAuthenticationEntryPointTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.048 s -- in com.neusoft.cloudclinic.patient.security.[1mJsonAuthenticationEntryPointTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.patient.security.[1mPatientAuthenticationTokenTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in com.neusoft.cloudclinic.patient.security.[1mPatientAuthenticationTokenTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.patient.security.[1mCurrentUserHolderCleanupFilterTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in com.neusoft.cloudclinic.patient.security.[1mCurrentUserHolderCleanupFilterTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.patient.security.[1mServiceTokenGuardTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.062 s -- in com.neusoft.cloudclinic.patient.security.[1mServiceTokenGuardTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.patient.security.[1mPatientJwtAuthenticationFilterTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m9[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.090 s -- in com.neusoft.cloudclinic.patient.security.[1mPatientJwtAuthenticationFilterTest[m
[[1;34mINFO[m] 
[[1;34mINFO[m] Results:
[[1;34mINFO[m] 
[[1;34mINFO[m] Tests run: 121, Failures: 0, Errors: 0, Skipped: 1
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] [1mReactor Summary for backend-services 0.0.1-SNAPSHOT:[m
[[1;34mINFO[m] 
[[1;34mINFO[m] backend-services ................................... [1;32mSUCCESS[m [  0.204 s]
[[1;34mINFO[m] common-lib-core .................................... [1;32mSUCCESS[m [  7.869 s]
[[1;34mINFO[m] common-lib ......................................... [1;32mSUCCESS[m [  1.075 s]
[[1;34mINFO[m] auth-service ....................................... [1;32mSUCCESS[m [  5.822 s]
[[1;34mINFO[m] patient-service .................................... [1;32mSUCCESS[m [  6.134 s]
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] [1;32mBUILD SUCCESS[m
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] Total time:  21.368 s
[[1;34mINFO[m] Finished at: 2026-06-17T16:30:21Z
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m

__COMMAND_EXIT_CODE:0
