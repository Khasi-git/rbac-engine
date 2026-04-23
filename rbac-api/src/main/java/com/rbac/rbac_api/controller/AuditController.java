package com.rbac.rbac_api.controller;

import com.rbac.rbac_api.model.AuditLog;
import com.rbac.rbac_api.repository.AuditLogRepository;
import com.rbac.rbac_api.service.RBACService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class AuditController {
    private final RBACService rbacService;

    public AuditController(RBACService rbacService) {
        this.rbacService = rbacService;
    }

    @GetMapping
    public List<AuditLog> getRecentAuditLog() {
        return rbacService.getRecentAuditlogs();
    }

    @GetMapping("/{username}")
    public List<AuditLog> getAuditLogs(@PathVariable String username) {
        return rbacService.getUserAuditLog(username);
    }
}
