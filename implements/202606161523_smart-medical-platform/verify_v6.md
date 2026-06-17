# 验证报告（v6）

## 结果
PASSED

## 统计
- 通过：172
- 失败：0

## 测试执行日志

```text
$ cd /root/work/backend-services && mvn test

[[1;34mINFO[m] Scanning for projects...
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] [1mReactor Build Order:[m
[[1;34mINFO[m] 
[[1;34mINFO[m] backend-services                                                   [pom]
[[1;34mINFO[m] common-lib-core                                                    [jar]
[[1;34mINFO[m] common-lib                                                         [jar]
[[1;34mINFO[m] auth-service                                                       [jar]
[[1;34mINFO[m] catalog-service                                                    [jar]
[[1;34mINFO[m] api-gateway                                                        [jar]
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--------------------< [0;36mcom.neusoft:backend-services[0;1m >--------------------[m
[[1;34mINFO[m] [1mBuilding backend-services 0.0.1-SNAPSHOT                           [1/6][m
[[1;34mINFO[m] [1m--------------------------------[ pom ]---------------------------------[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-enforcer-plugin:3.5.0:enforce[m [1m(enforce-versions)[m @ [36mbackend-services[0;1m ---[m
[[1;34mINFO[m] Rule 0: org.apache.maven.enforcer.rules.version.RequireJavaVersion passed
[[1;34mINFO[m] Rule 1: org.apache.maven.enforcer.rules.dependency.DependencyConvergence passed
[[1;34mINFO[m] Rule 2: org.apache.maven.enforcer.rules.dependency.RequireUpperBoundDeps passed
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--------------------< [0;36mcom.neusoft:common-lib-core[0;1m >---------------------[m
[[1;34mINFO[m] [1mBuilding common-lib-core 0.0.1-SNAPSHOT                            [2/6][m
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
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in [1mJavaTimeModule 注册[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.302 s -- in com.neusoft.cloudclinic.common.config.[1mJacksonConfigTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.config.[1mOpenApiConfigTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.015 s -- in com.neusoft.cloudclinic.common.config.[1mOpenApiConfigTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.[1mDependencyIsolationTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in com.neusoft.cloudclinic.common.[1mDependencyIsolationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mResultTest[m
[[1;34mINFO[m] Running [1m状态交互：success 和 failure 的 traceId 不同[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.029 s -- in [1m状态交互：success 和 failure 的 traceId 不同[m
[[1;34mINFO[m] Running [1mfailureWithDetail(ErrorCode, String, ErrorDetail)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1mfailureWithDetail(ErrorCode, String, ErrorDetail)[m
[[1;34mINFO[m] Running [1mfailure(ErrorCode, String message)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1mfailure(ErrorCode, String message)[m
[[1;34mINFO[m] Running [1mfailure(ErrorCode)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.014 s -- in [1mfailure(ErrorCode)[m
[[1;34mINFO[m] Running [1msuccess(String message, T data)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in [1msuccess(String message, T data)[m
[[1;34mINFO[m] Running [1msuccess(T data)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.015 s -- in [1msuccess(T data)[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.084 s -- in com.neusoft.cloudclinic.common.api.[1mResultTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mPageRequestTest[m
[[1;34mINFO[m] Running [1mgetter/setter[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1mgetter/setter[m
[[1;34mINFO[m] Running [1m默认值[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1m默认值[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.017 s -- in com.neusoft.cloudclinic.common.api.[1mPageRequestTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mErrorDetailTest[m
[[1;34mINFO[m] Running [1m静态工厂方法 of()[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m静态工厂方法 of()[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in com.neusoft.cloudclinic.common.api.[1mErrorDetailTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mPageResultTest[m
[[1;34mINFO[m] Running [1m静态工厂方法 of()[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.019 s -- in [1m静态工厂方法 of()[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.019 s -- in com.neusoft.cloudclinic.common.api.[1mPageResultTest[m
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
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.020 s -- in com.neusoft.cloudclinic.common.exception.[1mBusinessExceptionTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.exception.[1mCommonMvcExceptionAutoConfigurationTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.280 s -- in com.neusoft.cloudclinic.common.exception.[1mCommonMvcExceptionAutoConfigurationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.exception.[1mGlobalExceptionHandlerTest[m
[[1;34mINFO[m] Running [1mhandleException[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in [1mhandleException[m
[[1;34mINFO[m] Running [1mhandleHttpMessageNotReadable[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in [1mhandleHttpMessageNotReadable[m
[[1;34mINFO[m] Running [1mhandleConstraintViolation[m
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.035 s -- in [1mhandleConstraintViolation[m
[[1;34mINFO[m] Running [1mhandleMethodArgumentNotValid[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.035 s -- in [1mhandleMethodArgumentNotValid[m
[[1;34mINFO[m] Running [1mhandleBusinessException[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.020 s -- in [1mhandleBusinessException[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.126 s -- in com.neusoft.cloudclinic.common.exception.[1mGlobalExceptionHandlerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mSecurityAutoConfigurationTest[m
[[1;34mINFO[m] Running [1mBean 创建行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.288 s -- in [1mBean 创建行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.291 s -- in com.neusoft.cloudclinic.common.security.[1mSecurityAutoConfigurationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mServiceTokenProviderTest[m
[[1;34mINFO[m] Running [1mServiceTokenProperties 默认值行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in [1mServiceTokenProperties 默认值行为契约[m
[[1;34mINFO[m] Running [1m构造前置条件行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.015 s -- in [1m构造前置条件行为契约[m
[[1;34mINFO[m] Running [1mparseClaims 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.143 s -- in [1mparseClaims 行为契约[m
[[1;34mINFO[m] Running [1mvalidateScope 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.030 s -- in [1mvalidateScope 行为契约[m
[[1;34mINFO[m] Running [1mparseAndValidate 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.555 s -- in [1mparseAndValidate 行为契约[m
[[1;34mINFO[m] Running [1mgenerateToken 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.026 s -- in [1mgenerateToken 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.791 s -- in com.neusoft.cloudclinic.common.security.[1mServiceTokenProviderTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mCurrentUserInfoTest[m
[[1;34mINFO[m] Running [1m全参构造行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1m全参构造行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in com.neusoft.cloudclinic.common.security.[1mCurrentUserInfoTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mCurrentUserHolderTest[m
[[1;34mINFO[m] Running [1m线程隔离行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in [1m线程隔离行为契约[m
[[1;34mINFO[m] Running [1mclear 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1mclear 行为契约[m
[[1;34mINFO[m] Running [1mset/get 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1mset/get 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.023 s -- in com.neusoft.cloudclinic.common.security.[1mCurrentUserHolderTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mJwtTokenProviderTest[m
[[1;34mINFO[m] Running [1mJwtProperties 默认值行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1mJwtProperties 默认值行为契约[m
[[1;34mINFO[m] Running [1m构造前置条件行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1m构造前置条件行为契约[m
[[1;34mINFO[m] Running [1mnullable claims 字段边界条件[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.016 s -- in [1mnullable claims 字段边界条件[m
[[1;34mINFO[m] Running [1mclaims 字段提取行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m11[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.027 s -- in [1mclaims 字段提取行为契约[m
[[1;34mINFO[m] Running [1mvalidateToken 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.513 s -- in [1mvalidateToken 行为契约[m
[[1;34mINFO[m] Running [1mparseClaims 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in [1mparseClaims 行为契约[m
[[1;34mINFO[m] Running [1mparseToken 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.525 s -- in [1mparseToken 行为契约[m
[[1;34mINFO[m] Running [1mgenerateAccessToken 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m9[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.025 s -- in [1mgenerateAccessToken 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 3.133 s -- in com.neusoft.cloudclinic.common.security.[1mJwtTokenProviderTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mCurrentUserArgumentResolverTest[m
[[1;34mINFO[m] Running [1mresolveArgument 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.172 s -- in [1mresolveArgument 行为契约[m
[[1;34mINFO[m] Running [1msupportsParameter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1msupportsParameter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.177 s -- in com.neusoft.cloudclinic.common.security.[1mCurrentUserArgumentResolverTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mSecurityConstantsTest[m
[[1;34mINFO[m] Running [1m私有构造行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m私有构造行为契约[m
[[1;34mINFO[m] Running [1m常量值行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m11[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1m常量值行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.013 s -- in com.neusoft.cloudclinic.common.security.[1mSecurityConstantsTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mCurrentUserWebMvcConfigurerFactoryBeanTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in com.neusoft.cloudclinic.common.security.[1mCurrentUserWebMvcConfigurerFactoryBeanTest[m
[[1;34mINFO[m] 
[[1;34mINFO[m] Results:
[[1;34mINFO[m] 
[[1;34mINFO[m] [1;32mTests run: 190, Failures: 0, Errors: 0, Skipped: 0[m
[[1;34mINFO[m] 
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m-----------------------< [0;36mcom.neusoft:common-lib[0;1m >-----------------------[m
[[1;34mINFO[m] [1mBuilding common-lib 0.0.1-SNAPSHOT                                 [3/6][m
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
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.069 s -- in [1m状态交互：AuditorAware 不抛异常契约[m
[[1;34mINFO[m] Running [1m边界条件：CurrentUserHolder 无用户时行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1m边界条件：CurrentUserHolder 无用户时行为契约[m
[[1;34mINFO[m] Running [1m正常路径：CurrentUserHolder 有用户时行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in [1m正常路径：CurrentUserHolder 有用户时行为契约[m
[[1;34mINFO[m] Running [1m正常路径：auditorAware Bean 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1m正常路径：auditorAware Bean 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.117 s -- in com.neusoft.cloudclinic.common.config.[1mJpaAutoConfigurationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.event.[1mEventEnvelopeTest[m
[[1;34mINFO[m] Running [1m不可变数据载体契约：EventEnvelope 无状态变化方法[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in [1m不可变数据载体契约：EventEnvelope 无状态变化方法[m
[[1;34mINFO[m] Running [1m泛型行为契约：payload 类型安全[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in [1m泛型行为契约：payload 类型安全[m
[[1;34mINFO[m] Running [1m正常路径：setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in [1m正常路径：setter 行为契约[m
[[1;34mINFO[m] Running [1m边界条件：无参构造行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m边界条件：无参构造行为契约[m
[[1;34mINFO[m] Running [1m正常路径：全参构造行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1m正常路径：全参构造行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.043 s -- in com.neusoft.cloudclinic.common.event.[1mEventEnvelopeTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mBaseEntityTest[m
[[1;34mINFO[m] Running [1m状态交互：子类实例独立，互不影响[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m状态交互：子类实例独立，互不影响[m
[[1;34mINFO[m] Running [1m后置条件：子类继承 BaseEntity 的公开接口[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in [1m后置条件：子类继承 BaseEntity 的公开接口[m
[[1;34mINFO[m] Running [1m前置条件：新建实例所有审计字段为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in [1m前置条件：新建实例所有审计字段为 null[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.023 s -- in com.neusoft.cloudclinic.common.domain.[1mBaseEntityTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mOperationAuditTest[m
[[1;34mINFO[m] Running [1m状态交互：OperationAudit 完整审计记录构建[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1m状态交互：OperationAudit 完整审计记录构建[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.023 s -- in com.neusoft.cloudclinic.common.domain.[1mOperationAuditTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mOutboxEventTest[m
[[1;34mINFO[m] Running [1mOutboxStatus 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in [1mOutboxStatus 枚举行为契约[m
[[1;34mINFO[m] Running [1m状态交互：OutboxEvent 状态推进契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1m状态交互：OutboxEvent 状态推进契约[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m15[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.018 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.051 s -- in com.neusoft.cloudclinic.common.domain.[1mOutboxEventTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mOutboxDeliveryTest[m
[[1;34mINFO[m] Running [1mArchiveImpact 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1mArchiveImpact 枚举行为契约[m
[[1;34mINFO[m] Running [1mDeliveryStatus 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in [1mDeliveryStatus 枚举行为契约[m
[[1;34mINFO[m] Running [1m状态交互：OutboxDelivery 投递状态推进契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m9[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1m状态交互：OutboxDelivery 投递状态推进契约[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m9[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m14[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.052 s -- in com.neusoft.cloudclinic.common.domain.[1mOutboxDeliveryTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mIdempotencyRecordTest[m
[[1;34mINFO[m] Running [1mIdempotencyStatus 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1mIdempotencyStatus 枚举行为契约[m
[[1;34mINFO[m] Running [1m状态交互：IdempotencyRecord 状态推进契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1m状态交互：IdempotencyRecord 状态推进契约[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.024 s -- in com.neusoft.cloudclinic.common.domain.[1mIdempotencyRecordTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mInboxEventTest[m
[[1;34mINFO[m] Running [1mInboxStatus 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1mInboxStatus 枚举行为契约[m
[[1;34mINFO[m] Running [1m状态交互：InboxEvent 状态推进契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in [1m状态交互：InboxEvent 状态推进契约[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m16[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.028 s -- in com.neusoft.cloudclinic.common.domain.[1mInboxEventTest[m
[[1;34mINFO[m] 
[[1;34mINFO[m] Results:
[[1;34mINFO[m] 
[[1;34mINFO[m] [1;32mTests run: 184, Failures: 0, Errors: 0, Skipped: 0[m
[[1;34mINFO[m] 
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m----------------------< [0;36mcom.neusoft:auth-service[0;1m >----------------------[m
[[1;34mINFO[m] [1mBuilding auth-service 0.0.1-SNAPSHOT                               [4/6][m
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

2026-06-17T11:14:12.903Z  INFO 176586 --- [auth-service] [           main] c.n.c.a.c.InternalAuthControllerTest     : Starting InternalAuthControllerTest using Java 17.0.19 with PID 176586 (started by root in /root/work/backend-services/auth-service)
2026-06-17T11:14:12.906Z  INFO 176586 --- [auth-service] [           main] c.n.c.a.c.InternalAuthControllerTest     : No active profile set, falling back to 1 default profile: "default"
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
2026-06-17T11:14:14.919Z  WARN 176586 --- [auth-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 3dfa550c-9037-4d69-92ff-ed0b04ab0888

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-17T11:14:14.928Z  INFO 176586 --- [auth-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-17T11:14:15.082Z  INFO 176586 --- [auth-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-17T11:14:15.083Z  INFO 176586 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-17T11:14:15.084Z  INFO 176586 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-06-17T11:14:15.110Z  INFO 176586 --- [auth-service] [           main] c.n.c.a.c.InternalAuthControllerTest     : Started InternalAuthControllerTest in 2.569 seconds (process running for 3.446)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 3.325 s -- in com.neusoft.cloudclinic.auth.controller.[1mInternalAuthControllerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.controller.[1mAuthControllerTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T11:14:15.660Z  INFO 176586 --- [auth-service] [           main] c.n.c.a.controller.AuthControllerTest    : Starting AuthControllerTest using Java 17.0.19 with PID 176586 (started by root in /root/work/backend-services/auth-service)
2026-06-17T11:14:15.661Z  INFO 176586 --- [auth-service] [           main] c.n.c.a.controller.AuthControllerTest    : No active profile set, falling back to 1 default profile: "default"
2026-06-17T11:14:15.940Z  WARN 176586 --- [auth-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: b3d97178-3717-45cb-a3a5-ce1aa0e45b49

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-17T11:14:15.941Z  INFO 176586 --- [auth-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-17T11:14:15.954Z  INFO 176586 --- [auth-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-17T11:14:15.954Z  INFO 176586 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-17T11:14:15.955Z  INFO 176586 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
2026-06-17T11:14:15.965Z  INFO 176586 --- [auth-service] [           main] c.n.c.a.controller.AuthControllerTest    : Started AuthControllerTest in 0.348 seconds (process running for 4.304)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.527 s -- in com.neusoft.cloudclinic.auth.controller.[1mAuthControllerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.config.[1mAuthSecurityConfigTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T11:14:16.164Z  INFO 176586 --- [auth-service] [           main] c.n.c.a.config.AuthSecurityConfigTest    : Starting AuthSecurityConfigTest using Java 17.0.19 with PID 176586 (started by root in /root/work/backend-services/auth-service)
2026-06-17T11:14:16.165Z  INFO 176586 --- [auth-service] [           main] c.n.c.a.config.AuthSecurityConfigTest    : No active profile set, falling back to 1 default profile: "default"
2026-06-17T11:14:16.597Z  WARN 176586 --- [auth-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 9f82a26d-5c47-4c78-af0a-ecb30427c417

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-17T11:14:16.598Z  INFO 176586 --- [auth-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-17T11:14:16.714Z  INFO 176586 --- [auth-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-17T11:14:16.715Z  INFO 176586 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-17T11:14:16.715Z  INFO 176586 --- [auth-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
2026-06-17T11:14:16.724Z  INFO 176586 --- [auth-service] [           main] c.n.c.a.config.AuthSecurityConfigTest    : Started AuthSecurityConfigTest in 0.586 seconds (process running for 5.063)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.739 s -- in com.neusoft.cloudclinic.auth.config.[1mAuthSecurityConfigTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.[1mAuthServiceApplicationTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.042 s -- in com.neusoft.cloudclinic.auth.[1mAuthServiceApplicationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.[1mCommonLibCoreMvcAutoConfigurationIntegrationTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.066 s -- in com.neusoft.cloudclinic.auth.[1mCommonLibCoreMvcAutoConfigurationIntegrationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.domain.[1mRoleDefinitionTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in com.neusoft.cloudclinic.auth.domain.[1mRoleDefinitionTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.domain.[1mPermissionDefinitionTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in com.neusoft.cloudclinic.auth.domain.[1mPermissionDefinitionTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.domain.[1mUserAccountTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in com.neusoft.cloudclinic.auth.domain.[1mUserAccountTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.domain.[1mRefreshTokenTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in com.neusoft.cloudclinic.auth.domain.[1mRefreshTokenTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.application.[1mServiceTokenGuardTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.095 s -- in com.neusoft.cloudclinic.auth.application.[1mServiceTokenGuardTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.application.[1mAuthApplicationServiceTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m23[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.522 s -- in com.neusoft.cloudclinic.auth.application.[1mAuthApplicationServiceTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.security.[1mCurrentUserAuthenticationTokenTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in com.neusoft.cloudclinic.auth.security.[1mCurrentUserAuthenticationTokenTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.security.[1mJsonAuthenticationEntryPointTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in com.neusoft.cloudclinic.auth.security.[1mJsonAuthenticationEntryPointTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.auth.security.[1mAuthJwtAuthenticationFilterTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.050 s -- in com.neusoft.cloudclinic.auth.security.[1mAuthJwtAuthenticationFilterTest[m
[[1;34mINFO[m] 
[[1;34mINFO[m] Results:
[[1;34mINFO[m] 
[[1;34mINFO[m] [1;32mTests run: 69, Failures: 0, Errors: 0, Skipped: 0[m
[[1;34mINFO[m] 
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--------------------< [0;36mcom.neusoft:catalog-service[0;1m >---------------------[m
[[1;34mINFO[m] [1mBuilding catalog-service 0.0.1-SNAPSHOT                            [5/6][m
[[1;34mINFO[m] [1m--------------------------------[ jar ]---------------------------------[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-enforcer-plugin:3.5.0:enforce[m [1m(enforce-versions)[m @ [36mcatalog-service[0;1m ---[m
[[1;34mINFO[m] Rule 1: org.apache.maven.enforcer.rules.dependency.DependencyConvergence passed
[[1;34mINFO[m] Ignoring requireUpperBoundDeps in org.yaml:snakeyaml
[[1;34mINFO[m] Rule 2: org.apache.maven.enforcer.rules.dependency.RequireUpperBoundDeps passed
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-resources-plugin:3.3.1:resources[m [1m(default-resources)[m @ [36mcatalog-service[0;1m ---[m
[[1;34mINFO[m] Copying 1 resource from src/main/resources to target/classes
[[1;34mINFO[m] Copying 2 resources from src/main/resources to target/classes
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-compiler-plugin:3.14.1:compile[m [1m(default-compile)[m @ [36mcatalog-service[0;1m ---[m
[[1;34mINFO[m] Nothing to compile - all classes are up to date.
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-resources-plugin:3.3.1:testResources[m [1m(default-testResources)[m @ [36mcatalog-service[0;1m ---[m
[[1;34mINFO[m] skip non existing resourceDirectory /root/work/backend-services/catalog-service/src/test/resources
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-compiler-plugin:3.14.1:testCompile[m [1m(default-testCompile)[m @ [36mcatalog-service[0;1m ---[m
[[1;34mINFO[m] Nothing to compile - all classes are up to date.
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-surefire-plugin:3.5.6:test[m [1m(default-test)[m @ [36mcatalog-service[0;1m ---[m
[[1;34mINFO[m] Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[[1;34mINFO[m] 
[[1;34mINFO[m] -------------------------------------------------------
[[1;34mINFO[m]  T E S T S
[[1;34mINFO[m] -------------------------------------------------------
[[1;34mINFO[m] Running com.neusoft.cloudclinic.catalog.controller.[1mInternalScheduleControllerTest[m
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
11:14:19.324 [main] INFO org.hibernate.validator.internal.util.Version -- HV000001: Hibernate Validator 8.0.3.Final
11:14:19.795 [main] INFO org.springframework.mock.web.MockServletContext -- Initializing Spring TestDispatcherServlet ''
11:14:19.796 [main] INFO org.springframework.test.web.servlet.TestDispatcherServlet -- Initializing Servlet ''
11:14:19.800 [main] INFO org.springframework.test.web.servlet.TestDispatcherServlet -- Completed initialization in 2 ms
11:14:20.067 [main] INFO org.springframework.mock.web.MockServletContext -- Initializing Spring TestDispatcherServlet ''
11:14:20.067 [main] INFO org.springframework.test.web.servlet.TestDispatcherServlet -- Initializing Servlet ''
11:14:20.067 [main] INFO org.springframework.test.web.servlet.TestDispatcherServlet -- Completed initialization in 0 ms
11:14:20.334 [main] INFO org.springframework.mock.web.MockServletContext -- Initializing Spring TestDispatcherServlet ''
11:14:20.334 [main] INFO org.springframework.test.web.servlet.TestDispatcherServlet -- Initializing Servlet ''
11:14:20.335 [main] INFO org.springframework.test.web.servlet.TestDispatcherServlet -- Completed initialization in 1 ms
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.026 s -- in com.neusoft.cloudclinic.catalog.controller.[1mInternalScheduleControllerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.catalog.infrastructure.auth.[1mAuthServiceClientTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.230 s -- in com.neusoft.cloudclinic.catalog.infrastructure.auth.[1mAuthServiceClientTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.catalog.config.[1mKnife4jConfigTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.017 s -- in com.neusoft.cloudclinic.catalog.config.[1mKnife4jConfigTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.catalog.config.[1mAuthClientPropertiesTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.220 s -- in com.neusoft.cloudclinic.catalog.config.[1mAuthClientPropertiesTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.catalog.db.[1mCatalogSeedDemoTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in com.neusoft.cloudclinic.catalog.db.[1mCatalogSeedDemoTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.catalog.[1mCatalogServiceApplicationTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.125 s -- in com.neusoft.cloudclinic.catalog.[1mCatalogServiceApplicationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.catalog.[1mCatalogModuleDependencyIsolationTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in com.neusoft.cloudclinic.catalog.[1mCatalogModuleDependencyIsolationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.catalog.application.[1mStaffApplicationServiceTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m14[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.290 s -- in com.neusoft.cloudclinic.catalog.application.[1mStaffApplicationServiceTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.catalog.application.[1mScheduleApplicationServiceTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.055 s -- in com.neusoft.cloudclinic.catalog.application.[1mScheduleApplicationServiceTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.catalog.security.[1mCurrentUserHolderCleanupFilterTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in com.neusoft.cloudclinic.catalog.security.[1mCurrentUserHolderCleanupFilterTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.catalog.security.[1mCatalogJwtAuthenticationFilterTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.054 s -- in com.neusoft.cloudclinic.catalog.security.[1mCatalogJwtAuthenticationFilterTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.catalog.security.[1mServiceTokenGuardTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.038 s -- in com.neusoft.cloudclinic.catalog.security.[1mServiceTokenGuardTest[m
[[1;34mINFO[m] 
[[1;34mINFO[m] Results:
[[1;34mINFO[m] 
[[1;34mINFO[m] [1;32mTests run: 39, Failures: 0, Errors: 0, Skipped: 0[m
[[1;34mINFO[m] 
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m----------------------< [0;36mcom.neusoft:api-gateway[0;1m >-----------------------[m
[[1;34mINFO[m] [1mBuilding api-gateway 0.0.1-SNAPSHOT                                [6/6][m
[[1;34mINFO[m] [1m--------------------------------[ jar ]---------------------------------[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-enforcer-plugin:3.5.0:enforce[m [1m(enforce-versions)[m @ [36mapi-gateway[0;1m ---[m
[[1;34mINFO[m] Rule 1: org.apache.maven.enforcer.rules.dependency.DependencyConvergence passed
[[1;34mINFO[m] Rule 2: org.apache.maven.enforcer.rules.dependency.RequireUpperBoundDeps passed
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-enforcer-plugin:3.5.0:enforce[m [1m(ban-servlet-mvc-db-dependencies)[m @ [36mapi-gateway[0;1m ---[m
[[1;34mINFO[m] Rule 0: org.apache.maven.enforcer.rules.dependency.BannedDependencies passed
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-resources-plugin:3.3.1:resources[m [1m(default-resources)[m @ [36mapi-gateway[0;1m ---[m
[[1;34mINFO[m] Copying 1 resource from src/main/resources to target/classes
[[1;34mINFO[m] Copying 1 resource from src/main/resources to target/classes
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-compiler-plugin:3.14.1:compile[m [1m(default-compile)[m @ [36mapi-gateway[0;1m ---[m
[[1;34mINFO[m] Nothing to compile - all classes are up to date.
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-resources-plugin:3.3.1:testResources[m [1m(default-testResources)[m @ [36mapi-gateway[0;1m ---[m
[[1;34mINFO[m] skip non existing resourceDirectory /root/work/backend-services/api-gateway/src/test/resources
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-compiler-plugin:3.14.1:testCompile[m [1m(default-testCompile)[m @ [36mapi-gateway[0;1m ---[m
[[1;34mINFO[m] Nothing to compile - all classes are up to date.
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-surefire-plugin:3.5.6:test[m [1m(default-test)[m @ [36mapi-gateway[0;1m ---[m
[[1;34mINFO[m] Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[[1;34mINFO[m] 
[[1;34mINFO[m] -------------------------------------------------------
[[1;34mINFO[m]  T E S T S
[[1;34mINFO[m] -------------------------------------------------------
[[1;34mINFO[m] Running com.neusoft.cloudclinic.gateway.ws.[1mSessionControlSessionRegistryTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.100 s -- in com.neusoft.cloudclinic.gateway.ws.[1mSessionControlSessionRegistryTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.gateway.ws.[1mSessionControlWebSocketTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T11:14:23.078Z  INFO 176764 --- [api-gateway] [           main] c.n.c.g.ws.SessionControlWebSocketTest   : Starting SessionControlWebSocketTest using Java 17.0.19 with PID 176764 (started by root in /root/work/backend-services/api-gateway)
2026-06-17T11:14:23.081Z  INFO 176764 --- [api-gateway] [           main] c.n.c.g.ws.SessionControlWebSocketTest   : No active profile set, falling back to 1 default profile: "default"
2026-06-17T11:14:24.502Z  INFO 176764 --- [api-gateway] [           main] o.s.cloud.context.scope.GenericScope     : BeanFactory id=6fec51e5-08d3-32b1-9d93-789b9dc8f318
2026-06-17T11:14:25.660Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [After]
2026-06-17T11:14:25.660Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Before]
2026-06-17T11:14:25.661Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Between]
2026-06-17T11:14:25.661Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Cookie]
2026-06-17T11:14:25.661Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Header]
2026-06-17T11:14:25.661Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Host]
2026-06-17T11:14:25.661Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Method]
2026-06-17T11:14:25.661Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Path]
2026-06-17T11:14:25.661Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Query]
2026-06-17T11:14:25.661Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [ReadBody]
2026-06-17T11:14:25.661Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [RemoteAddr]
2026-06-17T11:14:25.662Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [XForwardedRemoteAddr]
2026-06-17T11:14:25.662Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Weight]
2026-06-17T11:14:25.662Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [CloudFoundryRouteService]
2026-06-17T11:14:25.916Z  INFO 176764 --- [api-gateway] [           main] o.s.b.a.e.web.EndpointLinksResolver      : Exposing 1 endpoint beneath base path '/actuator'
2026-06-17T11:14:26.223Z  INFO 176764 --- [api-gateway] [           main] o.s.b.web.embedded.netty.NettyWebServer  : Netty started on port 39293 (http)
2026-06-17T11:14:26.318Z  INFO 176764 --- [api-gateway] [           main] c.n.c.g.ws.SessionControlWebSocketTest   : Started SessionControlWebSocketTest in 3.592 seconds (process running for 4.633)
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 4.992 s -- in com.neusoft.cloudclinic.gateway.ws.[1mSessionControlWebSocketTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.gateway.ws.[1mSessionControlHandshakeAuthenticatorTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.332 s -- in com.neusoft.cloudclinic.gateway.ws.[1mSessionControlHandshakeAuthenticatorTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.gateway.[1mRouteConfigurationTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T11:14:27.866Z  INFO 176764 --- [api-gateway] [           main] c.n.c.gateway.RouteConfigurationTest     : Starting RouteConfigurationTest using Java 17.0.19 with PID 176764 (started by root in /root/work/backend-services/api-gateway)
2026-06-17T11:14:27.867Z  INFO 176764 --- [api-gateway] [           main] c.n.c.gateway.RouteConfigurationTest     : No active profile set, falling back to 1 default profile: "default"
2026-06-17T11:14:28.572Z  INFO 176764 --- [api-gateway] [           main] o.s.cloud.context.scope.GenericScope     : BeanFactory id=974adb3a-c7ce-3f03-97fa-5ac071e61fe3
2026-06-17T11:14:28.936Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [After]
2026-06-17T11:14:28.936Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Before]
2026-06-17T11:14:28.936Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Between]
2026-06-17T11:14:28.936Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Cookie]
2026-06-17T11:14:28.936Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Header]
2026-06-17T11:14:28.937Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Host]
2026-06-17T11:14:28.937Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Method]
2026-06-17T11:14:28.937Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Path]
2026-06-17T11:14:28.937Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Query]
2026-06-17T11:14:28.937Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [ReadBody]
2026-06-17T11:14:28.937Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [RemoteAddr]
2026-06-17T11:14:28.937Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [XForwardedRemoteAddr]
2026-06-17T11:14:28.937Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Weight]
2026-06-17T11:14:28.937Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [CloudFoundryRouteService]
2026-06-17T11:14:29.002Z  INFO 176764 --- [api-gateway] [           main] o.s.b.a.e.web.EndpointLinksResolver      : Exposing 1 endpoint beneath base path '/actuator'
2026-06-17T11:14:29.068Z  INFO 176764 --- [api-gateway] [           main] o.s.b.web.embedded.netty.NettyWebServer  : Netty started on port 33143 (http)
2026-06-17T11:14:29.118Z  INFO 176764 --- [api-gateway] [           main] c.n.c.gateway.RouteConfigurationTest     : Started RouteConfigurationTest in 1.383 seconds (process running for 7.433)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.481 s -- in com.neusoft.cloudclinic.gateway.[1mRouteConfigurationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.gateway.config.[1mCorsConfigTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in com.neusoft.cloudclinic.gateway.config.[1mCorsConfigTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.gateway.openapi.[1mOpenApiAggregationControllerTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.206 s -- in com.neusoft.cloudclinic.gateway.openapi.[1mOpenApiAggregationControllerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.gateway.openapi.[1mDocHtmlControllerTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T11:14:29.454Z  INFO 176764 --- [api-gateway] [           main] c.n.c.g.openapi.DocHtmlControllerTest    : Starting DocHtmlControllerTest using Java 17.0.19 with PID 176764 (started by root in /root/work/backend-services/api-gateway)
2026-06-17T11:14:29.455Z  INFO 176764 --- [api-gateway] [           main] c.n.c.g.openapi.DocHtmlControllerTest    : No active profile set, falling back to 1 default profile: "default"
2026-06-17T11:14:29.854Z  INFO 176764 --- [api-gateway] [           main] o.s.cloud.context.scope.GenericScope     : BeanFactory id=49eeccf0-e838-30b7-8078-8f68cb03b3e8
2026-06-17T11:14:30.081Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [After]
2026-06-17T11:14:30.081Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Before]
2026-06-17T11:14:30.081Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Between]
2026-06-17T11:14:30.081Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Cookie]
2026-06-17T11:14:30.081Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Header]
2026-06-17T11:14:30.081Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Host]
2026-06-17T11:14:30.081Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Method]
2026-06-17T11:14:30.081Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Path]
2026-06-17T11:14:30.081Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Query]
2026-06-17T11:14:30.082Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [ReadBody]
2026-06-17T11:14:30.082Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [RemoteAddr]
2026-06-17T11:14:30.082Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [XForwardedRemoteAddr]
2026-06-17T11:14:30.082Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Weight]
2026-06-17T11:14:30.082Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [CloudFoundryRouteService]
2026-06-17T11:14:30.151Z  INFO 176764 --- [api-gateway] [           main] o.s.b.a.e.web.EndpointLinksResolver      : Exposing 1 endpoint beneath base path '/actuator'
2026-06-17T11:14:30.208Z  INFO 176764 --- [api-gateway] [           main] o.s.b.web.embedded.netty.NettyWebServer  : Netty started on port 44291 (http)
2026-06-17T11:14:30.234Z  INFO 176764 --- [api-gateway] [           main] c.n.c.g.openapi.DocHtmlControllerTest    : Started DocHtmlControllerTest in 0.821 seconds (process running for 8.549)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.955 s -- in com.neusoft.cloudclinic.gateway.openapi.[1mDocHtmlControllerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.gateway.[1mNotificationWebSocketAuthTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T11:14:30.419Z  INFO 176764 --- [api-gateway] [           main] c.n.c.g.NotificationWebSocketAuthTest    : Starting NotificationWebSocketAuthTest using Java 17.0.19 with PID 176764 (started by root in /root/work/backend-services/api-gateway)
2026-06-17T11:14:30.419Z  INFO 176764 --- [api-gateway] [           main] c.n.c.g.NotificationWebSocketAuthTest    : No active profile set, falling back to 1 default profile: "default"
2026-06-17T11:14:30.671Z  INFO 176764 --- [api-gateway] [           main] o.s.cloud.context.scope.GenericScope     : BeanFactory id=49eeccf0-e838-30b7-8078-8f68cb03b3e8
2026-06-17T11:14:30.819Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [After]
2026-06-17T11:14:30.820Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Before]
2026-06-17T11:14:30.820Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Between]
2026-06-17T11:14:30.820Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Cookie]
2026-06-17T11:14:30.820Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Header]
2026-06-17T11:14:30.820Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Host]
2026-06-17T11:14:30.820Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Method]
2026-06-17T11:14:30.820Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Path]
2026-06-17T11:14:30.820Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Query]
2026-06-17T11:14:30.820Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [ReadBody]
2026-06-17T11:14:30.820Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [RemoteAddr]
2026-06-17T11:14:30.820Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [XForwardedRemoteAddr]
2026-06-17T11:14:30.820Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Weight]
2026-06-17T11:14:30.820Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [CloudFoundryRouteService]
2026-06-17T11:14:30.869Z  INFO 176764 --- [api-gateway] [           main] o.s.b.a.e.web.EndpointLinksResolver      : Exposing 1 endpoint beneath base path '/actuator'
2026-06-17T11:14:30.921Z  INFO 176764 --- [api-gateway] [           main] o.s.b.web.embedded.netty.NettyWebServer  : Netty started on port 41807 (http)
2026-06-17T11:14:30.940Z  INFO 176764 --- [api-gateway] [           main] c.n.c.g.NotificationWebSocketAuthTest    : Started NotificationWebSocketAuthTest in 0.558 seconds (process running for 9.255)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.750 s -- in com.neusoft.cloudclinic.gateway.[1mNotificationWebSocketAuthTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.gateway.filter.[1mTraceIdWebFilterTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in com.neusoft.cloudclinic.gateway.filter.[1mTraceIdWebFilterTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.gateway.filter.[1mGatewayAuthenticationFilterTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.027 s -- in com.neusoft.cloudclinic.gateway.filter.[1mGatewayAuthenticationFilterTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.gateway.[1mTraceIdLocalEndpointIntegrationTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.103 s -- in com.neusoft.cloudclinic.gateway.[1mTraceIdLocalEndpointIntegrationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.gateway.[1mActuatorExposureTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.108 s -- in com.neusoft.cloudclinic.gateway.[1mActuatorExposureTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.gateway.[1mApiGatewayDependencyIsolationTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.055 s -- in com.neusoft.cloudclinic.gateway.[1mApiGatewayDependencyIsolationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.gateway.auth.[1mGatewayJwtVerifierTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.026 s -- in com.neusoft.cloudclinic.gateway.auth.[1mGatewayJwtVerifierTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.gateway.auth.[1mGatewayTokenExtractorTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in com.neusoft.cloudclinic.gateway.auth.[1mGatewayTokenExtractorTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.gateway.[1mSseStreamAccessTokenBypassTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-17T11:14:31.498Z  INFO 176764 --- [api-gateway] [           main] c.n.c.g.SseStreamAccessTokenBypassTest   : Starting SseStreamAccessTokenBypassTest using Java 17.0.19 with PID 176764 (started by root in /root/work/backend-services/api-gateway)
2026-06-17T11:14:31.498Z  INFO 176764 --- [api-gateway] [           main] c.n.c.g.SseStreamAccessTokenBypassTest   : No active profile set, falling back to 1 default profile: "default"
2026-06-17T11:14:31.731Z  INFO 176764 --- [api-gateway] [           main] o.s.cloud.context.scope.GenericScope     : BeanFactory id=49eeccf0-e838-30b7-8078-8f68cb03b3e8
2026-06-17T11:14:31.864Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [After]
2026-06-17T11:14:31.864Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Before]
2026-06-17T11:14:31.864Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Between]
2026-06-17T11:14:31.864Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Cookie]
2026-06-17T11:14:31.864Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Header]
2026-06-17T11:14:31.864Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Host]
2026-06-17T11:14:31.864Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Method]
2026-06-17T11:14:31.864Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Path]
2026-06-17T11:14:31.865Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Query]
2026-06-17T11:14:31.865Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [ReadBody]
2026-06-17T11:14:31.865Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [RemoteAddr]
2026-06-17T11:14:31.865Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [XForwardedRemoteAddr]
2026-06-17T11:14:31.865Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [Weight]
2026-06-17T11:14:31.865Z  INFO 176764 --- [api-gateway] [           main] o.s.c.g.r.RouteDefinitionRouteLocator    : Loaded RoutePredicateFactory [CloudFoundryRouteService]
2026-06-17T11:14:31.914Z  INFO 176764 --- [api-gateway] [           main] o.s.b.a.e.web.EndpointLinksResolver      : Exposing 1 endpoint beneath base path '/actuator'
2026-06-17T11:14:31.959Z  INFO 176764 --- [api-gateway] [           main] o.s.b.web.embedded.netty.NettyWebServer  : Netty started on port 40057 (http)
2026-06-17T11:14:31.978Z  INFO 176764 --- [api-gateway] [           main] c.n.c.g.SseStreamAccessTokenBypassTest   : Started SseStreamAccessTokenBypassTest in 0.509 seconds (process running for 10.293)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.546 s -- in com.neusoft.cloudclinic.gateway.[1mSseStreamAccessTokenBypassTest[m
[[1;34mINFO[m] 
[[1;34mINFO[m] Results:
[[1;34mINFO[m] 
[[1;34mINFO[m] [1;32mTests run: 50, Failures: 0, Errors: 0, Skipped: 0[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] [1mReactor Summary for backend-services 0.0.1-SNAPSHOT:[m
[[1;34mINFO[m] 
[[1;34mINFO[m] backend-services ................................... [1;32mSUCCESS[m [  0.256 s]
[[1;34mINFO[m] common-lib-core .................................... [1;32mSUCCESS[m [  8.956 s]
[[1;34mINFO[m] common-lib ......................................... [1;32mSUCCESS[m [  1.066 s]
[[1;34mINFO[m] auth-service ....................................... [1;32mSUCCESS[m [  6.287 s]
[[1;34mINFO[m] catalog-service .................................... [1;32mSUCCESS[m [  3.725 s]
[[1;34mINFO[m] api-gateway ........................................ [1;32mSUCCESS[m [ 21.021 s]
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] [1;32mBUILD SUCCESS[m
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] Total time:  41.680 s
[[1;34mINFO[m] Finished at: 2026-06-17T11:14:42Z
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m

[command exit status: 0]
```
