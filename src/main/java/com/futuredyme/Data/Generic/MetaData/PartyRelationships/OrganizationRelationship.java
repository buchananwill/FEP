package com.futuredyme.Data.Generic.MetaData.PartyRelationships;

import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import com.futuredyme.Data.Generic.Party.Organization;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.List;

@Entity
@Table(name = "organization_relationship")
@Audited
public class OrganizationRelationship implements Closure<Organization, OrganizationRelationship> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "depth", nullable = false)
    private Integer depth;

    @Column(name = "weighting", nullable = false)
    private Float weighting = 1F;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private Organization parent;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private Organization child;

    protected OrganizationRelationship() {
    }

    public OrganizationRelationship(Organization parent, Organization child, Integer depth) {
        this.depth = depth;
        this.parent = parent;
        this.child = child;
    }

    public Organization getChild() {
        return child;
    }

    public void setChild(Organization child) {
        this.child = child;
    }

    public Organization getParent() {
        return parent;
    }

    public void setParent(Organization parent) {
        this.parent = parent;
    }

    @Override
    public List<Organization> getNodes() {
        return List.of(parent, child);
    }

    public Float getWeighting() {
        return weighting;
    }

    public void setWeighting(Float weighting) {
        this.weighting = weighting;
    }

    public Integer getDepth() {
        return depth;
    }

    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}