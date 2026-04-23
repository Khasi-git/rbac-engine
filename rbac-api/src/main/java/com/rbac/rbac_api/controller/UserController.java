package com.rbac.rbac_api.controller;

import com.rbac.rbac_api.dto.CreateRoleRequest;
import com.rbac.rbac_api.dto.CreateUserRequest;
import com.rbac.rbac_api.dto.UserResponse;
import com.rbac.rbac_api.model.User;
import com.rbac.rbac_api.repository.UserRepository;
import com.rbac.rbac_api.service.RBACService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final RBACService rbacService;
    private final UserRepository userRepository;

    public UserController(RBACService rbacService, UserRepository userRepository) {
        this.rbacService = rbacService;
        this.userRepository = userRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User createUser(@RequestBody CreateUserRequest request) {
        return rbacService.createUser(request.username(), request.email());
    }

    @GetMapping("/{username}")
    public UserResponse getUserDetails(@PathVariable String username) {
        return rbacService.getUserDetails(username);
    }

    @PostMapping("/{username}/roles/{roleName}")
    @ResponseStatus(HttpStatus.OK)
    public void assignRole(@PathVariable String username, @PathVariable String roleName) {
        rbacService.assignRole(username, roleName);
    }

    @DeleteMapping("/{username}/roles/{roleName}")
    @ResponseStatus(HttpStatus.OK)
    public void revokeRole(@PathVariable String username, @PathVariable String roleName) {
        rbacService.revokeRole(username, roleName);
    }
}
