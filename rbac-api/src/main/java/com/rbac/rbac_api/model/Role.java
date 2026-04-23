package com.rbac.rbac_api.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "roles")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = true)
    private String description;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "role_permissions",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    private Set<Permission> permissions = new HashSet<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "role_parents",
            joinColumns = @JoinColumn(name = "child_role_id"),
            inverseJoinColumns = @JoinColumn(name = "parent_role_id")
    )
    private Set<Role> parents = new HashSet<>();

    public Role(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public Role() {}

    public Set<Permission> getAllPermissions() {
        return getAllPermissions(new HashSet<>());
    }

    private Set<Permission> getAllPermissions(Set<String> visited) {
        //cycle detected
        if(visited.contains(this.name))
            return Collections.emptySet();

        visited.add(this.name);
        Set<Permission> result = new HashSet<>(this.permissions);

        for(Role parent: this.parents) {
            result.addAll(parent.getAllPermissions(visited));
        }

        return result;
    }

    public Set<Permission> getDirectPermissions() {
        return Collections.unmodifiableSet(this.permissions);
    }

    public Set<Permission> getInheritedPermissions() {
        Set<Permission> allPermissions = getAllPermissions();
        Set<Permission> directPermissions = getDirectPermissions();

        for(Permission permission : directPermissions) {
            allPermissions.remove(permission);
        }

        return allPermissions;
    }

    public void addPermission(Permission permission) {
        this.permissions.add(permission);
    }

    public void removePermission(Permission permission) {
        this.permissions.remove(permission);
    }

    public void addParent(Role parent) {
        this.parents.add(parent);
    }

    public void removeParent(Role parent) {
        this.parents.remove(parent);
    }

    @Override
    public boolean equals(Object o) {
        if(this == o) return true;
        if(!(o instanceof Role r)) return false;
        return Objects.equals(this.name, r.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return "Role{" + name + "}";
    }
}
