package com.rbac.rbac_api.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    private String email;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    Set<Role> roles = new HashSet<>();

    public User() {}

    public User(String username, String email) {
        this.username = username;
        this.email = email;
    }

    public Set<Permission> getEffectivePermissions() {
        Set<Permission> result = new HashSet<>();

        for (Role role : this.roles) {
            result.addAll(role.getAllPermissions());
        }

        return result;
    }

    public Boolean hasPermission(String resource, String action) {
        return getEffectivePermissions().stream().anyMatch(p -> p.matches(resource, action));
    }

    public void assignRole(Role role) {
        this.roles.add(role);
    }

    public void revokeRole(Role role) {
        this.roles.remove(role);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User u)) return false;
        return Objects.equals(this.username, u.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username);
    }
}