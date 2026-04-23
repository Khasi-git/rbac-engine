package com.rbac.rbac_api.config;

import com.rbac.rbac_api.service.RBACService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataSeeder {
    private final RBACService rbacService;

    public DataSeeder(RBACService rbacService) {
        this.rbacService = rbacService;
    }

    @Bean
    public CommandLineRunner seed() {
        return args -> {
            // permissions
            rbacService.createPermission("documents", "read");
            rbacService.createPermission("documents", "create");
            rbacService.createPermission("documents", "update");
            rbacService.createPermission("documents", "delete");
            rbacService.createPermission("dashboard", "read");
            rbacService.createPermission("comments", "create");
            rbacService.createPermission("comments", "delete");
            rbacService.createPermission("users", "read");
            rbacService.createPermission("*", "*");

            // roles
            rbacService.createRole("viewer", "Read only", List.of());
            rbacService.addPermissionToRole("viewer", "documents", "read");
            rbacService.addPermissionToRole("viewer", "dashboard", "read");

            rbacService.createRole("editor", "Edit content", List.of("viewer"));
            rbacService.addPermissionToRole("editor", "documents", "create");
            rbacService.addPermissionToRole("editor", "documents", "update");
            rbacService.addPermissionToRole("editor", "comments", "create");

            rbacService.createRole("moderator", "Moderate content", List.of("editor"));
            rbacService.addPermissionToRole("moderator", "documents", "delete");
            rbacService.addPermissionToRole("moderator", "comments", "delete");
            rbacService.addPermissionToRole("moderator", "users", "read");

            rbacService.createRole("admin", "Full access", List.of());
            rbacService.addPermissionToRole("admin", "*", "*");

            // users
            rbacService.createUser("alice", "alice@test.com");
            rbacService.assignRole("alice", "admin");

            rbacService.createUser("bob", "bob@test.com");
            rbacService.assignRole("bob", "editor");

            rbacService.createUser("charlie", "charlie@test.com");
            rbacService.assignRole("charlie", "viewer");

            rbacService.createUser("diana", "diana@test.com");
            rbacService.assignRole("diana", "moderator");
        };
    }
}
