# 验证报告（v5）

## 结果
PASSED

## 统计
- 通过：433
- 失败：0

## 测试执行日志

```text
$ cd /root/work/backend-services && mvn -pl billing-service -am test
[[1;34mINFO[m] Scanning for projects...
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] [1mReactor Build Order:[m
[[1;34mINFO[m] 
[[1;34mINFO[m] backend-services                                                   [pom]
[[1;34mINFO[m] common-lib-core                                                    [jar]
[[1;34mINFO[m] common-lib                                                         [jar]
[[1;34mINFO[m] billing-service                                                    [jar]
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
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.272 s -- in com.neusoft.cloudclinic.common.config.[1mJacksonConfigTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.config.[1mOpenApiConfigTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in com.neusoft.cloudclinic.common.config.[1mOpenApiConfigTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.[1mDependencyIsolationTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in com.neusoft.cloudclinic.common.[1mDependencyIsolationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mResultTest[m
[[1;34mINFO[m] Running [1m状态交互：success 和 failure 的 traceId 不同[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.023 s -- in [1m状态交互：success 和 failure 的 traceId 不同[m
[[1;34mINFO[m] Running [1mfailureWithDetail(ErrorCode, String, ErrorDetail)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in [1mfailureWithDetail(ErrorCode, String, ErrorDetail)[m
[[1;34mINFO[m] Running [1mfailure(ErrorCode, String message)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1mfailure(ErrorCode, String message)[m
[[1;34mINFO[m] Running [1mfailure(ErrorCode)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.017 s -- in [1mfailure(ErrorCode)[m
[[1;34mINFO[m] Running [1msuccess(String message, T data)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1msuccess(String message, T data)[m
[[1;34mINFO[m] Running [1msuccess(T data)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.016 s -- in [1msuccess(T data)[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.082 s -- in com.neusoft.cloudclinic.common.api.[1mResultTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mPageRequestTest[m
[[1;34mINFO[m] Running [1mgetter/setter[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1mgetter/setter[m
[[1;34mINFO[m] Running [1m默认值[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in [1m默认值[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.016 s -- in com.neusoft.cloudclinic.common.api.[1mPageRequestTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mErrorDetailTest[m
[[1;34mINFO[m] Running [1m静态工厂方法 of()[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1m静态工厂方法 of()[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in com.neusoft.cloudclinic.common.api.[1mErrorDetailTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mPageResultTest[m
[[1;34mINFO[m] Running [1m静态工厂方法 of()[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.019 s -- in [1m静态工厂方法 of()[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.020 s -- in com.neusoft.cloudclinic.common.api.[1mPageResultTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mErrorCodeTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.015 s -- in com.neusoft.cloudclinic.common.api.[1mErrorCodeTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.exception.[1mBusinessExceptionTest[m
[[1;34mINFO[m] Running [1m不可变性[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m不可变性[m
[[1;34mINFO[m] Running [1m构造函数：BusinessException(ErrorCode, String, ErrorDetail)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m构造函数：BusinessException(ErrorCode, String, ErrorDetail)[m
[[1;34mINFO[m] Running [1m构造函数：BusinessException(ErrorCode, String)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m构造函数：BusinessException(ErrorCode, String)[m
[[1;34mINFO[m] Running [1m构造函数：BusinessException(ErrorCode)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1m构造函数：BusinessException(ErrorCode)[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.026 s -- in com.neusoft.cloudclinic.common.exception.[1mBusinessExceptionTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.exception.[1mCommonMvcExceptionAutoConfigurationTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.277 s -- in com.neusoft.cloudclinic.common.exception.[1mCommonMvcExceptionAutoConfigurationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.exception.[1mGlobalExceptionHandlerTest[m
[[1;34mINFO[m] Running [1mhandleException[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in [1mhandleException[m
[[1;34mINFO[m] Running [1mhandleHttpMessageNotReadable[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1mhandleHttpMessageNotReadable[m
[[1;34mINFO[m] Running [1mhandleConstraintViolation[m
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.909 s -- in [1mhandleConstraintViolation[m
[[1;34mINFO[m] Running [1mhandleMethodArgumentNotValid[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.023 s -- in [1mhandleMethodArgumentNotValid[m
[[1;34mINFO[m] Running [1mhandleBusinessException[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.019 s -- in [1mhandleBusinessException[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.993 s -- in com.neusoft.cloudclinic.common.exception.[1mGlobalExceptionHandlerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mSecurityAutoConfigurationTest[m
[[1;34mINFO[m] Running [1mBean 创建行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.290 s -- in [1mBean 创建行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.296 s -- in com.neusoft.cloudclinic.common.security.[1mSecurityAutoConfigurationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mServiceTokenProviderTest[m
[[1;34mINFO[m] Running [1mServiceTokenProperties 默认值行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in [1mServiceTokenProperties 默认值行为契约[m
[[1;34mINFO[m] Running [1m构造前置条件行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in [1m构造前置条件行为契约[m
[[1;34mINFO[m] Running [1mparseClaims 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.143 s -- in [1mparseClaims 行为契约[m
[[1;34mINFO[m] Running [1mvalidateScope 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.029 s -- in [1mvalidateScope 行为契约[m
[[1;34mINFO[m] Running [1mparseAndValidate 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.538 s -- in [1mparseAndValidate 行为契约[m
[[1;34mINFO[m] Running [1mgenerateToken 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.028 s -- in [1mgenerateToken 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.776 s -- in com.neusoft.cloudclinic.common.security.[1mServiceTokenProviderTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mCurrentUserInfoTest[m
[[1;34mINFO[m] Running [1m全参构造行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in [1m全参构造行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in com.neusoft.cloudclinic.common.security.[1mCurrentUserInfoTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mCurrentUserHolderTest[m
[[1;34mINFO[m] Running [1m线程隔离行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in [1m线程隔离行为契约[m
[[1;34mINFO[m] Running [1mclear 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1mclear 行为契约[m
[[1;34mINFO[m] Running [1mset/get 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1mset/get 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.023 s -- in com.neusoft.cloudclinic.common.security.[1mCurrentUserHolderTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mJwtTokenProviderTest[m
[[1;34mINFO[m] Running [1mJwtProperties 默认值行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1mJwtProperties 默认值行为契约[m
[[1;34mINFO[m] Running [1m构造前置条件行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1m构造前置条件行为契约[m
[[1;34mINFO[m] Running [1mnullable claims 字段边界条件[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.039 s -- in [1mnullable claims 字段边界条件[m
[[1;34mINFO[m] Running [1mclaims 字段提取行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m11[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.041 s -- in [1mclaims 字段提取行为契约[m
[[1;34mINFO[m] Running [1mvalidateToken 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.514 s -- in [1mvalidateToken 行为契约[m
[[1;34mINFO[m] Running [1mparseClaims 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in [1mparseClaims 行为契约[m
[[1;34mINFO[m] Running [1mparseToken 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.512 s -- in [1mparseToken 行为契约[m
[[1;34mINFO[m] Running [1mgenerateAccessToken 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m9[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.032 s -- in [1mgenerateAccessToken 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 3.160 s -- in com.neusoft.cloudclinic.common.security.[1mJwtTokenProviderTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mCurrentUserArgumentResolverTest[m
[[1;34mINFO[m] Running [1mresolveArgument 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.180 s -- in [1mresolveArgument 行为契约[m
[[1;34mINFO[m] Running [1msupportsParameter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in [1msupportsParameter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.191 s -- in com.neusoft.cloudclinic.common.security.[1mCurrentUserArgumentResolverTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mSecurityConstantsTest[m
[[1;34mINFO[m] Running [1m私有构造行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m私有构造行为契约[m
[[1;34mINFO[m] Running [1m常量值行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m11[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.016 s -- in [1m常量值行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.025 s -- in com.neusoft.cloudclinic.common.security.[1mSecurityConstantsTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mCurrentUserWebMvcConfigurerFactoryBeanTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in com.neusoft.cloudclinic.common.security.[1mCurrentUserWebMvcConfigurerFactoryBeanTest[m
[[1;34mINFO[m] 
[[1;34mINFO[m] Results:
[[1;34mINFO[m] 
[[1;34mINFO[m] [1;32mTests run: 190, Failures: 0, Errors: 0, Skipped: 0[m
[[1;34mINFO[m] 
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m-----------------------< [0;36mcom.neusoft:common-lib[0;1m >-----------------------[m
[[1;34mINFO[m] [1mBuilding common-lib 0.0.1-SNAPSHOT                                 [3/4][m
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
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.081 s -- in [1m状态交互：AuditorAware 不抛异常契约[m
[[1;34mINFO[m] Running [1m边界条件：CurrentUserHolder 无用户时行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.015 s -- in [1m边界条件：CurrentUserHolder 无用户时行为契约[m
[[1;34mINFO[m] Running [1m正常路径：CurrentUserHolder 有用户时行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.023 s -- in [1m正常路径：CurrentUserHolder 有用户时行为契约[m
[[1;34mINFO[m] Running [1m正常路径：auditorAware Bean 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.014 s -- in [1m正常路径：auditorAware Bean 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.158 s -- in com.neusoft.cloudclinic.common.config.[1mJpaAutoConfigurationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.event.[1mEventEnvelopeTest[m
[[1;34mINFO[m] Running [1m不可变数据载体契约：EventEnvelope 无状态变化方法[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in [1m不可变数据载体契约：EventEnvelope 无状态变化方法[m
[[1;34mINFO[m] Running [1m泛型行为契约：payload 类型安全[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in [1m泛型行为契约：payload 类型安全[m
[[1;34mINFO[m] Running [1m正常路径：setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1m正常路径：setter 行为契约[m
[[1;34mINFO[m] Running [1m边界条件：无参构造行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m边界条件：无参构造行为契约[m
[[1;34mINFO[m] Running [1m正常路径：全参构造行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m正常路径：全参构造行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.049 s -- in com.neusoft.cloudclinic.common.event.[1mEventEnvelopeTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mBaseEntityTest[m
[[1;34mINFO[m] Running [1m状态交互：子类实例独立，互不影响[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1m状态交互：子类实例独立，互不影响[m
[[1;34mINFO[m] Running [1m后置条件：子类继承 BaseEntity 的公开接口[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1m后置条件：子类继承 BaseEntity 的公开接口[m
[[1;34mINFO[m] Running [1m前置条件：新建实例所有审计字段为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.013 s -- in [1m前置条件：新建实例所有审计字段为 null[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.028 s -- in com.neusoft.cloudclinic.common.domain.[1mBaseEntityTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mOperationAuditTest[m
[[1;34mINFO[m] Running [1m状态交互：OperationAudit 完整审计记录构建[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1m状态交互：OperationAudit 完整审计记录构建[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.032 s -- in com.neusoft.cloudclinic.common.domain.[1mOperationAuditTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mOutboxEventTest[m
[[1;34mINFO[m] Running [1mOutboxStatus 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.019 s -- in [1mOutboxStatus 枚举行为契约[m
[[1;34mINFO[m] Running [1m状态交互：OutboxEvent 状态推进契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.014 s -- in [1m状态交互：OutboxEvent 状态推进契约[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.014 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m15[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.031 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.086 s -- in com.neusoft.cloudclinic.common.domain.[1mOutboxEventTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mOutboxDeliveryTest[m
[[1;34mINFO[m] Running [1mArchiveImpact 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1mArchiveImpact 枚举行为契约[m
[[1;34mINFO[m] Running [1mDeliveryStatus 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in [1mDeliveryStatus 枚举行为契约[m
[[1;34mINFO[m] Running [1m状态交互：OutboxDelivery 投递状态推进契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m9[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in [1m状态交互：OutboxDelivery 投递状态推进契约[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m9[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m14[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.016 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.063 s -- in com.neusoft.cloudclinic.common.domain.[1mOutboxDeliveryTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mIdempotencyRecordTest[m
[[1;34mINFO[m] Running [1mIdempotencyStatus 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1mIdempotencyStatus 枚举行为契约[m
[[1;34mINFO[m] Running [1m状态交互：IdempotencyRecord 状态推进契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1m状态交互：IdempotencyRecord 状态推进契约[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.032 s -- in com.neusoft.cloudclinic.common.domain.[1mIdempotencyRecordTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mInboxEventTest[m
[[1;34mINFO[m] Running [1mInboxStatus 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in [1mInboxStatus 枚举行为契约[m
[[1;34mINFO[m] Running [1m状态交互：InboxEvent 状态推进契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in [1m状态交互：InboxEvent 状态推进契约[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m16[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.013 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.047 s -- in com.neusoft.cloudclinic.common.domain.[1mInboxEventTest[m
[[1;34mINFO[m] 
[[1;34mINFO[m] Results:
[[1;34mINFO[m] 
[[1;34mINFO[m] [1;32mTests run: 184, Failures: 0, Errors: 0, Skipped: 0[m
[[1;34mINFO[m] 
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--------------------< [0;36mcom.neusoft:billing-service[0;1m >---------------------[m
[[1;34mINFO[m] [1mBuilding billing-service 0.0.1-SNAPSHOT                            [4/4][m
[[1;34mINFO[m] [1m--------------------------------[ jar ]---------------------------------[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-enforcer-plugin:3.5.0:enforce[m [1m(enforce-versions)[m @ [36mbilling-service[0;1m ---[m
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

2026-06-18T04:56:54.836Z  INFO 423023 --- [billing-service] [           main] c.n.c.b.c.BillingControllerTest          : Starting BillingControllerTest using Java 17.0.19 with PID 423023 (started by root in /root/work/backend-services/billing-service)
2026-06-18T04:56:54.838Z  INFO 423023 --- [billing-service] [           main] c.n.c.b.c.BillingControllerTest          : No active profile set, falling back to 1 default profile: "default"
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
2026-06-18T04:56:56.599Z  WARN 423023 --- [billing-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: ff1be9c9-8ee4-4dc0-a2d8-846739a95d92

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-18T04:56:56.605Z  INFO 423023 --- [billing-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-18T04:56:56.706Z  INFO 423023 --- [billing-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-18T04:56:56.707Z  INFO 423023 --- [billing-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-18T04:56:56.708Z  INFO 423023 --- [billing-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-06-18T04:56:56.733Z  INFO 423023 --- [billing-service] [           main] c.n.c.b.c.BillingControllerTest          : Started BillingControllerTest in 2.254 seconds (process running for 3.153)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.956 s -- in com.neusoft.cloudclinic.billing.controller.[1mBillingControllerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.billing.config.[1mBillingSecurityConfigTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-18T04:56:57.216Z  INFO 423023 --- [billing-service] [           main] c.n.c.b.c.BillingSecurityConfigTest      : Starting BillingSecurityConfigTest using Java 17.0.19 with PID 423023 (started by root in /root/work/backend-services/billing-service)
2026-06-18T04:56:57.217Z  INFO 423023 --- [billing-service] [           main] c.n.c.b.c.BillingSecurityConfigTest      : No active profile set, falling back to 1 default profile: "default"
2026-06-18T04:56:57.532Z  WARN 423023 --- [billing-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 04126260-6a21-486f-a7a1-e2d187bed058

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-18T04:56:57.532Z  INFO 423023 --- [billing-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-18T04:56:57.613Z  INFO 423023 --- [billing-service] [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-06-18T04:56:57.613Z  INFO 423023 --- [billing-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-06-18T04:56:57.614Z  INFO 423023 --- [billing-service] [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-06-18T04:56:57.621Z  INFO 423023 --- [billing-service] [           main] c.n.c.b.c.BillingSecurityConfigTest      : Started BillingSecurityConfigTest in 0.439 seconds (process running for 4.041)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.613 s -- in com.neusoft.cloudclinic.billing.config.[1mBillingSecurityConfigTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.billing.application.[1mBillingApplicationServiceTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m33[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.629 s -- in com.neusoft.cloudclinic.billing.application.[1mBillingApplicationServiceTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.billing.application.[1mBillingServiceApplicationTest[m

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::               (v3.5.15)

2026-06-18T04:56:58.480Z  INFO 423023 --- [billing-service] [           main] c.n.c.b.a.BillingServiceApplicationTest  : Starting BillingServiceApplicationTest using Java 17.0.19 with PID 423023 (started by root in /root/work/backend-services/billing-service)
2026-06-18T04:56:58.481Z  INFO 423023 --- [billing-service] [           main] c.n.c.b.a.BillingServiceApplicationTest  : No active profile set, falling back to 1 default profile: "default"
2026-06-18T04:56:58.901Z  INFO 423023 --- [billing-service] [           main] .s.d.r.c.RepositoryConfigurationDelegate : Bootstrapping Spring Data JPA repositories in DEFAULT mode.
2026-06-18T04:56:58.959Z  INFO 423023 --- [billing-service] [           main] .s.d.r.c.RepositoryConfigurationDelegate : Finished Spring Data repository scanning in 47 ms. Found 11 JPA repository interfaces.
2026-06-18T04:56:59.854Z  INFO 423023 --- [billing-service] [           main] com.zaxxer.hikari.HikariDataSource       : HikariPool-1 - Starting...
2026-06-18T04:57:00.148Z  INFO 423023 --- [billing-service] [           main] com.zaxxer.hikari.pool.HikariPool        : HikariPool-1 - Added connection conn0: url=jdbc:h2:mem:billing-test user=SA
2026-06-18T04:57:00.150Z  INFO 423023 --- [billing-service] [           main] com.zaxxer.hikari.HikariDataSource       : HikariPool-1 - Start completed.
2026-06-18T04:57:00.203Z  INFO 423023 --- [billing-service] [           main] org.flywaydb.core.FlywayExecutor         : Database: jdbc:h2:mem:billing-test (H2 2.3)
2026-06-18T04:57:00.242Z  INFO 423023 --- [billing-service] [           main] o.f.c.i.s.JdbcTableSchemaHistory         : Schema history table "public"."flyway_schema_history" does not exist yet
2026-06-18T04:57:00.244Z  INFO 423023 --- [billing-service] [           main] o.f.core.internal.command.DbValidate     : Successfully validated 3 migrations (execution time 00:00.013s)
2026-06-18T04:57:00.252Z  INFO 423023 --- [billing-service] [           main] o.f.c.i.s.JdbcTableSchemaHistory         : Creating Schema History table "public"."flyway_schema_history" ...
2026-06-18T04:57:00.291Z  INFO 423023 --- [billing-service] [           main] o.f.core.internal.command.DbMigrate      : Current version of schema "public": << Empty Schema >>
2026-06-18T04:57:00.305Z  INFO 423023 --- [billing-service] [           main] o.f.core.internal.command.DbMigrate      : Migrating schema "public" to version "1.0.0 - billing schema"
2026-06-18T04:57:00.350Z  INFO 423023 --- [billing-service] [           main] o.f.core.internal.command.DbMigrate      : Migrating schema "public" to version "1.1.0 - billing seed demo"
2026-06-18T04:57:00.360Z  INFO 423023 --- [billing-service] [           main] o.f.core.internal.command.DbMigrate      : Migrating schema "public" to version "1.2.0 - billing refund invoice settlement"
2026-06-18T04:57:00.437Z  INFO 423023 --- [billing-service] [           main] o.f.core.internal.command.DbMigrate      : Successfully applied 3 migrations to schema "public", now at version v1.2.0 (execution time 00:00.100s)
2026-06-18T04:57:00.537Z  INFO 423023 --- [billing-service] [           main] o.hibernate.jpa.internal.util.LogHelper  : HHH000204: Processing PersistenceUnitInfo [name: default]
2026-06-18T04:57:00.585Z  INFO 423023 --- [billing-service] [           main] org.hibernate.Version                    : HHH000412: Hibernate ORM core version 6.6.53.Final
2026-06-18T04:57:00.613Z  INFO 423023 --- [billing-service] [           main] o.h.c.internal.RegionFactoryInitiator    : HHH000026: Second-level cache disabled
2026-06-18T04:57:00.722Z  INFO 423023 --- [billing-service] [           main] o.s.o.j.p.SpringPersistenceUnitInfo      : No LoadTimeWeaver setup: ignoring JPA class transformer
2026-06-18T04:57:00.789Z  INFO 423023 --- [billing-service] [           main] org.hibernate.orm.connections.pooling    : HHH10001005: Database info:
	Database JDBC URL [Connecting through datasource 'HikariDataSource (HikariPool-1)']
	Database driver: undefined/unknown
	Database version: 2.3.232
	Autocommit mode: undefined/unknown
	Isolation level: undefined/unknown
	Minimum pool size: undefined/unknown
	Maximum pool size: undefined/unknown
2026-06-18T04:57:01.652Z  INFO 423023 --- [billing-service] [           main] o.h.e.t.j.p.i.JtaPlatformInitiator       : HHH000489: No JTA platform available (set 'hibernate.transaction.jta.platform' to enable JTA platform integration)
2026-06-18T04:57:01.680Z  INFO 423023 --- [billing-service] [           main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'
2026-06-18T04:57:02.184Z  WARN 423023 --- [billing-service] [           main] .s.s.UserDetailsServiceAutoConfiguration : 

Using generated security password: 5a8ac3b3-234a-4fe9-9647-eed972292047

This generated password is for development use only. Your security configuration must be updated before running your application in production.

2026-06-18T04:57:02.185Z  INFO 423023 --- [billing-service] [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name inMemoryUserDetailsManager
2026-06-18T04:57:02.416Z  INFO 423023 --- [billing-service] [           main] o.s.b.a.e.web.EndpointLinksResolver      : Exposing 2 endpoints beneath base path '/actuator'
2026-06-18T04:57:02.998Z  INFO 423023 --- [billing-service] [           main] c.n.c.b.a.BillingServiceApplicationTest  : Started BillingServiceApplicationTest in 4.548 seconds (process running for 9.417)
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 4.656 s -- in com.neusoft.cloudclinic.billing.application.[1mBillingServiceApplicationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.billing.security.[1mServiceTokenGuardTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.091 s -- in com.neusoft.cloudclinic.billing.security.[1mServiceTokenGuardTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.billing.security.[1mBillingJwtAuthenticationFilterTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.047 s -- in com.neusoft.cloudclinic.billing.security.[1mBillingJwtAuthenticationFilterTest[m
[[1;34mINFO[m] 
[[1;34mINFO[m] Results:
[[1;34mINFO[m] 
[[1;34mINFO[m] [1;32mTests run: 59, Failures: 0, Errors: 0, Skipped: 0[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] [1mReactor Summary for backend-services 0.0.1-SNAPSHOT:[m
[[1;34mINFO[m] 
[[1;34mINFO[m] backend-services ................................... [1;32mSUCCESS[m [  0.305 s]
[[1;34mINFO[m] common-lib-core .................................... [1;32mSUCCESS[m [  8.751 s]
[[1;34mINFO[m] common-lib ......................................... [1;32mSUCCESS[m [  1.359 s]
[[1;34mINFO[m] billing-service .................................... [1;32mSUCCESS[m [  9.862 s]
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] [1;32mBUILD SUCCESS[m
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] Total time:  20.706 s
[[1;34mINFO[m] Finished at: 2026-06-18T04:57:03Z
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m

[exit_code=0]
```
