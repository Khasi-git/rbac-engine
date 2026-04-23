package com.rbac.rbac_api.dto;

import java.util.List;

public record CreateRoleRequest(String name, String description, List<String> parentRoleNames) {}
