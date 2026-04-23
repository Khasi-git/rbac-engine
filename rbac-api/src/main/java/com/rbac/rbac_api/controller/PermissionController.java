package com.rbac.rbac_api.controller;

import com.rbac.rbac_api.dto.CreatePermissionRequest;
import com.rbac.rbac_api.model.Permission;
import com.rbac.rbac_api.repository.PermissionRepository;
import com.rbac.rbac_api.service.RBACService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/permissions")
public class PermissionController {

    private final RBACService rbacService;
    private final PermissionRepository permissionRepository;

    public PermissionController(RBACService rbacService, PermissionRepository permissionRepository) {
        this.rbacService = rbacService;
        this.permissionRepository = permissionRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Permission createPermission(@RequestBody CreatePermissionRequest request) {
        return rbacService.createPermission(request.resource(), request.action());
    }

    @GetMapping
    public List<Permission> getAllPermissions() {
        return permissionRepository.findAll();
    }
}
