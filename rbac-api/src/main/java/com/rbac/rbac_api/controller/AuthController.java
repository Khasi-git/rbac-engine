package com.rbac.rbac_api.controller;

import com.rbac.rbac_api.dto.AuthorizeRequest;
import com.rbac.rbac_api.dto.AuthorizeResponse;
import com.rbac.rbac_api.service.RBACService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/authorize")
public class AuthController {
    private final RBACService rbacService;

    public AuthController(RBACService rbacService) {
        this.rbacService = rbacService;
    }

    @PostMapping
    public AuthorizeResponse authorize(@RequestBody AuthorizeRequest authorizeRequest) {
        return rbacService.authorize(authorizeRequest.username(), authorizeRequest.resource(), authorizeRequest.action());
    }
}
