package com.rbac.rbac_api.service;

import com.rbac.rbac_api.dto.AuthorizeRequest;
import com.rbac.rbac_api.dto.AuthorizeResponse;
import com.rbac.rbac_api.dto.RoleResponse;
import com.rbac.rbac_api.dto.UserResponse;
import com.rbac.rbac_api.enums.Event;
import com.rbac.rbac_api.model.AuditLog;
import com.rbac.rbac_api.model.Permission;
import com.rbac.rbac_api.model.Role;
import com.rbac.rbac_api.model.User;
import com.rbac.rbac_api.exception.DuplicateResourceException;
import com.rbac.rbac_api.exception.ResourceNotFoundException;
import com.rbac.rbac_api.repository.AuditLogRepository;
import com.rbac.rbac_api.repository.PermissionRepository;
import com.rbac.rbac_api.repository.RoleRepository;
import com.rbac.rbac_api.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.*;


@Service
public class RBACService {
    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;

    public RBACService(PermissionRepository permissionRepository,
                       RoleRepository roleRepository,
                       UserRepository userRepository,
                       AuditLogRepository auditLogRepository) {
        this.permissionRepository = permissionRepository;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.auditLogRepository = auditLogRepository;
    }

    public Permission createPermission(String resource, String action) {
        if (permissionRepository.existsByResourceAndAction(resource, action))
            throw new DuplicateResourceException("Permission already exists: " + resource + ":" + action);

        Permission permission = permissionRepository.save(new Permission(resource, action));
        auditLogRepository.save(new AuditLog("system", Event.PERMISSION_CREATED, resource, action, null));
        return permission;
    }

    public Role createRole(String name, String description, List<String> parentNames) {
        if (roleRepository.existsByName(name))
            throw new DuplicateResourceException("Role already exists: " + name);

        Set<Role> parents = new HashSet<>();
        for (String parentName : parentNames) {
            Role parent = roleRepository.findByName(parentName)
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + parentName));
            parents.add(parent);
        }

        Role role = new Role(name, description);
        parents.forEach(role::addParent);
        Role saved = roleRepository.save(role);
        auditLogRepository.save(new AuditLog("system", Event.ROLE_CREATED, null, null, "Role: " + name));
        return saved;
    }

    public Role addPermissionToRole(String roleName, String resource, String action) {
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));
        Permission permission = permissionRepository.findByResourceAndAction(resource, action)
                .orElseGet(() -> permissionRepository.save(new Permission(resource, action)));

        role.addPermission(permission);
        return roleRepository.save(role);
    }

    public User createUser(String username, String email) {
        if (userRepository.existsByUsername(username))
            throw new DuplicateResourceException("User already exists: " + username);

        User saved = userRepository.save(new User(username, email));
        auditLogRepository.save(new AuditLog(username, Event.USER_CREATED, null, null, null));
        return saved;
    }

    public void assignRole(String username, String roleName) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));

        user.assignRole(role);
        userRepository.save(user);
        auditLogRepository.save(AuditLog.roleAssigned(username, roleName));
    }

    public void revokeRole(String username, String roleName) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));

        user.revokeRole(role);
        userRepository.save(user);
        auditLogRepository.save(AuditLog.roleRevoked(username, roleName));
    }

    public AuthorizeResponse authorize(String username, String resource, String action) {

        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            auditLogRepository.save(AuditLog.accessDenied(username, resource, action));
            return new AuthorizeResponse(false, username, resource, action, List.of(), "User not found");
        }
        User user = userOpt.get();

        Set<Permission> effectivePermissions = user.getEffectivePermissions();
        boolean allowed = effectivePermissions.stream().anyMatch(p -> p.matches(resource, action));

        List<String> matchedVia = user.getRoles().stream()
                .filter(role -> role.getAllPermissions().stream()
                        .anyMatch(p -> p.matches(resource, action)))
                .map(Role::getName)
                .toList();

        String reason;
        if (allowed) {
            reason = "Granted via roles: " + matchedVia.toString();
            auditLogRepository.save(AuditLog.accessGranted(username, resource, action));
        } else {
            reason = "No matching permission. Deny-by-default.";
            auditLogRepository.save(AuditLog.accessDenied(username, resource, action));
        }

        return new AuthorizeResponse(allowed, username, resource, action, matchedVia, reason);
    }

    public UserResponse getUserDetails(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .toList();

        List<String> effectivePermissions = user.getEffectivePermissions().stream()
                .map(Permission::getKey)
                .toList();

        return new UserResponse(user.getId(), username, user.getEmail(), roles, effectivePermissions);
    }

    public RoleResponse getRoleDetails(String roleName) {
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));

        List<String> directPermissions = role.getDirectPermissions().stream()
                .map(Permission::getKey)
                .toList();

        List<String> inheritedPermissions = role.getInheritedPermissions().stream()
                .map(Permission::getKey)
                .toList();

        List<String> parents = role.getParents().stream()
                .map(Role::getName)
                .toList();

        return new RoleResponse(role.getId(), roleName, role.getDescription(), directPermissions, inheritedPermissions, parents);
    }

    public List<AuditLog> getRecentAuditlogs() {
        return auditLogRepository.findTop50ByOrderByTimestampDesc();
    }

    public List<AuditLog> getUserAuditLog(String username) {
        return auditLogRepository.findByUsernameOrderByTimestampDesc(username);
    }
}
