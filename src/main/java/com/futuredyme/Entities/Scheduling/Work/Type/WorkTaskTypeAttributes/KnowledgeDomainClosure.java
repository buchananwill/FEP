package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes;

import com.futuredyme.Entities.Closures.Closure;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "knowledge_domain_closure", uniqueConstraints = {
        @UniqueConstraint(name = "uc_knowledge_domain_closure", columnNames = {"parent_id", "child_id"}),
        @UniqueConstraint(name = "uc_knowledge_domain_closure", columnNames = {"depth", "child_id"})
})
@Audited
public class KnowledgeDomainClosure implements Closure<KnowledgeDomain, KnowledgeDomainClosure> {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private KnowledgeDomain parent;

    @Column(name = "weighting", nullable = false)
    private Float weighting = 1F;

    public KnowledgeDomainClosure() {
    }

    public KnowledgeDomainClosure(KnowledgeDomain parent, KnowledgeDomain child) {
        this.parent = parent;
        this.child = child;
    }

    @Override
    public List<KnowledgeDomain> getNodes() {
        return List.of(parent, child);
    }

    @Column(name = "depth", nullable = false)
    private Integer depth = 0;

    @ManyToOne(optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private KnowledgeDomain child;

    public Float getWeighting() {
        return weighting;
    }

    public void setWeighting(Float weighting) {
        this.weighting = weighting;
    }

    public KnowledgeDomain getChild() {
        return child;
    }

    public void setChild(KnowledgeDomain child) {
        this.child = child;
    }

    public Integer getDepth() {
        return depth;
    }

    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    public KnowledgeDomain getParent() {
        return parent;
    }

    public void setParent(KnowledgeDomain parent) {
        this.parent = parent;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KnowledgeDomainClosure that)) return false;
        if (getId() != null && that.getId() != null) return Objects.equals(getId(), that.getId());
        return Objects.equals(getParent(), that.getParent()) && Objects.equals(getChild(), that.getChild());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getParent(), getChild());
    }
}