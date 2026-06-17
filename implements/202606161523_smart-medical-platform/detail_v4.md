# 详细设计（v4）

## 概述

创建 `backend-services/auth-service/`（端口 8101）服务骨架，实现账号认证、JWT 签发、角色切换、刷新令牌、退出、当前用户与权限查询、内部账号角色/禁用/角色权限维护入口，以及 `PermissionChangedEvent` Outbox 写入。服务基于 Spring Boot 3.5.15 + Spring MVC + JPA + Flyway，依赖 `common-lib` 和 `common-lib-core`。本轮同时修改 `common-lib-core` 的 `JwtTokenProvider`，在用户 access token 中补齐业务 claim `expiresAt`。

安全方案采用 Spring Security stateless filter chain：`/api/auth/login`、`/api/auth/refresh`、Knife4j、health 放行；受保护的用户端点通过本服务自定义 `AuthJwtAuthenticationFilter` 将 Bearer JWT 解析为 `CurrentUserInfo` 并写入 `SecurityContext`；内部端点由 `InternalAuthController` 使用 `ServiceTokenProvider` 校验 service token audience=`auth-service` 和固定 scope。无 token、无效 token、过期 token 均在过滤器或服务层映射为统一 `Result` 错误响应。

## 文件规划

| 文件路径 | 操作 | 职责 |
|---------|------|------|
| backend-services/pom.xml | 修改 | 增加 `<module>auth-service</module>` |
| backend-services/common-lib-core/src/main/java/com/neusoft/cloudclinic/common/security/JwtTokenProvider.java | 修改 | access token 增加 `expiresAt` claim 和读取方法 |
| backend-services/common-lib-core/src/test/java/com/neusoft/cloudclinic/common/security/JwtTokenProviderTest.java | 修改 | 覆盖 `expiresAt` claim |
| backend-services/auth-service/pom.xml | 新建 | Maven 模块定义，依赖 common-lib、web、data-jpa、flyway、mysql、security、knife4j、test |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/AuthServiceApplication.java | 新建 | Spring Boot 主类，显式扫描 auth-service 与 common-lib JPA 实体/Repository |
| backend-services/auth-service/src/main/resources/application.yml | 新建 | 端口 8101、MySQL `his_auth`、Flyway、JWT/service-token 配置，支持干净 MySQL 环境首次建库 |
| backend-services/auth-service/src/main/resources/db/migration/V1_0_0__auth_schema.sql | 新建 | `his_auth` schema 完整 DDL |
| backend-services/auth-service/src/main/resources/db/migration/V1_1_0__auth_seed_demo.sql | 新建 | 7 个角色、权限点、角色权限绑定和演示用户 |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/domain/AccountStatus.java | 新建 | 账号状态枚举 |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/domain/RoleType.java | 新建 | 角色类型枚举 |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/domain/PermissionType.java | 新建 | 权限点类型枚举 |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/domain/UserAccount.java | 新建 | 认证聚合根 |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/domain/RoleDefinition.java | 新建 | 角色定义 |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/domain/PermissionDefinition.java | 新建 | 权限点定义 |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/domain/RolePermissionBinding.java | 新建 | 角色权限绑定 |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/domain/RefreshToken.java | 新建 | 刷新令牌 |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/repository/UserAccountRepository.java | 新建 | UserAccount Repository |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/repository/RoleDefinitionRepository.java | 新建 | RoleDefinition Repository |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/repository/PermissionDefinitionRepository.java | 新建 | PermissionDefinition Repository |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/repository/RolePermissionBindingRepository.java | 新建 | RolePermissionBinding Repository |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/repository/RefreshTokenRepository.java | 新建 | RefreshToken Repository |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/application/AuthApplicationService.java | 新建 | 用户认证与权限维护用例编排 |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/application/ServiceTokenGuard.java | 新建 | 内部端点 service token 校验 |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/controller/AuthController.java | 新建 | 用户侧认证授权 HTTP API |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/controller/InternalAuthController.java | 新建 | 内部账号角色/禁用/角色权限维护 API |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/security/AuthJwtAuthenticationFilter.java | 新建 | Bearer JWT 认证过滤器 |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/security/CurrentUserAuthenticationToken.java | 新建 | Spring Security Authentication 载体 |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/security/JsonAuthenticationEntryPoint.java | 新建 | 未认证 JSON 响应 |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/config/AuthSecurityConfig.java | 新建 | SecurityFilterChain 与 PasswordEncoder |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/config/Knife4jConfig.java | 新建 | OpenAPI 文档配置 |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/dto/*.java | 新建 | 请求/响应 DTO |
| backend-services/auth-service/src/main/java/com/neusoft/cloudclinic/auth/event/PermissionChangedEventPayload.java | 新建 | PermissionChangedEvent payload |
| backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/domain/*.java | 新建 | 领域枚举和状态机单元测试 |
| backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/application/AuthApplicationServiceTest.java | 新建 | 登录/切换/refresh/logout/权限变更核心路径 |
| backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/controller/AuthControllerTest.java | 新建 | 用户端点请求/响应契约 |
| backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/controller/InternalAuthControllerTest.java | 新建 | 内部端点 service-token 与事件触发契约 |
| backend-services/auth-service/src/test/java/com/neusoft/cloudclinic/auth/security/AuthJwtAuthenticationFilterTest.java | 新建 | JWT 过滤器无 token/无效/过期/有效路径 |

## 类型定义

### common-lib-core JwtTokenProvider
**形态**：class（修改）
**包路径**：com.neusoft.cloudclinic.common.security
**职责**：签发和解析用户 JWT，补齐任务要求的 `expiresAt` 业务 claim

**签名变更**：
```java
public String generateAccessToken(Long accountId, String activeRole, Set<String> roles,
        Long patientId, Long staffId, Long departmentId, Long profileId,
        String tenant, long permissionsVersion, long tokenVersion)

public Instant getExpiresAt(Claims claims)
```

**契约**：
- `generateAccessToken(...)` 保持原签名不变，除标准 `exp` 外增加 `.claim("expiresAt", expiration.toInstant().toString())`。
- `getExpiresAt(Claims)` 优先读取 `expiresAt` ISO-8601 字符串；不存在时读取标准 `expiration`，用于兼容旧 token。
- 现有 `CurrentUserInfo` 暂不增加 expiresAt 字段，业务响应的 `expiresIn` 继续由 `JwtProperties.accessTokenTtlSeconds` 提供。

### AccountStatus
**形态**：enum
**包路径**：com.neusoft.cloudclinic.auth.domain
**职责**：账号生命周期状态

```java
public enum AccountStatus {
    ACTIVE,
    DISABLED,
    LOCKED
}
```

### RoleType
**形态**：enum
**包路径**：com.neusoft.cloudclinic.auth.domain
**职责**：角色类型

```java
public enum RoleType {
    SYSTEM,
    BUSINESS
}
```

### PermissionType
**形态**：enum
**包路径**：com.neusoft.cloudclinic.auth.domain
**职责**：权限点类型

```java
public enum PermissionType {
    MENU,
    OPERATION,
    SERVICE_SCOPE
}
```

### UserAccount
**形态**：class（@Entity）
**包路径**：com.neusoft.cloudclinic.auth.domain
**职责**：认证聚合根，承担登录凭据、账号状态、角色集合、JWT 失效版本和权限版本

```java
@Entity
@Table(name = "user_account")
public class UserAccount extends BaseEntity {
    private Long accountId;
    private String username;
    private String passwordHash;
    private AccountStatus accountStatus;
    private String defaultRole;
    private Long patientId;
    private Long staffId;
    private Long departmentId;
    private Long profileId;
    private String tenant;
    private Long tokenVersion;
    private Long permissionsVersion;
    private Set<String> roles;

    public boolean isActive();
    public boolean hasRole(String roleCode);
    public void switchDefaultRole(String roleCode);
    public long increaseTokenVersion();
    public long increasePermissionsVersion();
    public void disable();
    public void lock();
    public void activate();
}
```

**公开接口**：
- 全字段 getter/setter。
- `boolean isActive()`：`accountStatus == ACTIVE`。
- `boolean hasRole(String roleCode)`：判断 `roles` 包含目标角色。
- `void switchDefaultRole(String roleCode)`：目标角色必须已绑定，否则抛 `BusinessException(FORBIDDEN)`。
- `long increaseTokenVersion()`：`tokenVersion` 加 1 并返回新值。
- `long increasePermissionsVersion()`：`permissionsVersion` 加 1 并返回新值。
- `void disable()`：状态置为 `DISABLED`。
- `void lock()`：状态置为 `LOCKED`。
- `void activate()`：状态置为 `ACTIVE`。

**类型关系**：继承 `BaseEntity`；`roles` 使用 `@ElementCollection(fetch = FetchType.EAGER)` 映射 `user_account_role`。

### RoleDefinition
**形态**：class（@Entity）
**包路径**：com.neusoft.cloudclinic.auth.domain
**职责**：角色定义

```java
public class RoleDefinition extends BaseEntity {
    private String roleCode;
    private String roleName;
    private String description;
    private RoleType roleType;
    private Boolean enabled;

    public boolean isEnabled();
}
```

**公开接口**：全字段 getter/setter；`boolean isEnabled()`。

### PermissionDefinition
**形态**：class（@Entity）
**包路径**：com.neusoft.cloudclinic.auth.domain
**职责**：权限点定义

```java
public class PermissionDefinition extends BaseEntity {
    private String permissionCode;
    private String permissionName;
    private String description;
    private PermissionType permissionType;
    private String parentCode;
    private Integer sortOrder;
    private Boolean enabled;

    public boolean isEnabled();
}
```

**公开接口**：全字段 getter/setter；`boolean isEnabled()`。

### RolePermissionBinding
**形态**：class（@Entity）
**包路径**：com.neusoft.cloudclinic.auth.domain
**职责**：角色与权限点绑定

```java
public class RolePermissionBinding extends BaseEntity {
    private String roleCode;
    private String permissionCode;
}
```

**公开接口**：全字段 getter/setter。

### RefreshToken
**形态**：class（@Entity）
**包路径**：com.neusoft.cloudclinic.auth.domain
**职责**：刷新令牌持久化记录

```java
public class RefreshToken extends BaseEntity {
    private Long accountId;
    private String token;
    private LocalDateTime expiresAt;
    private Boolean revoked;
    private Long tokenVersion;

    public boolean isUsable(LocalDateTime now);
    public void revoke();
}
```

**公开接口**：
- 全字段 getter/setter。
- `boolean isUsable(LocalDateTime now)`：未撤销且 `expiresAt` 晚于 `now`。
- `void revoke()`：置 `revoked=true`。

### UserAccountRepository
**形态**：interface
**包路径**：com.neusoft.cloudclinic.auth.repository
**职责**：账号查询和角色影响范围查询

```java
public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByUsername(String username);
    Optional<UserAccount> findByAccountId(Long accountId);
    boolean existsByUsername(String username);
    boolean existsByAccountId(Long accountId);
    Optional<UserAccount> findByPatientId(Long patientId);
    Optional<UserAccount> findByStaffId(Long staffId);
    @Query("select distinct u from UserAccount u join u.roles r where r = :roleCode")
    List<UserAccount> findByRoleCode(String roleCode);
}
```

### RoleDefinitionRepository
**形态**：interface
**包路径**：com.neusoft.cloudclinic.auth.repository

```java
public interface RoleDefinitionRepository extends JpaRepository<RoleDefinition, Long> {
    Optional<RoleDefinition> findByRoleCode(String roleCode);
    List<RoleDefinition> findByEnabled(Boolean enabled);
    List<RoleDefinition> findByRoleType(RoleType roleType);
    boolean existsByRoleCode(String roleCode);
}
```

### PermissionDefinitionRepository
**形态**：interface
**包路径**：com.neusoft.cloudclinic.auth.repository

```java
public interface PermissionDefinitionRepository extends JpaRepository<PermissionDefinition, Long> {
    Optional<PermissionDefinition> findByPermissionCode(String permissionCode);
    List<PermissionDefinition> findByPermissionType(PermissionType permissionType);
    List<PermissionDefinition> findByEnabled(Boolean enabled);
    List<PermissionDefinition> findByPermissionCodeIn(Collection<String> permissionCodes);
    boolean existsByPermissionCode(String permissionCode);
}
```

### RolePermissionBindingRepository
**形态**：interface
**包路径**：com.neusoft.cloudclinic.auth.repository

```java
public interface RolePermissionBindingRepository extends JpaRepository<RolePermissionBinding, Long> {
    List<RolePermissionBinding> findByRoleCode(String roleCode);
    List<RolePermissionBinding> findByRoleCodeIn(Collection<String> roleCodes);
    List<RolePermissionBinding> findByPermissionCode(String permissionCode);
    @Modifying
    @Transactional
    void deleteByRoleCode(String roleCode);
}
```

### RefreshTokenRepository
**形态**：interface
**包路径**：com.neusoft.cloudclinic.auth.repository

```java
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    List<RefreshToken> findByAccountIdAndRevokedFalse(Long accountId);
    @Modifying
    @Transactional
    int deleteByAccountIdAndRevokedFalse(Long accountId);
    @Modifying
    @Transactional
    int deleteByAccountId(Long accountId);
}
```

## DTO 定义

### 用户侧 DTO
**包路径**：com.neusoft.cloudclinic.auth.dto

```java
public class LoginRequest {
    @NotBlank
    private String username;
    @NotBlank
    private String password;
}

public class LoginResponse {
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private long expiresIn;
    private String activeRole;
    private Set<String> roles;
    private long permissionsVersion;
    private long tokenVersion;
}

public class SwitchRoleRequest {
    @NotBlank
    private String targetRole;
}

public class SwitchRoleResponse {
    private String accessToken;
    private String tokenType;
    private long expiresIn;
    private String activeRole;
    private long permissionsVersion;
    private long tokenVersion;
}

public class RefreshRequest {
    @NotBlank
    private String refreshToken;
}

public class RefreshResponse {
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private long expiresIn;
    private String activeRole;
    private long permissionsVersion;
    private long tokenVersion;
}

public class CurrentUserResponse {
    private Long accountId;
    private String username;
    private String activeRole;
    private Set<String> roles;
    private Long patientId;
    private Long staffId;
    private Long departmentId;
    private Long profileId;
    private String tenant;
    private String accountStatus;
    private long permissionsVersion;
    private long tokenVersion;
}

public class PermissionResponse {
    private String activeRole;
    private List<String> permissions;
    private long permissionsVersion;
}
```

**公开接口**：所有 DTO 提供无参构造和全字段 getter/setter。

### 内部维护 DTO
**包路径**：com.neusoft.cloudclinic.auth.dto

```java
public class BindAccountRolesRequest {
    @NotEmpty
    private Set<String> roles;
    @NotBlank
    private String defaultRole;
    private Long patientId;
    private Long staffId;
    private Long departmentId;
    private Long profileId;
    private String tenant;
}

public class DisableAccountRequest {
    @NotBlank
    private String reason;
}

public class ReplaceRolePermissionsRequest {
    @NotEmpty
    private Set<String> permissionCodes;
    @NotBlank
    private String reason;
}

public class PermissionMutationResponse {
    private int affectedAccountCount;
    private List<Long> affectedAccountIds;
}
```

**公开接口**：所有 DTO 提供无参构造和全字段 getter/setter。

## Event 定义

### PermissionChangedEventPayload
**形态**：class
**包路径**：com.neusoft.cloudclinic.auth.event
**职责**：权限版本变化事件 payload；账号 ID 与领域模型统一为 `Long`

```java
public class PermissionChangedEventPayload {
    private Long accountId;
    private Set<String> affectedRoles;
    private long oldPermissionsVersion;
    private long newPermissionsVersion;
    private String reason;

    public PermissionChangedEventPayload();
    public PermissionChangedEventPayload(Long accountId, Set<String> affectedRoles,
            long oldPermissionsVersion, long newPermissionsVersion, String reason);
}
```

**公开接口**：全字段 getter/setter。

**Outbox 契约**：
- `eventType`：`PermissionChangedEvent`
- `eventVersion`：`1`
- `topic`：`cloudclinic.auth`
- `routingKey`：`auth.permission.changed`
- `aggregateType`：`UserAccount`
- `aggregateId`：`String.valueOf(accountId)`
- `aggregateVersion`：`newPermissionsVersion` 转 `Integer`，溢出时取 `Integer.MAX_VALUE`
- `payloadJson`：`EventEnvelope<PermissionChangedEventPayload>` 的 JSON
- `status`：`OutboxStatus.NEW`
- `retryCount`：`0`

## Application Service

### AuthApplicationService
**形态**：class（@Service）
**包路径**：com.neusoft.cloudclinic.auth.application
**职责**：认证、刷新令牌和权限变更事务编排

```java
@Service
public class AuthApplicationService {
    public AuthApplicationService(UserAccountRepository userAccountRepository,
            RoleDefinitionRepository roleDefinitionRepository,
            PermissionDefinitionRepository permissionDefinitionRepository,
            RolePermissionBindingRepository rolePermissionBindingRepository,
            RefreshTokenRepository refreshTokenRepository,
            OutboxEventRepository outboxEventRepository,
            JwtTokenProvider jwtTokenProvider,
            JwtProperties jwtProperties,
            PasswordEncoder passwordEncoder,
            ObjectMapper objectMapper);

    @Transactional
    public LoginResponse login(LoginRequest request);

    @Transactional
    public SwitchRoleResponse switchRole(Long accountId, SwitchRoleRequest request);

    @Transactional
    public RefreshResponse refresh(RefreshRequest request);

    @Transactional
    public void logout(Long accountId);

    @Transactional(readOnly = true)
    public CurrentUserResponse me(Long accountId, String activeRole);

    @Transactional(readOnly = true)
    public PermissionResponse permissions(Long accountId, String activeRole);

    @Transactional
    public PermissionMutationResponse bindAccountRoles(Long accountId, BindAccountRolesRequest request, String reason);

    @Transactional
    public PermissionMutationResponse disableAccount(Long accountId, DisableAccountRequest request);

    @Transactional
    public PermissionMutationResponse replaceRolePermissions(String roleCode, ReplaceRolePermissionsRequest request);
}
```

**公开接口行为**：
- `login`：用户名查账号；账号不存在、密码错误抛 `BusinessException(AUTH_REQUIRED)`；非 ACTIVE 抛 `STATE_CONFLICT`；默认角色不存在时取 `roles` 字典序第一个；签发 access token 和 refresh token。
- `switchRole`：账号必须 ACTIVE；目标角色必须属于账号角色且角色定义启用；签发新 access token，不创建 refresh token。
- `refresh`：refresh token 不存在抛 `AUTH_REQUIRED`；已过期抛 `TOKEN_EXPIRED`；已撤销抛 `TOKEN_REVOKED`；账号 tokenVersion 与刷新令牌 tokenVersion 不一致抛 `TOKEN_REVOKED`；成功后撤销旧刷新令牌、创建新刷新令牌并签发新 access token。
- `logout`：撤销账号全部未撤销刷新令牌。
- `me`：按 accountId 返回账号信息，`activeRole` 使用当前 JWT claim。
- `permissions`：按当前 activeRole 查询启用权限点编码列表。
- `bindAccountRoles`：内部入口；校验全部角色存在且启用；变更账号 `roles/defaultRole/patientId/staffId/departmentId/profileId/tenant`；若 `roles/defaultRole/patientId/staffId/departmentId/profileId/tenant` 任一字段变化，递增 `tokenVersion` 并撤销该账号未撤销 refresh token，使携带旧身份上下文或旧角色集合的 access/refresh token 全部失效；若角色集合或默认角色变化，额外递增 `permissionsVersion` 并写 `PermissionChangedEvent`；若仅 `patientId/staffId/departmentId/profileId/tenant` 变化，不递增 `permissionsVersion` 且不写 `PermissionChangedEvent`，因为本任务权限快照只由 activeRole 与 role-permission 绑定决定，身份绑定字段只通过 `tokenVersion` 失效旧 JWT claim；返回受影响账号。
- `disableAccount`：内部入口；状态置 DISABLED，递增 `tokenVersion` 和 `permissionsVersion`，撤销 refresh token，写 `PermissionChangedEvent`，返回受影响账号。
- `replaceRolePermissions`：内部入口；校验角色存在且启用；校验全部权限存在且启用；重建 `role_permission_binding`；查询持有该角色的账号，逐个递增 `permissionsVersion` 并写 `PermissionChangedEvent`；返回受影响账号列表。

**私有辅助方法签名**：
```java
private UserAccount loadAccount(Long accountId);
private List<String> resolveEnabledPermissions(Collection<String> roleCodes);
private List<String> resolveEnabledPermissions(String roleCode);
private String generateAccessToken(UserAccount account, String activeRole);
private RefreshToken createRefreshToken(UserAccount account);
private void publishPermissionChanged(UserAccount account, Set<String> affectedRoles,
        long oldVersion, long newVersion, String reason);
```

## HTTP 边界

### AuthController
**形态**：class（@RestController）
**包路径**：com.neusoft.cloudclinic.auth.controller
**职责**：用户侧认证授权 API

```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody @Valid LoginRequest request);

    @PostMapping("/switch-role")
    public Result<SwitchRoleResponse> switchRole(@CurrentUser CurrentUserInfo currentUser,
            @RequestBody @Valid SwitchRoleRequest request);

    @PostMapping("/refresh")
    public Result<RefreshResponse> refresh(@RequestBody @Valid RefreshRequest request);

    @PostMapping("/logout")
    public Result<Void> logout(@CurrentUser CurrentUserInfo currentUser);

    @GetMapping("/me")
    public Result<CurrentUserResponse> me(@CurrentUser CurrentUserInfo currentUser);

    @GetMapping("/permissions")
    public Result<PermissionResponse> permissions(@CurrentUser CurrentUserInfo currentUser);
}
```

**认证前置条件**：
- 除 `/login`、`/refresh` 外均由 `AuthJwtAuthenticationFilter` 保证已认证。
- Controller 仍对 `currentUser == null` 做兜底校验，抛 `BusinessException(AUTH_REQUIRED)`。

### InternalAuthController
**形态**：class（@RestController）
**包路径**：com.neusoft.cloudclinic.auth.controller
**职责**：供 catalog-service / ops-service 等内部服务维护账号角色和权限

```java
@RestController
@RequestMapping("/api/internal/auth")
public class InternalAuthController {
    @PutMapping("/accounts/{accountId}/roles")
    public Result<PermissionMutationResponse> bindAccountRoles(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long accountId,
            @RequestBody @Valid BindAccountRolesRequest request);

    @PostMapping("/accounts/{accountId}/disable")
    public Result<PermissionMutationResponse> disableAccount(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long accountId,
            @RequestBody @Valid DisableAccountRequest request);

    @PutMapping("/roles/{roleCode}/permissions")
    public Result<PermissionMutationResponse> replaceRolePermissions(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable String roleCode,
            @RequestBody @Valid ReplaceRolePermissionsRequest request);
}
```

**service-token scope**：
- `PUT /api/internal/auth/accounts/{accountId}/roles`：`auth.account.bind`
- `POST /api/internal/auth/accounts/{accountId}/disable`：`auth.account.disable`
- `PUT /api/internal/auth/roles/{roleCode}/permissions`：`auth.permission.bind`

**错误返回**：
- service token 缺失或格式错误：`BusinessException(SERVICE_AUTH_REQUIRED)`。
- service token 过期：`BusinessException(SERVICE_TOKEN_EXPIRED)`。
- scope 不匹配：`BusinessException(SERVICE_SCOPE_DENIED)`。
- `Authorization` header 必须声明 `required = false`，缺失 header 不允许被 Spring MVC 提前拦截，必须进入 `ServiceTokenGuard.requireScope(...)` 后按上述错误码返回。

### ServiceTokenGuard
**形态**：class（@Service）
**包路径**：com.neusoft.cloudclinic.auth.application
**职责**：内部端点 service token 校验

```java
@Service
public class ServiceTokenGuard {
    public ServiceTokenGuard(ServiceTokenProvider serviceTokenProvider);
    public Claims requireScope(String authorizationHeader, String requiredScope);
}
```

**行为契约**：
- `authorizationHeader == null`、空白或不以 `Bearer ` 开头时，抛 `BusinessException(ErrorCode.SERVICE_AUTH_REQUIRED)`。
- 去除 `Bearer ` 前缀后 token 为空白时，抛 `BusinessException(ErrorCode.SERVICE_AUTH_REQUIRED)`。
- 调用 `serviceTokenProvider.parseAndValidate(token, "auth-service")`；该方法负责将无效 token/audience 不匹配映射为 `SERVICE_AUTH_REQUIRED`，将过期 token 映射为 `SERVICE_TOKEN_EXPIRED`。
- 调用 `serviceTokenProvider.validateScope(jws.getPayload(), requiredScope)`；scope 不匹配映射为 `SERVICE_SCOPE_DENIED`。
- 返回已验证 `Claims`，供 Controller 提取 traceId/tenant（如需要）。

## Security 设计

### CurrentUserAuthenticationToken
**形态**：class
**包路径**：com.neusoft.cloudclinic.auth.security
**职责**：将 `CurrentUserInfo` 适配为 Spring Security `Authentication`

```java
public class CurrentUserAuthenticationToken extends AbstractAuthenticationToken {
    public CurrentUserAuthenticationToken(CurrentUserInfo principal);
    @Override
    public Object getCredentials();
    @Override
    public CurrentUserInfo getPrincipal();
}
```

**契约**：构造后 `setAuthenticated(true)`；authorities 为空集合，方法级权限本任务不实现。

### AuthJwtAuthenticationFilter
**形态**：class（extends OncePerRequestFilter）
**包路径**：com.neusoft.cloudclinic.auth.security
**职责**：受保护用户端点的 JWT 认证

```java
public class AuthJwtAuthenticationFilter extends OncePerRequestFilter {
    public AuthJwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider,
            UserAccountRepository userAccountRepository,
            ObjectMapper objectMapper);

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException;
}
```

**过滤范围**：
- 不过滤：`/api/auth/login`、`/api/auth/refresh`、`/api/internal/auth/**`、`/swagger-ui.html`、`/swagger-ui/**`、`/v3/api-docs/**`、`/doc.html`、`/webjars/**`、`/knife4j/**`、`/actuator/health`。
- 过滤：`/api/auth/switch-role`、`/api/auth/logout`、`/api/auth/me`、`/api/auth/permissions`。

**错误返回**：
- Authorization header 缺失或不是 `Bearer `：HTTP 401 + `Result.failure(ErrorCode.AUTH_REQUIRED)`。
- JWT 过期：HTTP 401 + `Result.failure(ErrorCode.TOKEN_EXPIRED)`。
- JWT 解析失败或 accountId 缺失：HTTP 401 + `Result.failure(ErrorCode.AUTH_REQUIRED)`。
- 账号不存在、非 ACTIVE：HTTP 401/409，分别映射 `AUTH_REQUIRED` / `STATE_CONFLICT`。
- JWT `tokenVersion` 小于账号当前 `tokenVersion`：HTTP 401 + `Result.failure(ErrorCode.TOKEN_REVOKED)`。
- JWT `permissionsVersion` 小于账号当前 `permissionsVersion`：HTTP 401 + `Result.failure(ErrorCode.PERMISSION_VERSION_EXPIRED)`。

**成功后置条件**：
- 创建 `CurrentUserInfo`。
- `CurrentUserHolder.set(currentUserInfo)`。
- `SecurityContextHolder.getContext().setAuthentication(new CurrentUserAuthenticationToken(currentUserInfo))`。
- filter finally 中清理 `CurrentUserHolder` 和 `SecurityContextHolder`。

### JsonAuthenticationEntryPoint
**形态**：class
**包路径**：com.neusoft.cloudclinic.auth.security
**职责**：Spring Security 未认证兜底 JSON 输出

```java
public class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {
    public JsonAuthenticationEntryPoint(ObjectMapper objectMapper);
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException authException) throws IOException;
}
```

**契约**：输出 HTTP 401 + `Result.failure(ErrorCode.AUTH_REQUIRED)`。

### AuthSecurityConfig
**形态**：class（@Configuration）
**包路径**：com.neusoft.cloudclinic.auth.config
**职责**：安全链与密码编码器

```java
@Configuration
public class AuthSecurityConfig {
    @Bean
    public SecurityFilterChain authSecurityFilterChain(HttpSecurity http,
            AuthJwtAuthenticationFilter authJwtAuthenticationFilter,
            JsonAuthenticationEntryPoint jsonAuthenticationEntryPoint) throws Exception;

    @Bean
    public AuthJwtAuthenticationFilter authJwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider,
            UserAccountRepository userAccountRepository,
            ObjectMapper objectMapper);

    @Bean
    public JsonAuthenticationEntryPoint jsonAuthenticationEntryPoint(ObjectMapper objectMapper);

    @Bean
    public PasswordEncoder passwordEncoder();
}
```

**SecurityFilterChain 规则**：
- `csrf().disable()`。
- `sessionCreationPolicy(STATELESS)`。
- permitAll：登录、刷新、内部端点、文档、health。
- authenticated：其他请求。
- `addFilterBefore(authJwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)`。
- 禁用 httpBasic、formLogin、logout。

## 配置设计

### AuthServiceApplication
**形态**：class（@SpringBootApplication）
**包路径**：com.neusoft.cloudclinic.auth

```java
@SpringBootApplication
@EntityScan({
        "com.neusoft.cloudclinic.auth.domain",
        "com.neusoft.cloudclinic.common.domain"
})
@EnableJpaRepositories({
        "com.neusoft.cloudclinic.auth.repository",
        "com.neusoft.cloudclinic.common.repository"
})
public class AuthServiceApplication {
    public static void main(String[] args);
}
```

**JPA 扫描契约**：
- 启动类保持在 `com.neusoft.cloudclinic.auth` 包内。
- 必须显式声明 `@EntityScan`，同时纳入 `com.neusoft.cloudclinic.auth.domain` 与 `com.neusoft.cloudclinic.common.domain`，确保 `OutboxEvent`、`OutboxDelivery`、`InboxEvent`、`IdempotencyRecord`、`OperationAudit` 等公共实体被当前 persistence unit 管理。
- 必须显式声明 `@EnableJpaRepositories`，同时纳入 `com.neusoft.cloudclinic.auth.repository` 与 `com.neusoft.cloudclinic.common.repository`，确保 `OutboxEventRepository` 等 common-lib Repository 可被 `AuthApplicationService` 注入。
- `JpaAutoConfiguration` 仍通过 common-lib 自动配置注册 `AuditorAware<String>`，本服务不重复定义审计 Bean。

### Knife4jConfig
**形态**：class（@Configuration）
**包路径**：com.neusoft.cloudclinic.auth.config

```java
@Configuration
public class Knife4jConfig {
    @Bean
    public OpenAPI customOpenAPI();
}
```

### application.yml
**关键配置**：
```yaml
server:
  port: 8101
spring:
  application:
    name: auth-service
  datasource:
    url: jdbc:mysql://localhost:3306/his_auth?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: ${MYSQL_USERNAME:root}
    password: ${MYSQL_PASSWORD:root}
  jpa:
    hibernate:
      ddl-auto: validate
    open-in-view: false
  flyway:
    enabled: true
    create-schemas: true
    schemas: his_auth
    default-schema: his_auth
cloudclinic:
  jwt:
    issuer: cloudclinic
    signing-secret: ${JWT_SIGNING_SECRET:change-me-change-me-change-me-change-me}
    access-token-ttl-seconds: 1800
    refresh-token-ttl-seconds: 604800
  service-token:
    issuer: cloudclinic-service
    secret: ${SERVICE_TOKEN_SECRET:change-me-service-token-secret-32-bytes}
    ttl-seconds: 300
    allowed-clock-skew-seconds: 30
```

**配置绑定契约**：
- JWT 配置必须使用 `cloudclinic.jwt` 前缀，与 `common-lib-core` 中 `JwtProperties @ConfigurationProperties(prefix = "cloudclinic.jwt")` 保持一致。
- service token 配置必须使用 `cloudclinic.service-token` 前缀，与 `ServiceTokenProperties @ConfigurationProperties(prefix = "cloudclinic.service-token")` 保持一致。
- `JWT_SIGNING_SECRET` 必须能绑定到 `cloudclinic.jwt.signing-secret`，`SERVICE_TOKEN_SECRET` 必须能绑定到 `cloudclinic.service-token.secret`；默认值长度必须满足 JJWT HMAC key 最小长度要求。
- 干净 MySQL 环境首次启动时，JDBC URL 使用 `createDatabaseIfNotExist=true` 允许驱动在连接 `his_auth` 前创建 schema；Flyway 仍执行 `CREATE SCHEMA IF NOT EXISTS his_auth` 与后续 DDL，以保证部署脚本已预建库和未预建库两种场景行为一致。

## Flyway DDL

### V1_0_0__auth_schema.sql
**职责**：创建 `his_auth` schema 和 auth-service 独占业务表，公共表结构与 common-lib JPA 实体字段对齐。

**首次启动契约**：
- migration 文件开头必须包含 `CREATE SCHEMA IF NOT EXISTS his_auth DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;` 和 `USE his_auth;`。
- `application.yml` 的 datasource URL 必须包含 `createDatabaseIfNotExist=true`，因此目标库不存在时应用仍能建立连接并触发 Flyway。
- Flyway `schemas/default-schema` 均为 `his_auth`，公共表与 auth-service 独占表均落入同一服务私有 schema。

**表清单与关键约束**：
- `user_account`：`id` PK、`account_id` unique、`username` unique、`password_hash`、`account_status`、`default_role`、`patient_id`、`staff_id`、`department_id`、`profile_id`、`tenant`、`token_version`、`permissions_version`、公共审计字段。
- `user_account_role`：`user_account_id`、`role_code`，唯一约束 `(user_account_id, role_code)`。
- `role_definition`：`role_code` unique、`role_name`、`description`、`role_type`、`enabled`、公共审计字段。
- `permission_definition`：`permission_code` unique、`permission_name`、`description`、`permission_type`、`parent_code`、`sort_order`、`enabled`、公共审计字段。
- `role_permission_binding`：`role_code`、`permission_code`，唯一约束 `(role_code, permission_code)`。
- `refresh_token`：`token` unique、`account_id`、`expires_at`、`revoked`、`token_version`、公共审计字段。
- `outbox_event`、`outbox_delivery`、`inbox_event`、`idempotency_record`、`operation_audit`：字段与 common-lib v3 设计一致。

**DDL 约束**：
- 所有业务表包含 `id bigint auto_increment primary key`、`created_at`、`updated_at`、`created_by`、`updated_by`、`version`。
- 枚举字段使用 `varchar` 存储 Java enum name。
- 所有 unique/index 名称与 JPA 注解一致。

### V1_1_0__auth_seed_demo.sql
**职责**：插入演示基础数据。

**角色种子**：
- `PATIENT`、`DOCTOR`、`MEDICAL_TECH`、`TREATMENT`、`PHARMACIST`、`CASHIER`、`ADMIN`

**权限点种子**：
- 菜单权限：`menu.patient`、`menu.doctor`、`menu.medical-tech`、`menu.treatment`、`menu.pharmacy`、`menu.cashier`、`menu.admin`
- 操作权限：`auth.login`、`auth.switch-role`、`auth.me`、`auth.permissions`
- 服务 scope：`auth.account.bind`、`auth.account.disable`、`auth.permission.bind`

**演示账号**：
- `admin`：角色 `ADMIN`，默认角色 `ADMIN`
- `doctor_demo`：角色 `DOCTOR`，默认角色 `DOCTOR`
- `patient_demo`：角色 `PATIENT`，默认角色 `PATIENT`
- 密码使用 BCrypt hash，不存明文。

## 错误处理

- 用户认证失败：`BusinessException(ErrorCode.AUTH_REQUIRED)`。
- access token 过期：过滤器捕获 `ExpiredJwtException` 后返回 `TOKEN_EXPIRED`。
- refresh token 被撤销或 tokenVersion 失效：`TOKEN_REVOKED`。
- JWT permissionsVersion 落后：`PERMISSION_VERSION_EXPIRED`。
- 账号禁用、锁定、角色/权限停用导致当前状态不可操作：`STATE_CONFLICT`。
- 请求参数错误：Bean Validation + `GlobalExceptionHandler` 返回 `VALIDATION_FAILED`。
- 内部 service token 缺失/错误/过期/scope 不足：`SERVICE_AUTH_REQUIRED`、`SERVICE_TOKEN_EXPIRED`、`SERVICE_SCOPE_DENIED`。
- 资源不存在：`NOT_FOUND`。

## 行为契约

- access token 必须包含：`accountId`、`activeRole`、`roles`、`patientId`、`staffId`、`departmentId`、`profileId`、`tenant`、`permissionsVersion`、`tokenVersion`、`expiresAt`，以及标准 `exp`。
- 受保护用户端点必须先通过 `AuthJwtAuthenticationFilter`，Controller 不承担主认证逻辑，只做兜底。
- refresh token 只用于 `/api/auth/refresh`，不接受作为 Bearer access token。
- logout 撤销账号全部未撤销 refresh token，不递增 `tokenVersion`。
- disableAccount 必须撤销 refresh token、递增 `tokenVersion` 和 `permissionsVersion`。
- `bindAccountRoles` 修改任何进入 JWT claim 的账号字段（`roles/defaultRole/patientId/staffId/departmentId/profileId/tenant`）时，必须递增 `tokenVersion` 并撤销未撤销 refresh token；旧 access token 在过滤器版本校验中返回 `TOKEN_REVOKED`，旧 refresh token 在 refresh 版本校验中返回 `TOKEN_REVOKED`。
- 账号角色集合、默认角色或角色权限绑定变化时必须递增相关账号的 `permissionsVersion` 并写 Outbox。
- 身份绑定字段（`patientId/staffId/departmentId/profileId/tenant`）不参与本服务权限列表计算；仅这些字段变化时不写 `PermissionChangedEvent`，由 `tokenVersion` 承担旧 JWT 身份上下文失效。
- `PermissionChangedEventPayload.accountId` 使用 `Long`，Outbox 的 `aggregateId` 边界再字符串化。
- `replaceRolePermissions` 即使新旧权限集合一致，也可以短路返回 `affectedAccountCount=0` 且不写事件；若执行重建，则必须对持有该角色账号逐个写事件。

## 依赖关系

- auth-service 依赖 `common-lib`，间接获得 common-lib-core API、安全工具、JPA 基类和公共 Repository。
- `AuthServiceApplication` 显式扫描 auth-service 与 common-lib 的 JPA entity/repository 包，保证公共 Outbox/Inbox/审计 Repository 在 auth-service 中可用。
- `AuthApplicationService` 依赖 `JwtTokenProvider`、`JwtProperties`、`PasswordEncoder`、`ObjectMapper` 和 6 个 Repository。
- `AuthJwtAuthenticationFilter` 依赖 `JwtTokenProvider` 与 `UserAccountRepository`，负责把 JWT claims 和数据库版本号对齐。
- `InternalAuthController` 依赖 `ServiceTokenGuard` 与 `AuthApplicationService`。
- Outbox 写入使用 common-lib 的 `OutboxEventRepository` 和 `OutboxEvent` 实体，本任务不实现 RabbitMQ publisher。

## 测试设计

- `UserAccountTest`：ACTIVE/DISABLED/LOCKED 状态、角色切换、tokenVersion/permissionsVersion 增量。
- `RoleDefinitionTest`、`PermissionDefinitionTest`：启停与枚举字段。
- `AuthApplicationServiceTest`：登录成功/密码错误/禁用账号、角色切换成功/非法角色、refresh 成功/过期/撤销/logout、bindAccountRoles 角色变化写 Outbox、bindAccountRoles 仅身份绑定字段变化递增 tokenVersion 且不写 Outbox、disableAccount/replaceRolePermissions 写 Outbox。
- `AuthControllerTest`：公开端点和受保护端点响应结构。
- `InternalAuthControllerTest`：service token 缺失、格式错误、过期、scope 错误、scope 正确触发应用服务；缺失 header 必须进入 `ServiceTokenGuard` 并返回 `SERVICE_AUTH_REQUIRED`。
- `AuthJwtAuthenticationFilterTest`：无 token、无效 token、过期 token、tokenVersion 失效、permissionsVersion 失效、有效 token 写入 SecurityContext。
- `JwtTokenProviderTest`：生成 token 包含 `expiresAt`，`getExpiresAt` 能读取 `expiresAt` 或标准 `exp`。

## 修订说明（v4 r2)

| 审查意见 | 修改措施 |
|---------|---------|
| AuthSecurityConfig 使用 authenticated 但没有 JWT 认证链，受保护端点会被拦截 | 新增 `AuthJwtAuthenticationFilter`、`CurrentUserAuthenticationToken`、`JsonAuthenticationEntryPoint`，明确过滤范围、SecurityContext 写入、无 token/无效/过期 token 的统一错误返回 |
| PermissionChangedEvent 缺少真实触发入口 | 新增 `InternalAuthController`、`ServiceTokenGuard` 和 `AuthApplicationService.bindAccountRoles/disableAccount/replaceRolePermissions`，明确递增 `permissionsVersion`、撤销 refresh token 和写 Outbox 的触发路径 |
| JWT claims 缺少 `expiresAt` 闭环 | 将 `common-lib-core` 的 `JwtTokenProvider` 纳入本任务修改范围，保持原生成方法签名并增加 `expiresAt` claim 与 `getExpiresAt(Claims)` |
| PermissionChangedEventPayload.accountId 使用 String，与领域模型不一致 | 修改为 `Long accountId`，仅在 Outbox `aggregateId` 写入边界转换为字符串 |

## 修订说明（v4 r3)

| 审查意见 | 修改措施 |
|---------|---------|
| 内部端点 `Authorization` header 默认 required，缺失 header 会被 Spring MVC 提前抛 `MissingRequestHeaderException`，无法按 service token 缺失返回 `SERVICE_AUTH_REQUIRED` | 将 `InternalAuthController` 三个方法的 `@RequestHeader` 全部改为 `@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)`；补充 `ServiceTokenGuard.requireScope(...)` 对 null、空白、非 Bearer、空 token 的统一 `SERVICE_AUTH_REQUIRED` 契约，并要求测试覆盖缺失/格式错误/过期/scope 不足 |
| `bindAccountRoles` 修改 `patientId/staffId/departmentId/profileId/tenant` 时旧 JWT claim 不失效 | 明确 `bindAccountRoles` 对所有进入 JWT claim 的字段变化（`roles/defaultRole/patientId/staffId/departmentId/profileId/tenant`）均递增 `tokenVersion` 并撤销未撤销 refresh token；旧 access token 由过滤器版本校验拒绝，旧 refresh token 由 refresh 版本校验拒绝 |
| 账号绑定字段变化是否影响 `permissionsVersion` 和 `PermissionChangedEvent` 未说明 | 明确本任务权限快照只由 activeRole 与 role-permission 绑定决定；仅身份绑定字段变化时不递增 `permissionsVersion`、不写 `PermissionChangedEvent`，角色集合、默认角色或角色权限绑定变化时才递增 `permissionsVersion` 并写 Outbox |

## 修订说明（v4 r4)

| 审查意见 | 修改措施 |
|---------|---------|
| `application.yml` 的 JWT 和 service token 配置前缀与 common-lib-core 的 `JwtProperties` / `ServiceTokenProperties` 不匹配 | 将配置前缀从 `cloudclinic.security.jwt`、`cloudclinic.security.service-token` 修正为 `cloudclinic.jwt`、`cloudclinic.service-token`；补充环境变量绑定契约，确保 `JWT_SIGNING_SECRET` 和 `SERVICE_TOKEN_SECRET` 能创建对应 Provider |
| auth-service 未设计 common-lib JPA 实体和 Repository 扫描边界 | 在 `AuthServiceApplication` 设计中增加 `@EntityScan({"com.neusoft.cloudclinic.auth.domain", "com.neusoft.cloudclinic.common.domain"})` 与 `@EnableJpaRepositories({"com.neusoft.cloudclinic.auth.repository", "com.neusoft.cloudclinic.common.repository"})`，明确 Outbox/Inbox/审计公共实体和 Repository 可被管理与注入 |
| Flyway schema 创建与 datasource URL 在干净环境存在启动矛盾 | 将 datasource URL 增加 `createDatabaseIfNotExist=true`，Flyway 增加 `create-schemas: true`，并要求 migration 开头执行 `CREATE SCHEMA IF NOT EXISTS his_auth` + `USE his_auth`，保证目标库不存在时仍可首次初始化 |
