package com.futuredyme.Generic.MetaData.Relationships;


import com.futuredyme.Generic.MetaData.Types.HierarchicalPartyRoleRelationshipType;
import com.futuredyme.Generic.PhysicalEntities.CircularHierarchyException;
import com.futuredyme.Generic.Data.Party.Party;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Due to the use of Hashsets to check for circular hierarchies, entities MUST be persisted to establish their PK, before entering into a relationship.
 */
@Table(name = "hierarchical_party_relationship", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"parent_party_role", "child_party_role", "hierarchical_party_role_relationship_type"})
})
@Entity
public class HierarchicalPartyRoleRelationship {
    LocalDateTime fromDate;
    LocalDateTime thruDate;
    @Id
    @GeneratedValue
    @Column(name = "id")
    private Long id;
    private String name;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    @JoinColumn(name = "hierarchical_party_relationship_type")
    private HierarchicalPartyRoleRelationshipType hierarchicalPartyRoleRelationshipType;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_party")
    private Party parentParty;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "child_party")
    private Party childParty;


    /**
     * All non-basic type arguments must be persisted entities to avoid unpredictable hash behaviour.
     */
    public HierarchicalPartyRoleRelationship(@NotNull String name, @NotNull HierarchicalPartyRoleRelationshipType hierarchicalPartyRoleRelationshipType, Party childParty, Party parentParty) {
        setName(name);
        this.hierarchicalPartyRoleRelationshipType = hierarchicalPartyRoleRelationshipType;
        setParentParty(parentParty);
        if (getAllParents().contains(childParty))
            throw new CircularHierarchyException("Circular relationship detected: child=" + childParty + ", parent=" + parentParty);
        setChildParty(childParty);
        hierarchicalPartyRoleRelationshipType.getRelationshipInstances().add(this);
    }

    public Set<Party> getAllParents() {
        Set<Party> allParents = new HashSet<>();
        if (this.hierarchicalPartyRoleRelationshipType == null) {
            throw new IllegalStateException("Cannot return parents due to missing RelationshipType: " + this);
        }
        Party currentHighestParent = this.parentParty;
        for (HierarchicalPartyRoleRelationship relationshipInstance : hierarchicalPartyRoleRelationshipType.getRelationshipInstances()) {
            if (relationshipInstance.childParty.equals(currentHighestParent)) {
                currentHighestParent = relationshipInstance.parentParty;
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

    public Party getHighestParent() {

        Party currentHighestParent = this.parentParty;
        for (HierarchicalPartyRoleRelationship relationshipInstance : hierarchicalPartyRoleRelationshipType.getRelationshipInstances()) {
            if (relationshipInstance.childParty.equals(currentHighestParent))
                currentHighestParent = relationshipInstance.parentParty;
        }

        return currentHighestParent;
    }

    public Party getParentParty() {
        return parentParty;
    }

    private void setParentParty(Party parentParty) {
        this.parentParty = parentParty;
    }

    public Party getChildParty() {
        return this.childParty;
    }

    private void setChildParty(Party childParty) {
        if (parentParty == null) throw new IllegalStateException("Must set parent party first. " + this);
        this.childParty = childParty;
    }

    public HierarchicalPartyRoleRelationshipType getHierarchicalPartyRelationshipType() {
        return hierarchicalPartyRoleRelationshipType;
    }

    private HierarchicalPartyRoleRelationship setHierarchicalPartyRelationshipType(HierarchicalPartyRoleRelationshipType hierarchicalPartyRoleRelationshipType) {
        this.hierarchicalPartyRoleRelationshipType = hierarchicalPartyRoleRelationshipType;
        return this;
    }

    public Long getId() {
        return id;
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
        else return Objects.hash(name, parentParty, childParty);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (HierarchicalPartyRoleRelationship) obj;
        if (id != null && that.getId() != null)
            return id.equals(that.getId());
        else
            return Objects.equals(this.name, that.getName()) && Objects.equals(this.parentParty, that.getParentParty()) && Objects.equals(this.childParty, that.getChildParty());
    }

    @Override
    public String toString() {
        return "HierarchicalPartyRelationship{" +
                hierarchicalPartyRoleRelationshipType +
                ": '" + name + "' " +
                "parent=" + parentParty + ", " +
                "child=" + childParty +
                '}';
    }

}
