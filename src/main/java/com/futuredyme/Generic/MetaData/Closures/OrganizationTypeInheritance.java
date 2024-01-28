package com.futuredyme.Generic.MetaData.Closures;

import jakarta.persistence.*;

@Entity
@Table(name = "OrganizationTypeInheritance", uniqueConstraints = {
        @UniqueConstraint(name = "uc_organization_type_inheritance_single_parent", columnNames = {"child_organization_type_id", "depth"}),
        @UniqueConstraint(name = "uc_organization_type_inheritance_parent_child", columnNames = {"parent_organization_type_id", "child_organization_type_id"})
})
public class OrganizationTypeInheritance {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "parent_organization_type_id", nullable = false)
    private OrganizationTypeInheritance parentOrganizationTypeInheritance;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "child_organization_type_id", nullable = false)
    private OrganizationTypeInheritance childOrganizationTypeInheritance;

    @Column(name = "depth", nullable = false)
    private Integer depth;

    public Integer getDepth() {
        return depth;
    }

    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    public OrganizationTypeInheritance getChildOrganizationType() {
        return childOrganizationTypeInheritance;
    }

    public void setChildOrganizationType(OrganizationTypeInheritance childOrganizationTypeInheritance) {
        this.childOrganizationTypeInheritance = childOrganizationTypeInheritance;
    }

    public OrganizationTypeInheritance getParentOrganizationType() {
        return parentOrganizationTypeInheritance;
    }

    public void setParentOrganizationType(OrganizationTypeInheritance parentOrganizationTypeInheritance) {
        this.parentOrganizationTypeInheritance = parentOrganizationTypeInheritance;
    }

    public Long getId() {
        return id;
    }
}
