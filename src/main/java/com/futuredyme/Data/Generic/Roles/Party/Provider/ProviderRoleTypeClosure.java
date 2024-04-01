package com.futuredyme.Data.Generic.Roles.Party.Provider;

import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.List;

@Entity
@Audited
public class ProviderRoleTypeClosure implements Closure<ProviderRoleType, ProviderRoleTypeClosure> {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private ProviderRoleType parent;
    @Column(name = "depth", nullable = false)
    private Integer depth;
    @Column(name = "weighting", nullable = false)
    private Float weighting = 1F;
    @ManyToOne(optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private ProviderRoleType child;

    public ProviderRoleTypeClosure(ProviderRoleType parent, ProviderRoleType child, Integer depth) {
        this.parent = parent;
        this.depth = depth;
        this.child = child;
    }

    protected ProviderRoleTypeClosure() {
    }

    public ProviderRoleTypeClosure(ProviderRoleType parent, ProviderRoleType child) {
        this.parent = parent;
        this.child = child;
    }


    @Override
    public Long getId() {
        return id;
    }

    @Override
    public ProviderRoleType getChild() {
        return child;
    }

    @Override
    public void setChild(ProviderRoleType child) {
        this.child = child;
    }

    @Override
    public Integer getDepth() {
        return depth;
    }

    @Override
    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    @Override
    public ProviderRoleType getParent() {
        return parent;
    }

    @Override
    public void setParent(ProviderRoleType parent) {
        this.parent = parent;
    }

    @Override
    public List<ProviderRoleType> getNodes() {
        return List.of(parent, child);
    }

    @Override
    public Float getWeighting() {
        return weighting;
    }

    @Override
    public void setWeighting(Float weighting) {
        this.weighting = weighting;
    }
}
