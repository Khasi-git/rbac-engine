package com.rbac.rbac_api.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter
@Entity
@Table(name = "permissions", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"resource", "action"})
})
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String resource;

    @Column(nullable = false)
    private String action;

    public Permission() {}

    public Permission(String resource, String action) {
        this.resource = resource;
        this.action = action;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Permission p)) return false;
        return resource.equals(p.resource) && action.equals(p.action);
    }

    @Override
    public int hashCode() {
        return Objects.hash(resource, action);
    }

    public String getKey() {
        return resource + ":" + action;
    }

    public Boolean matches(String targetResource, String targetAction) {
        Boolean resourceMatch = (Objects.equals(this.resource, targetResource)) || (Objects.equals(this.resource, "*"));
        Boolean actionMatch = (Objects.equals(this.action, targetAction)) || (Objects.equals(this.action, "*"));

        return resourceMatch && actionMatch;
    }
}
