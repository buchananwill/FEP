package com.futuredyme.Data.Generic.MetaData.PartyRelationships;


import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import com.futuredyme.Data.Generic.Party.Party;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.util.List;
import java.util.Objects;

@Table(name = "party_relationship", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"child_id", "parent_id", "party_relationship_type", "name"})
})
@Entity
@Audited
public class PartyRelationship implements Closure<Party, PartyRelationship> {
    @Id
    @GeneratedValue
    @Column(name = "id")
    private Long id;
    private String name;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    @JoinColumn(name = "party_relationship_type")
    @NotAudited
    private PartyRelationshipType partyRelationshipType;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "child_id")
    private Party child;
    @Enumerated(EnumType.STRING)
    @Column(name = "child_permits", nullable = false)
    private PermitsPersonAndOrganization childPermits = PermitsPersonAndOrganization.ALL;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Party parent;

    @Column(name = "depth", nullable = false)
    private Integer depth = 1;

    @Enumerated(EnumType.STRING)
    @Column(name = "parent_permits", nullable = false)
    private PermitsPersonAndOrganization parentPermits = PermitsPersonAndOrganization.ALL;

    @Column(name = "weighting", nullable = false)
    private Float weighting = 1F;

    public PartyRelationship(Party child, Party parent, Integer depth) {
        setChild(child);
        setParent(parent);
        this.depth = depth;
    }

    private void validateType(Party party, PermitsPersonAndOrganization permittedTypes) {
        String partyType = party.getPartyType();
        if (!permittedTypes.equals(PermitsPersonAndOrganization.ALL)) {
            if (!permittedTypes.toString().contains(partyType.toUpperCase()))
                throw new IllegalArgumentException(String.format("Type of Party %s not permitted on this side of the relationship", partyType));
        }
        ;
    }

    public PartyRelationship(String name) {
        this.name = name;

    }

    public PartyRelationship() {
    }

    public PermitsPersonAndOrganization getParentPermits() {
        return parentPermits;
    }

    public void setParentPermits(PermitsPersonAndOrganization parentPermits) {
        this.parentPermits = parentPermits;
    }

    public PermitsPersonAndOrganization getChildPermits() {
        return childPermits;
    }

    public void setChildPermits(PermitsPersonAndOrganization childPermits) {
        this.childPermits = childPermits;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long subjectId) {
        this.id = subjectId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, partyRelationshipType, child, parent);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PartyRelationship that)) return false;
        return Objects.equals(name, that.getName()) && Objects.equals(partyRelationshipType, that.getPartyRelationshipType()) && Objects.equals(child, that.getChild()) && Objects.equals(parent, that.getParent());
    }

    public String getName() {
        return name;
    }

    public PartyRelationshipType getPartyRelationshipType() {
        return partyRelationshipType;
    }

    public Party getChild() {
        return child;
    }

    public void setChild(Party child) {
        validateType(child, this.childPermits);
        this.child = child;
    }

    @Override
    public Integer getDepth() {
        return depth;
    }

    @Override
    public Float getWeighting() {
        return weighting;
    }

    public void setWeighting(Float weighting) {
        this.weighting = weighting;
    }

    @Override
    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    public Party getParent() {
        return parent;
    }

    public void setParent(Party parent) {
        validateType(parent, this.parentPermits);
        this.parent = parent;
    }

    @Override
    public List<Party> getNodes() {
        return null;
    }

    public PartyRelationship setPartyRelationshipType(PartyRelationshipType partyRelationshipType) {
        this.partyRelationshipType = partyRelationshipType;
        return this;

    }

    public void setName(String subjectName) {
        this.name = subjectName;
    }

    @Override
    public String toString() {
        return "DirectionalRelationshipInstance{" +
                partyRelationshipType +
                ": '" + name + "'" +
                '}';
    }

}

