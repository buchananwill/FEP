package com.futuredyme.Generic.MetaData.Types;

import com.futuredyme.Generic.MetaData.Closures.RoleTypeInheritance;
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
    private List<RoleTypeInheritance> roleTypeClosuresAsParent = new ArrayList<>();

    @OneToMany(mappedBy = "roleTypeParent", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RoleTypeInheritance> roleTypeClosuresAsChild = new ArrayList<>();

    @OneToMany(mappedBy = "roleType", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("functionRank ASC")
    private List<RoleTypeFunction> roleTypeFunctions = new ArrayList<>();

    public List<RoleTypeFunction> getRoleFunctions() {
        return roleTypeFunctions;
    }

    public void setRoleFunctions(List<RoleTypeFunction> roleTypeFunctions) {
        this.roleTypeFunctions = roleTypeFunctions;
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

    public List<RoleTypeInheritance> getRoleTypeClosuresAsChild() {
        return roleTypeClosuresAsChild;
    }

    public void setRoleTypeClosuresAsChild(List<RoleTypeInheritance> roleTypeClosuresAsChild) {
        this.roleTypeClosuresAsChild = roleTypeClosuresAsChild;
    }

    public List<RoleTypeInheritance> getRoleTypeClosuresAsParent() {
        return roleTypeClosuresAsParent;
    }

    public void setRoleTypeClosuresAsParent(List<RoleTypeInheritance> roleTypeClosuresAsParent) {
        this.roleTypeClosuresAsParent = roleTypeClosuresAsParent;
    }
}
