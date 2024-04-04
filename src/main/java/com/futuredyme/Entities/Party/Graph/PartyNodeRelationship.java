package com.futuredyme.Entities.Party.Graph;


import com.futuredyme.Dto.Generic.Types.PartyNodeRelationshipTypeDto;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Closures.Closure;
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
public class PartyNodeRelationship implements Closure<PartyNode, PartyNodeRelationship>, EntityWithType<PartyNodeRelationship, PartyNodeRelationshipType, PartyNodeRelationshipTypeDto> {
    @Id
    @GeneratedValue
    @Column(name = "id")
    private Long id;
    private String name;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "party_relationship_type")
    @NotAudited
    private PartyNodeRelationshipType type;
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "child_id")
    private PartyNode child;
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "parent_id")
    private PartyNode parent;

    @Column(name = "depth", nullable = false)
    private Integer depth = 1;

    @Column(name = "weighting", nullable = false)
    private Float weighting = 1F;

    public PartyNodeRelationship(PartyNode child, PartyNode parent, Integer depth) {
        setChild(child);
        setParent(parent);
        this.depth = depth;
    }

    public PartyNodeRelationship() {
    }

    public PartyNodeRelationship(PartyNode parent, PartyNode child) {
        this.child = child;
        this.parent = parent;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long subjectId) {
        this.id = subjectId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(child, parent);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PartyNodeRelationship that)) return false;
        return Objects.equals(child, that.getChild()) && Objects.equals(parent, that.getParent());
    }

    public String getName() {
        return name;
    }

    public PartyNodeRelationshipType getType() {
        return type;
    }

    public PartyNode getChild() {
        return child;
    }

    public void setChild(PartyNode child) {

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

    public PartyNode getParent() {
        return parent;
    }

    public void setParent(PartyNode parent) {
        this.parent = parent;
    }

    @Override
    public List<PartyNode> getNodes() {
        return null;
    }

    public void setType(PartyNodeRelationshipType type) {
        this.type = type;

    }

    public void setName(String subjectName) {
        this.name = subjectName;
    }

    @Override
    public String toString() {
        return "DirectionalRelationshipInstance{" +
                type +
                ": '" + name + "'" +
                '}';
    }



}

