package com.rbac.rbac_api;

import com.rbac.rbac_api.enums.Event;
import com.rbac.rbac_api.model.AuditLog;
import org.junit.jupiter.api.Test;

public class AuditLogTest {
    @Test
    void AuditLog_Access_Denied_Tests () {
        AuditLog log = AuditLog.accessDenied("charlie", "settings", "delete");
        assert log.getEvent() == Event.ACCESS_DENIED;
        assert log.getUsername().equals("charlie");
        assert log.getTimestamp() != null;
        assert log.getResource().equals("settings");
    }
}
