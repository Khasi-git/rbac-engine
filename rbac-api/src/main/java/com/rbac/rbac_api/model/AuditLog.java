package com.rbac.rbac_api.model;

import com.rbac.rbac_api.enums.Event;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Entity
@Table(
        name = "audit_log",
        indexes = {
        @Index(name = "idx_audit_user", columnList = "username"),
        @Index(name = "idx_audit_timestamp", columnList = "timestamp"),
        @Index(name = "idx_audit_event", columnList = "event")
})
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false)
    private String username;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Event event;

    private String resource;

    private String action;

    private String details;

    protected AuditLog() {}

    public AuditLog(String username,
                    Event event,
                    String resource,
                    String action,
                    String details) {
        this.username = username;
        this.event = event;
        this.resource = resource;
        this.action = action;
        this.details = details;
        this.timestamp = LocalDateTime.now();
    }

    public static AuditLog accessGranted(String username, String resource, String action) {
        return new AuditLog(username, Event.ACCESS_GRANTED, resource, action, null);
    }

    public static AuditLog accessDenied(String username, String resource, String action) {
        return new AuditLog(username, Event.ACCESS_DENIED, resource, action, null);
    }

    public static AuditLog roleAssigned(String username, String roleName) {
        return new AuditLog(username, Event.ROLE_ASSIGNED, null, null, "Role: " + roleName);
    }

    public static AuditLog roleRevoked(String username, String roleName) {
        return new AuditLog(username, Event.ROLE_REVOKED, null, null, "Role: " + roleName);
    }
}
