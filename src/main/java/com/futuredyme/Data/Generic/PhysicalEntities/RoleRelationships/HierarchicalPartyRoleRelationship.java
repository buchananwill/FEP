package com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships;


import com.futuredyme.Data.Generic.PhysicalEntities.CircularHierarchyException;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServicePartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Due to the use of Hashsets to check for circular hierarchies, entities MUST be persisted to establish their PK, before entering into a relationship.
 */
@Table(name = "hierarchical_party_role_relationship", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"parent_role", "child_role", "hierarchical_party_role_relationship_type", "name"})
})
@Entity
public class HierarchicalPartyRoleRelationship {
    LocalDateTime fromDate;
    LocalDateTime thruDate;
    @Id
    @GeneratedValue
    @Column(name = "id")
    private Integer id;
    private String name;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "hierarchical_party_role_relationship_type")
    private HierarchicalPartyRoleRelationshipType hierarchicalPartyRoleRelationshipType;
    @ManyToOne
    @JoinColumn(name = "parent_role")
    private ProviderPartyRole parentRole;
    @OneToOne
    @JoinColumn(name = "child_role")
    private UserPartyRole childRole;


    /**
     * All non-basic type arguments must be persisted entities to avoid unpredictable hash behaviour.
     */
    public HierarchicalPartyRoleRelationship(@NotNull String name, @NotNull HierarchicalPartyRoleRelationshipType hierarchicalPartyRoleRelationshipType, @NotNull UserPartyRole childRole, @NotNull ProviderPartyRole parentRole) {
        setName(name);
        this.hierarchicalPartyRoleRelationshipType = hierarchicalPartyRoleRelationshipType;
        setParentRole(parentRole);
        if (getAllParents().contains(childRole))
            throw new CircularHierarchyException("Circular relationship detected: child=" + childRole + ", parent=" + parentRole);
        setChildRole(childRole);
        hierarchicalPartyRoleRelationshipType.getRelationshipInstances().add(this);
    }

    public Set<ServicePartyRole> getAllParents() {
        Set<ServicePartyRole> allParents = new HashSet<>();
        if (this.hierarchicalPartyRoleRelationshipType == null) {
            throw new IllegalStateException("Cannot return parents due to missing RelationshipType: " + this);
        }
        ServicePartyRole currentHighestParent = this.parentRole;
        for (HierarchicalPartyRoleRelationship relationshipInstance : hierarchicalPartyRoleRelationshipType.getRelationshipInstances()) {
            if (relationshipInstance.childRole.equals(currentHighestParent)) {
                currentHighestParent = relationshipInstance.parentRole;
                allParents.add(currentHighestParent);
            }

        }
        return allParents;
    }

    public HierarchicalPartyRoleRelationship() {
    }

    public LocalDateTime getFromDate() {
        return fromDate;
    }

    public void setFromDate(LocalDateTime fromDate) {
        this.fromDate = fromDate;
    }

    public LocalDateTime getThruDate() {
        return thruDate;
    }

    public void setThruDate(LocalDateTime thruDate) {
        this.thruDate = thruDate;
    }

    public ServicePartyRole getHighestParent() {

        ServicePartyRole currentHighestParent = this.parentRole;
        for (HierarchicalPartyRoleRelationship relationshipInstance : hierarchicalPartyRoleRelationshipType.getRelationshipInstances()) {
            if (relationshipInstance.childRole.equals(currentHighestParent))
                currentHighestParent = relationshipInstance.parentRole;
        }

        return currentHighestParent;
    }

    public ServicePartyRole getParentRole() {
        return parentRole;
    }

    private void setParentRole(ProviderPartyRole parentRole) {
        this.parentRole = parentRole;
    }

    public ServicePartyRole getChildRole() {
        return this.childRole;
    }

    private void setChildRole(UserPartyRole childRole) {
        if (parentRole == null) throw new IllegalStateException("Must set parent role first. " + this);
        this.childRole = childRole;
    }

    public HierarchicalPartyRoleRelationshipType getHierarchicalPartyRoleRelationshipType() {
        return hierarchicalPartyRoleRelationshipType;
    }

    private HierarchicalPartyRoleRelationship setHierarchicalPartyRoleRelationshipType(HierarchicalPartyRoleRelationshipType hierarchicalPartyRoleRelationshipType) {
        this.hierarchicalPartyRoleRelationshipType = hierarchicalPartyRoleRelationshipType;
        return this;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer subjectId) {
        this.id = subjectId;

    }

    public String getName() {
        return name;
    }

    public void setName(String subjectName) {
        this.name = subjectName;
    }

    @Override
    public int hashCode() {
        if (id != null) return Objects.hash(id);
        else return Objects.hash(name, parentRole, childRole);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (HierarchicalPartyRoleRelationship) obj;
        if (id != null && that.getId() != null)
            return id.equals(that.getId());
        else
            return Objects.equals(this.name, that.getName()) && Objects.equals(this.parentRole, that.getParentRole()) && Objects.equals(this.childRole, that.getChildRole());
    }

    @Override
    public String toString() {
        return "HierarchicalPartyRoleRelationship{" +
                hierarchicalPartyRoleRelationshipType +
                ": '" + name + "' " +
                "parent=" + parentRole + ", " +
                "child=" + childRole +
                '}';
    }

}
