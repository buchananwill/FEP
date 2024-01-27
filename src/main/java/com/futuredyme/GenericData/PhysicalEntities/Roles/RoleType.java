package com.futuredyme.GenericData.PhysicalEntities.Roles;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
public class RoleType {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", unique = true)
    private String name;

    @OneToMany(mappedBy = "roleTypeParent", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RoleTypeClosure> roleTypeClosuresAsParent = new ArrayList<>();

    @OneToMany(mappedBy = "roleTypeParent", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RoleTypeClosure> roleTypeClosuresAsChild = new ArrayList<>();

    @OneToMany(mappedBy = "roleType", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("functionRank ASC")
    private List<RoleFunction> roleFunctions = new ArrayList<>();

    public List<RoleFunction> getRoleFunctions() {
        return roleFunctions;
    }

    public void setRoleFunctions(List<RoleFunction> roleFunctions) {
        this.roleFunctions = roleFunctions;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public List<RoleTypeClosure> getRoleTypeClosuresAsChild() {
        return roleTypeClosuresAsChild;
    }

    public void setRoleTypeClosuresAsChild(List<RoleTypeClosure> roleTypeClosuresAsChild) {
        this.roleTypeClosuresAsChild = roleTypeClosuresAsChild;
    }

    public List<RoleTypeClosure> getRoleTypeClosuresAsParent() {
        return roleTypeClosuresAsParent;
    }

    public void setRoleTypeClosuresAsParent(List<RoleTypeClosure> roleTypeClosuresAsParent) {
        this.roleTypeClosuresAsParent = roleTypeClosuresAsParent;
    }
}
