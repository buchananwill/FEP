package com.futuredyme.Data.Generic.MetaData.Types;

import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import com.futuredyme.Data.Generic.Party.OrganizationType;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "organization_type_closure")
public class OrganizationTypeClosure implements Closure<OrganizationType, OrganizationTypeClosure> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "organization_type_id", nullable = false)
    private OrganizationType parent;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "child_id")
    private OrganizationType child;

    @Column(name = "depth", nullable = false)
    private Integer depth;
    @Column(name = "weighting", nullable = false)
    private Float weighting = 1F;

    public OrganizationTypeClosure(OrganizationType parent, OrganizationType child, Integer depth) {
        this.parent = parent;
        this.child = child;
        this.depth = depth;
    }

    public OrganizationTypeClosure() {
    }

    public OrganizationTypeClosure(OrganizationType parent, OrganizationType child) {
        this.parent = parent;
        this.child = child;
    }

    public OrganizationType getChild() {
        return child;
    }

    public void setChild(OrganizationType child) {
        this.child = child;
    }

    public Integer getDepth() {
        return depth;
    }

    public Float getWeighting() {
        return weighting;
    }

    public void setWeighting(Float weighting) {
        this.weighting = weighting;
    }

    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    public OrganizationType getParent() {
        return parent;
    }

    public void setParent(OrganizationType parent) {
        this.parent = parent;
    }

    @Override
    public List<OrganizationType> getNodes() {
        return List.of(parent, child);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}