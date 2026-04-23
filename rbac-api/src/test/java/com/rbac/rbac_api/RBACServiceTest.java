package com.rbac.rbac_api;

import com.rbac.rbac_api.service.RBACService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RBACServiceTest {

    @Autowired
    private RBACService service;

    @Test
    @Order(1)
    void createPermission_savesAndReturns() throws Exception {
        var result = service.createPermission("reports", "view");
        assertEquals("reports", result.getResource());
        assertEquals("view", result.getAction());
    }

    @Test
    @Order(2)
    void createPermission_throwsWhenDuplicate() throws Exception {
        service.createPermission("reports", "export");
        assertThrows(Exception.class, () -> service.createPermission("reports", "export"));
    }

    @Test
    @Order(3)
    void denyByDefault() {
        var result = service.authorize("ghost", "docs", "read");
        assertFalse(result.allowed());
    }

    @Test
    @Order(4)
    void grantViaDirectPermission() throws Exception {
        service.createPermission("docs", "read");
        service.createRole("viewer", "Read only", List.of());
        service.addPermissionToRole("viewer", "docs", "read");
        service.createUser("charlie", "c@test.com");
        service.assignRole("charlie", "viewer");

        var result = service.authorize("charlie", "docs", "read");
        assertTrue(result.allowed());
        assertTrue(result.matchedVia().contains("viewer"));
    }

    @Test
    @Order(5)
    void denyUnmatchedAction() {
        var result = service.authorize("charlie", "docs", "delete");
        assertFalse(result.allowed());
    }

    @Test
    @Order(6)
    void grantViaInheritance() throws Exception {
        service.createPermission("docs", "write");
        service.createRole("editor", "Edit", List.of("viewer"));
        service.addPermissionToRole("editor", "docs", "write");
        service.createUser("bob", "b@test.com");
        service.assignRole("bob", "editor");

        var result = service.authorize("bob", "docs", "read");
        assertTrue(result.allowed());
    }

    @Test
    @Order(7)
    void wildcardAdmin() throws Exception {
        service.createPermission("*", "*");
        service.createRole("admin", "God mode", List.of());
        service.addPermissionToRole("admin", "*", "*");
        service.createUser("alice", "a@test.com");
        service.assignRole("alice", "admin");

        var result = service.authorize("alice", "anything", "whatever");
        assertTrue(result.allowed());
    }
}
