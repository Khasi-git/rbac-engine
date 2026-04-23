package com.rbac.rbac_api.dto;

import java.util.List;

public record AuthorizeResponse(boolean allowed, String username, String resource, String action, List<String> matchedVia, String reason) {}
