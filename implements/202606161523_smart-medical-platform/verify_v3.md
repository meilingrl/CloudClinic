# 验证报告（v3）

## 结果
PASSED

## 统计
- 通过：366
- 失败：0

## 测试执行日志
[[1;34mINFO[m] Scanning for projects...
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] [1mReactor Build Order:[m
[[1;34mINFO[m] 
[[1;34mINFO[m] backend-services                                                   [pom]
[[1;34mINFO[m] common-lib-core                                                    [jar]
[[1;34mINFO[m] common-lib                                                         [jar]
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--------------------< [0;36mcom.neusoft:backend-services[0;1m >--------------------[m
[[1;34mINFO[m] [1mBuilding backend-services 0.0.1-SNAPSHOT                           [1/3][m
[[1;34mINFO[m] [1m--------------------------------[ pom ]---------------------------------[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-clean-plugin:3.4.1:clean[m [1m(default-clean)[m @ [36mbackend-services[0;1m ---[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-enforcer-plugin:3.5.0:enforce[m [1m(enforce-versions)[m @ [36mbackend-services[0;1m ---[m
[[1;34mINFO[m] Rule 0: org.apache.maven.enforcer.rules.version.RequireJavaVersion passed
[[1;34mINFO[m] Rule 1: org.apache.maven.enforcer.rules.dependency.DependencyConvergence passed
[[1;34mINFO[m] Rule 2: org.apache.maven.enforcer.rules.dependency.RequireUpperBoundDeps passed
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--------------------< [0;36mcom.neusoft:common-lib-core[0;1m >---------------------[m
[[1;34mINFO[m] [1mBuilding common-lib-core 0.0.1-SNAPSHOT                            [2/3][m
[[1;34mINFO[m] [1m--------------------------------[ jar ]---------------------------------[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-clean-plugin:3.4.1:clean[m [1m(default-clean)[m @ [36mcommon-lib-core[0;1m ---[m
[[1;34mINFO[m] Deleting /root/work/backend-services/common-lib-core/target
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
[[1;34mINFO[m] Recompiling the module because of [1mchanged source code[m.
[[1;34mINFO[m] Compiling 19 source files with javac [debug parameters release 17] to target/classes
[[1;34mINFO[m] /root/work/backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/config/JacksonConfig.java: /root/work/backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/config/JacksonConfig.java uses or overrides a deprecated API.
[[1;34mINFO[m] /root/work/backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/config/JacksonConfig.java: Recompile with -Xlint:deprecation for details.
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-resources-plugin:3.3.1:testResources[m [1m(default-testResources)[m @ [36mcommon-lib-core[0;1m ---[m
[[1;34mINFO[m] skip non existing resourceDirectory /root/work/backend-services/common-lib-core/src/test/resources
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-compiler-plugin:3.14.1:testCompile[m [1m(default-testCompile)[m @ [36mcommon-lib-core[0;1m ---[m
[[1;34mINFO[m] Recompiling the module because of [1mchanged dependency[m.
[[1;34mINFO[m] Compiling 16 source files with javac [debug parameters release 17] to target/test-classes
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
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.255 s -- in com.neusoft.cloudclinic.common.config.[1mJacksonConfigTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.config.[1mOpenApiConfigTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in com.neusoft.cloudclinic.common.config.[1mOpenApiConfigTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mResultTest[m
[[1;34mINFO[m] Running [1m状态交互：success 和 failure 的 traceId 不同[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.029 s -- in [1m状态交互：success 和 failure 的 traceId 不同[m
[[1;34mINFO[m] Running [1mfailureWithDetail(ErrorCode, String, ErrorDetail)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1mfailureWithDetail(ErrorCode, String, ErrorDetail)[m
[[1;34mINFO[m] Running [1mfailure(ErrorCode, String message)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1mfailure(ErrorCode, String message)[m
[[1;34mINFO[m] Running [1mfailure(ErrorCode)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in [1mfailure(ErrorCode)[m
[[1;34mINFO[m] Running [1msuccess(String message, T data)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in [1msuccess(String message, T data)[m
[[1;34mINFO[m] Running [1msuccess(T data)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in [1msuccess(T data)[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.074 s -- in com.neusoft.cloudclinic.common.api.[1mResultTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mPageRequestTest[m
[[1;34mINFO[m] Running [1mgetter/setter[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in [1mgetter/setter[m
[[1;34mINFO[m] Running [1m默认值[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in [1m默认值[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.016 s -- in com.neusoft.cloudclinic.common.api.[1mPageRequestTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mErrorDetailTest[m
[[1;34mINFO[m] Running [1m静态工厂方法 of()[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1m静态工厂方法 of()[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in com.neusoft.cloudclinic.common.api.[1mErrorDetailTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mPageResultTest[m
[[1;34mINFO[m] Running [1m静态工厂方法 of()[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.015 s -- in [1m静态工厂方法 of()[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.016 s -- in com.neusoft.cloudclinic.common.api.[1mPageResultTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.api.[1mErrorCodeTest[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in com.neusoft.cloudclinic.common.api.[1mErrorCodeTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.exception.[1mBusinessExceptionTest[m
[[1;34mINFO[m] Running [1m不可变性[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1m不可变性[m
[[1;34mINFO[m] Running [1m构造函数：BusinessException(ErrorCode, String, ErrorDetail)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in [1m构造函数：BusinessException(ErrorCode, String, ErrorDetail)[m
[[1;34mINFO[m] Running [1m构造函数：BusinessException(ErrorCode, String)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1m构造函数：BusinessException(ErrorCode, String)[m
[[1;34mINFO[m] Running [1m构造函数：BusinessException(ErrorCode)[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m构造函数：BusinessException(ErrorCode)[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.022 s -- in com.neusoft.cloudclinic.common.exception.[1mBusinessExceptionTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.exception.[1mGlobalExceptionHandlerTest[m
[[1;34mINFO[m] Running [1mhandleException[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1mhandleException[m
[[1;34mINFO[m] Running [1mhandleHttpMessageNotReadable[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in [1mhandleHttpMessageNotReadable[m
[[1;34mINFO[m] Running [1mhandleConstraintViolation[m
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.700 s -- in [1mhandleConstraintViolation[m
[[1;34mINFO[m] Running [1mhandleMethodArgumentNotValid[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.018 s -- in [1mhandleMethodArgumentNotValid[m
[[1;34mINFO[m] Running [1mhandleBusinessException[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1mhandleBusinessException[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.761 s -- in com.neusoft.cloudclinic.common.exception.[1mGlobalExceptionHandlerTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mSecurityAutoConfigurationTest[m
[[1;34mINFO[m] Running [1maddArgumentResolvers 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in [1maddArgumentResolvers 行为契约[m
[[1;34mINFO[m] Running [1mBean 创建行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in [1mBean 创建行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.025 s -- in com.neusoft.cloudclinic.common.security.[1mSecurityAutoConfigurationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mServiceTokenProviderTest[m
[[1;34mINFO[m] Running [1mServiceTokenProperties 默认值行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1mServiceTokenProperties 默认值行为契约[m
[[1;34mINFO[m] Running [1m构造前置条件行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in [1m构造前置条件行为契约[m
[[1;34mINFO[m] Running [1mparseClaims 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.125 s -- in [1mparseClaims 行为契约[m
[[1;34mINFO[m] Running [1mvalidateScope 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.024 s -- in [1mvalidateScope 行为契约[m
[[1;34mINFO[m] Running [1mparseAndValidate 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.535 s -- in [1mparseAndValidate 行为契约[m
[[1;34mINFO[m] Running [1mgenerateToken 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.018 s -- in [1mgenerateToken 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.737 s -- in com.neusoft.cloudclinic.common.security.[1mServiceTokenProviderTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mCurrentUserInfoTest[m
[[1;34mINFO[m] Running [1m全参构造行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1m全参构造行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in com.neusoft.cloudclinic.common.security.[1mCurrentUserInfoTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mCurrentUserHolderTest[m
[[1;34mINFO[m] Running [1m线程隔离行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1m线程隔离行为契约[m
[[1;34mINFO[m] Running [1mclear 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in [1mclear 行为契约[m
[[1;34mINFO[m] Running [1mset/get 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in [1mset/get 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.019 s -- in com.neusoft.cloudclinic.common.security.[1mCurrentUserHolderTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mJwtTokenProviderTest[m
[[1;34mINFO[m] Running [1mJwtProperties 默认值行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in [1mJwtProperties 默认值行为契约[m
[[1;34mINFO[m] Running [1m构造前置条件行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in [1m构造前置条件行为契约[m
[[1;34mINFO[m] Running [1mnullable claims 字段边界条件[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in [1mnullable claims 字段边界条件[m
[[1;34mINFO[m] Running [1mclaims 字段提取行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.015 s -- in [1mclaims 字段提取行为契约[m
[[1;34mINFO[m] Running [1mvalidateToken 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.513 s -- in [1mvalidateToken 行为契约[m
[[1;34mINFO[m] Running [1mparseClaims 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.001 s -- in [1mparseClaims 行为契约[m
[[1;34mINFO[m] Running [1mparseToken 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.518 s -- in [1mparseToken 行为契约[m
[[1;34mINFO[m] Running [1mgenerateAccessToken 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.024 s -- in [1mgenerateAccessToken 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 3.100 s -- in com.neusoft.cloudclinic.common.security.[1mJwtTokenProviderTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mCurrentUserArgumentResolverTest[m
[[1;34mINFO[m] Running [1mresolveArgument 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.149 s -- in [1mresolveArgument 行为契约[m
[[1;34mINFO[m] Running [1msupportsParameter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1msupportsParameter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.157 s -- in com.neusoft.cloudclinic.common.security.[1mCurrentUserArgumentResolverTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.security.[1mSecurityConstantsTest[m
[[1;34mINFO[m] Running [1m私有构造行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1m私有构造行为契约[m
[[1;34mINFO[m] Running [1m常量值行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m11[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.005 s -- in [1m常量值行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in com.neusoft.cloudclinic.common.security.[1mSecurityConstantsTest[m
[[1;34mINFO[m] 
[[1;34mINFO[m] Results:
[[1;34mINFO[m] 
[[1;34mINFO[m] [1;32mTests run: 182, Failures: 0, Errors: 0, Skipped: 0[m
[[1;34mINFO[m] 
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m-----------------------< [0;36mcom.neusoft:common-lib[0;1m >-----------------------[m
[[1;34mINFO[m] [1mBuilding common-lib 0.0.1-SNAPSHOT                                 [3/3][m
[[1;34mINFO[m] [1m--------------------------------[ jar ]---------------------------------[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-clean-plugin:3.4.1:clean[m [1m(default-clean)[m @ [36mcommon-lib[0;1m ---[m
[[1;34mINFO[m] Deleting /root/work/backend-services/common-lib/target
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
[[1;34mINFO[m] Recompiling the module because of [1mchanged dependency[m.
[[1;34mINFO[m] Compiling 18 source files with javac [debug parameters release 17] to target/classes
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-resources-plugin:3.3.1:testResources[m [1m(default-testResources)[m @ [36mcommon-lib[0;1m ---[m
[[1;34mINFO[m] skip non existing resourceDirectory /root/work/backend-services/common-lib/src/test/resources
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m--- [0;32mmaven-compiler-plugin:3.14.1:testCompile[m [1m(default-testCompile)[m @ [36mcommon-lib[0;1m ---[m
[[1;34mINFO[m] Recompiling the module because of [1mchanged dependency[m.
[[1;34mINFO[m] Compiling 8 source files with javac [debug parameters release 17] to target/test-classes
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
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in [1m边界条件：CurrentUserHolder 无用户时行为契约[m
[[1;34mINFO[m] Running [1m正常路径：CurrentUserHolder 有用户时行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1m正常路径：CurrentUserHolder 有用户时行为契约[m
[[1;34mINFO[m] Running [1m正常路径：auditorAware Bean 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1m正常路径：auditorAware Bean 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.127 s -- in com.neusoft.cloudclinic.common.config.[1mJpaAutoConfigurationTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.event.[1mEventEnvelopeTest[m
[[1;34mINFO[m] Running [1m不可变数据载体契约：EventEnvelope 无状态变化方法[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in [1m不可变数据载体契约：EventEnvelope 无状态变化方法[m
[[1;34mINFO[m] Running [1m泛型行为契约：payload 类型安全[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1m泛型行为契约：payload 类型安全[m
[[1;34mINFO[m] Running [1m正常路径：setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in [1m正常路径：setter 行为契约[m
[[1;34mINFO[m] Running [1m边界条件：无参构造行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m边界条件：无参构造行为契约[m
[[1;34mINFO[m] Running [1m正常路径：全参构造行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1m正常路径：全参构造行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.042 s -- in com.neusoft.cloudclinic.common.event.[1mEventEnvelopeTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mBaseEntityTest[m
[[1;34mINFO[m] Running [1m状态交互：子类实例独立，互不影响[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m1[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.003 s -- in [1m状态交互：子类实例独立，互不影响[m
[[1;34mINFO[m] Running [1m后置条件：子类继承 BaseEntity 的公开接口[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.014 s -- in [1m后置条件：子类继承 BaseEntity 的公开接口[m
[[1;34mINFO[m] Running [1m前置条件：新建实例所有审计字段为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m6[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in [1m前置条件：新建实例所有审计字段为 null[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.032 s -- in com.neusoft.cloudclinic.common.domain.[1mBaseEntityTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mOperationAuditTest[m
[[1;34mINFO[m] Running [1m状态交互：OperationAudit 完整审计记录构建[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m2[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in [1m状态交互：OperationAudit 完整审计记录构建[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.029 s -- in com.neusoft.cloudclinic.common.domain.[1mOperationAuditTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mOutboxEventTest[m
[[1;34mINFO[m] Running [1mOutboxStatus 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.015 s -- in [1mOutboxStatus 枚举行为契约[m
[[1;34mINFO[m] Running [1m状态交互：OutboxEvent 状态推进契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.020 s -- in [1m状态交互：OutboxEvent 状态推进契约[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.014 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m15[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.016 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.070 s -- in com.neusoft.cloudclinic.common.domain.[1mOutboxEventTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mOutboxDeliveryTest[m
[[1;34mINFO[m] Running [1mArchiveImpact 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1mArchiveImpact 枚举行为契约[m
[[1;34mINFO[m] Running [1mDeliveryStatus 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in [1mDeliveryStatus 枚举行为契约[m
[[1;34mINFO[m] Running [1m状态交互：OutboxDelivery 投递状态推进契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m9[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.007 s -- in [1m状态交互：OutboxDelivery 投递状态推进契约[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m9[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m14[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.045 s -- in com.neusoft.cloudclinic.common.domain.[1mOutboxDeliveryTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mIdempotencyRecordTest[m
[[1;34mINFO[m] Running [1mIdempotencyStatus 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m5[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1mIdempotencyStatus 枚举行为契约[m
[[1;34mINFO[m] Running [1m状态交互：IdempotencyRecord 状态推进契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m4[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m状态交互：IdempotencyRecord 状态推进契约[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m3[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.002 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m7[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.019 s -- in com.neusoft.cloudclinic.common.domain.[1mIdempotencyRecordTest[m
[[1;34mINFO[m] Running com.neusoft.cloudclinic.common.domain.[1mInboxEventTest[m
[[1;34mINFO[m] Running [1mInboxStatus 枚举行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1mInboxStatus 枚举行为契约[m
[[1;34mINFO[m] Running [1m状态交互：InboxEvent 状态推进契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m10[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.006 s -- in [1m状态交互：InboxEvent 状态推进契约[m
[[1;34mINFO[m] Running [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m8[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in [1m边界条件：可空字段默认为 null[m
[[1;34mINFO[m] Running [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1;32mTests run: [0;1;32m16[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in [1m正常路径：字段 getter/setter 行为契约[m
[[1;34mINFO[m] [1mTests run: [0;1m0[m, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.027 s -- in com.neusoft.cloudclinic.common.domain.[1mInboxEventTest[m
[[1;34mINFO[m] 
[[1;34mINFO[m] Results:
[[1;34mINFO[m] 
[[1;34mINFO[m] [1;32mTests run: 184, Failures: 0, Errors: 0, Skipped: 0[m
[[1;34mINFO[m] 
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] [1mReactor Summary for backend-services 0.0.1-SNAPSHOT:[m
[[1;34mINFO[m] 
[[1;34mINFO[m] backend-services ................................... [1;32mSUCCESS[m [  0.236 s]
[[1;34mINFO[m] common-lib-core .................................... [1;32mSUCCESS[m [ 10.111 s]
[[1;34mINFO[m] common-lib ......................................... [1;32mSUCCESS[m [  1.642 s]
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] [1;32mBUILD SUCCESS[m
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
[[1;34mINFO[m] Total time:  12.227 s
[[1;34mINFO[m] Finished at: 2026-06-16T23:27:21Z
[[1;34mINFO[m] [1m------------------------------------------------------------------------[m
