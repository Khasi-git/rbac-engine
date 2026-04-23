package com.rbac.rbac_api.dto;

public record AuthorizeRequest(String username, String resource, String action) {}
