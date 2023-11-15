package com.futuredyme.Data.Generic.PhysicalEntities.PartyRelationships;


import com.futuredyme.Data.Generic.PhysicalEntities.CircularHierarchyException;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Due to the use of Hashsets to check for circular hierarchies, entities MUST be persisted to establish their PK, before entering into a relationship.
 */
@Table(uniqueConstraints={
        @UniqueConstraint(columnNames = {"parent_party", "child_party", "hierarchical_party_relationship_type", "name"})
})
@Entity
public class HierarchicalPartyRelationship {
    LocalDateTime fromDate;
    LocalDateTime thruDate;
    @Id
    @GeneratedValue
    @Column(name = "id")
    private Long hierarchicalPartyRelationshipId;
    private String name;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    @JoinColumn(name = "hierarchical_party_relationship_type")
    private HierarchicalPartyRelationshipType hierarchicalPartyRelationshipType;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_party")
    private Party parentParty;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "child_party")
    private Party childParty;


    /**
     * All non-basic type arguments must be persisted entities to avoid unpredictable hash behaviour.
     */
    public HierarchicalPartyRelationship(@NotNull String name, @NotNull HierarchicalPartyRelationshipType hierarchicalPartyRelationshipType, Party childParty, Party parentParty) {
        setName(name);
        this.hierarchicalPartyRelationshipType = hierarchicalPartyRelationshipType;
        setParentParty(parentParty);
        if (getAllParents().contains(childParty))
            throw new CircularHierarchyException("Circular relationship detected: child=" + childParty + ", parent=" + parentParty);
        setChildParty(childParty);
        hierarchicalPartyRelationshipType.getRelationshipInstances().add(this);
    }

    public Set<Party> getAllParents() {
        Set<Party> allParents = new HashSet<>();
        if (this.hierarchicalPartyRelationshipType == null) {
            throw new IllegalStateException("Cannot return parents due to missing RelationshipType: " + this);
        }
        Party currentHighestParent = this.parentParty;
        for (HierarchicalPartyRelationship relationshipInstance : hierarchicalPartyRelationshipType.getRelationshipInstances()) {
            if (relationshipInstance.childParty.equals(currentHighestParent)) {
                currentHighestParent = relationshipInstance.parentParty;
                allParents.add(currentHighestParent);
            }

        }
        return allParents;
    }

    public HierarchicalPartyRelationship() {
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
        for (HierarchicalPartyRelationship relationshipInstance : hierarchicalPartyRelationshipType.getRelationshipInstances()) {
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

    public HierarchicalPartyRelationshipType getHierarchicalPartyRelationshipType() {
        return hierarchicalPartyRelationshipType;
    }

    private HierarchicalPartyRelationship setHierarchicalPartyRelationshipType(HierarchicalPartyRelationshipType hierarchicalPartyRelationshipType) {
        this.hierarchicalPartyRelationshipType = hierarchicalPartyRelationshipType;
        return this;
    }

    public Long getHierarchicalPartyRelationshipId() {
        return hierarchicalPartyRelationshipId;
    }

    public void setHierarchicalPartyRelationshipId(Long subjectId) {
        this.hierarchicalPartyRelationshipId = subjectId;

    }

    public String getName() {
        return name;
    }

    public void setName(String subjectName) {
        this.name = subjectName;
    }

    @Override
    public int hashCode() {
        if (hierarchicalPartyRelationshipId != null) return Objects.hash(hierarchicalPartyRelationshipId);
        else return Objects.hash(name, parentParty, childParty);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (HierarchicalPartyRelationship) obj;
        if (hierarchicalPartyRelationshipId != null && that.getHierarchicalPartyRelationshipId() != null)
            return hierarchicalPartyRelationshipId.equals(that.getHierarchicalPartyRelationshipId());
        else
            return Objects.equals(this.name, that.getName()) && Objects.equals(this.parentParty, that.getParentParty()) && Objects.equals(this.childParty, that.getChildParty());
    }

    @Override
    public String toString() {
        return "HierarchicalPartyRelationship{" +
                hierarchicalPartyRelationshipType +
                ": '" + name + "' " +
                "parent=" + parentParty + ", " +
                "child=" + childParty +
                '}';
    }

}
