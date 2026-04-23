package com.rbac.rbac_api.dto;

import java.util.List;

public record UserResponse(Long id, String username, String email, List<String> roles, List<String> effectivePermissions) {}
