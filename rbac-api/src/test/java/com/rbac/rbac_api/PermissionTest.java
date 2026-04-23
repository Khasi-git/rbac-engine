package com.rbac.rbac_api;

import com.rbac.rbac_api.model.Permission;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PermissionTest {

    @Test
    void matchesExactResourceAndAction() {
        Permission p = new Permission("documents", "read");
        assertTrue(p.matches("documents", "read"));
        assertFalse(p.matches("documents", "delete"));
        assertFalse(p.matches("users", "read"));
    }

    @Test
    void wildcardMatchesEverything() {
        Permission admin = new Permission("*", "*");
        assertTrue(admin.matches("documents", "read"));
        assertTrue(admin.matches("anything", "whatever"));
    }

    @Test
    void keyFormat() {
        Permission p = new Permission("users", "delete");
        assertEquals("users:delete", p.getKey());
    }

    @Test
    void equalsByResourceAndAction() {
        Permission a = new Permission("documents", "read");
        Permission b = new Permission("documents", "read");
        Permission c = new Permission("documents", "delete");

        assertEquals(a, b);
        assertNotEquals(a, c);
        assertEquals(a.hashCode(), b.hashCode());
    }
}