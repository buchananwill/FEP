package com.futuredyme.Entities.Roles.Party.Provider;

import com.futuredyme.Entities.Closures.Closure;
import com.futuredyme.Entities.Closures.ClosureAttributes;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.List;

@Entity
@Audited
@Table(name = "provider_role_type_closure")
public class ProviderRoleTypeClosure implements Closure<ProviderRoleType, ProviderRoleTypeClosure> {

    private ClosureAttributes closureAttributes = new ClosureAttributes();
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private ProviderRoleType parent;
    @ManyToOne(optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private ProviderRoleType child;

    public ProviderRoleTypeClosure(ProviderRoleType parent, ProviderRoleType child, Integer depth) {
        this.parent = parent;
        this.closureAttributes.setDepth(depth);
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
        return closureAttributes.getDepth();
    }

    @Override
    public void setDepth(Integer depth) {
        this.closureAttributes.setDepth(depth);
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
        return closureAttributes.getWeighting();
    }

    @Override
    public void setWeighting(Float weighting) {
        this.closureAttributes.setWeighting(weighting);
    }
}
