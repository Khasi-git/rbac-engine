package com.rbac.rbac_api.controller;

import com.rbac.rbac_api.dto.CreatePermissionRequest;
import com.rbac.rbac_api.dto.CreateRoleRequest;
import com.rbac.rbac_api.dto.RoleResponse;
import com.rbac.rbac_api.model.Role;
import com.rbac.rbac_api.repository.RoleRepository;
import com.rbac.rbac_api.service.RBACService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class RoleController {
    private final RBACService rbacService;
    private final RoleRepository roleRepository;

    public RoleController(RBACService rbacService, RoleRepository roleRepository) {
        this.rbacService = rbacService;
        this.roleRepository = roleRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Role createRole(@RequestBody CreateRoleRequest request) {
        return rbacService.createRole(request.name(), request.description(), request.parentRoleNames());
    }

    @GetMapping
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @GetMapping("/{name}")
    public RoleResponse getRoleDetails(@PathVariable String name) {
        return rbacService.getRoleDetails(name);
    }

    @PostMapping("/{name}/permissions")
    public Role addPermissionToRole(@PathVariable String name,
                                    @RequestBody CreatePermissionRequest request) {
        return rbacService.addPermissionToRole(name, request.resource(), request.action());
    }
}
