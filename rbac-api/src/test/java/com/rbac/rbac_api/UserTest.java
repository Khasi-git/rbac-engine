package com.rbac.rbac_api;

import com.rbac.rbac_api.model.Permission;
import com.rbac.rbac_api.model.Role;
import com.rbac.rbac_api.model.User;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    @Test
    void userTests() {
        Role viewer = new Role("viewer", "Read only");
        viewer.addPermission(new Permission("docs", "read"));

        Role editor = new Role("editor", "Edit stuff");
        editor.addPermission(new Permission("docs", "write"));
        editor.addParent(viewer);

        User bob = new User("bob", "bob@test.com");
        bob.assignRole(editor);

        assertTrue(bob.hasPermission("docs", "read"));    // inherited
        assertTrue(bob.hasPermission("docs", "write"));   // direct
        assertFalse(bob.hasPermission("docs", "delete")); // denied
        assertEquals(2, bob.getEffectivePermissions().size());
    }
}
