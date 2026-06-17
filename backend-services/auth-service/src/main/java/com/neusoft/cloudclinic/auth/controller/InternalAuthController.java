package com.neusoft.cloudclinic.auth.controller;

import com.neusoft.cloudclinic.auth.application.AuthApplicationService;
import com.neusoft.cloudclinic.auth.application.ServiceTokenGuard;
import com.neusoft.cloudclinic.auth.dto.BindAccountRolesRequest;
import com.neusoft.cloudclinic.auth.dto.DisableAccountRequest;
import com.neusoft.cloudclinic.auth.dto.PermissionMutationResponse;
import com.neusoft.cloudclinic.auth.dto.ReplaceRolePermissionsRequest;
import com.neusoft.cloudclinic.common.api.Result;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/internal/auth")
public class InternalAuthController {

    private final ServiceTokenGuard serviceTokenGuard;
    private final AuthApplicationService authApplicationService;

    public InternalAuthController(ServiceTokenGuard serviceTokenGuard,
            AuthApplicationService authApplicationService) {
        this.serviceTokenGuard = serviceTokenGuard;
        this.authApplicationService = authApplicationService;
    }

    @PutMapping("/accounts/{accountId}/roles")
    public Result<PermissionMutationResponse> bindAccountRoles(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long accountId,
            @RequestBody @Valid BindAccountRolesRequest request) {
        serviceTokenGuard.requireScope(authorization, "auth.account.bind");
        return Result.success(authApplicationService.bindAccountRoles(accountId, request, "bind account roles"));
    }

    @PostMapping("/accounts/{accountId}/disable")
    public Result<PermissionMutationResponse> disableAccount(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long accountId,
            @RequestBody @Valid DisableAccountRequest request) {
        serviceTokenGuard.requireScope(authorization, "auth.account.disable");
        return Result.success(authApplicationService.disableAccount(accountId, request));
    }

    @PutMapping("/roles/{roleCode}/permissions")
    public Result<PermissionMutationResponse> replaceRolePermissions(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable String roleCode,
            @RequestBody @Valid ReplaceRolePermissionsRequest request) {
        serviceTokenGuard.requireScope(authorization, "auth.permission.bind");
        return Result.success(authApplicationService.replaceRolePermissions(roleCode, request));
    }
}
