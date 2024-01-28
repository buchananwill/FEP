package com.futuredyme.Generic.MetaData.Closures;

import com.futuredyme.Generic.MetaData.Types.RoleType;
import jakarta.persistence.*;

@Entity
@Table(name = "role_type_closure", uniqueConstraints = {
        @UniqueConstraint(name = "uc_role_type_parent_child", columnNames = {"role_type_parent_id", "role_type_child_id"}),
        @UniqueConstraint(name = "uc_role_type_single_parent_inheritance", columnNames = {"role_type_child_id", "depth"})
})
public class RoleTypeInheritance {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "role_type_parent_id", nullable = false)
    private RoleType roleTypeParent;
    @ManyToOne(optional = false)
    @JoinColumn(name = "role_type_child_id", nullable = false)
    private RoleType roleTypeChild;
    @Column(name = "depth", nullable = false)
    private Integer depth;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getDepth() {
        return depth;
    }

    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    public RoleType getRoleTypeChild() {
        return roleTypeChild;
    }

    public void setRoleTypeChild(RoleType roleTypeChild) {
        this.roleTypeChild = roleTypeChild;
    }

    public RoleType getRoleTypeParent() {
        return roleTypeParent;
    }

    public void setRoleTypeParent(RoleType roleTypeParent) {
        this.roleTypeParent = roleTypeParent;
    }
}