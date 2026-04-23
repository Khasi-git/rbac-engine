package com.rbac.rbac_api;

import com.rbac.rbac_api.model.Permission;
import com.rbac.rbac_api.model.Role;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RoleTest {

    @Test
    void permissionInheritance() {
        Role viewer = new Role("viewer", "Read only");
        viewer.addPermission(new Permission("docs", "read"));

        Role editor = new Role("editor", "Edit stuff");
        editor.addPermission(new Permission("docs", "write"));
        editor.addParent(viewer);

        assertEquals(2, editor.getAllPermissions().size());
        assertEquals(1, editor.getDirectPermissions().size());
        assertEquals(1, editor.getInheritedPermissions().size());
    }

    @Test
    void cycleDetection() {
        Role a = new Role("a", "");
        Role b = new Role("b", "");
        a.addParent(b);
        b.addParent(a);
        a.getAllPermissions();
    }
}
