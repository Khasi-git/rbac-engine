package com.rbac.rbac_api.dto;

import java.util.List;

public record RoleResponse(Long id, String name, String description, List<String> directPermissions, List<String> inheritedPermissions, List<String> parentRoles) {}
