package com.futuredyme.Data.Generic.Services;

import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.WorkScheduling.Tasks.WorkTaskType;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;

@NamedEntityGraph(
        name = WorkTaskTypeClosure.WORK_TASK_TYPE_CLOSURE,
        attributeNodes = {
                @NamedAttributeNode(value = "parent"),
                @NamedAttributeNode(value = "child", subgraph = "descendant.subgraph"),
                @NamedAttributeNode(value = "depth")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "descendant.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(
                                        value = "serviceCategory", subgraph = "serviceCategory")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceCategory",
                        type = KnowledgeDomain.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name"),
                        }
                )
        }
)

@Table(
        name = "work_task_type_closure",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"child", "parent"}),
        }
)
@Entity
@Audited
public class WorkTaskTypeClosure implements Closure<WorkTaskType, WorkTaskTypeClosure> {
    public static final String WORK_TASK_TYPE_CLOSURE = "workTaskTypeClosure";
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "parent")
    private WorkTaskType parent;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "child")
    private WorkTaskType child;
    private int depth;

    @Column(name = "weighting", nullable = false)
    private Float weighting = 1F;

    public WorkTaskTypeClosure(@NotNull WorkTaskType parent, @NotNull WorkTaskType child, int depth) {
        this.parent = parent;
        this.child = child;
        this.depth = depth;
    }

    protected WorkTaskTypeClosure() {
    }

    @Override
    public Long getId() {
        return this.id;
    }

    @Override
    public int hashCode() {

        return Objects.hash(parent, child);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTaskTypeClosure that)) return false;

        return Objects.equals(parent, that.getParent()) && Objects.equals(child, that.getChild());
    }

    @Override
    public WorkTaskType getChild() {
        return child;
    }

    @Override
    public void setChild(WorkTaskType assetChild) {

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

    @Override
    public WorkTaskType getParent() {
        return parent;
    }

    @Override
    public void setParent(WorkTaskType parent) {
        this.parent = parent;
    }

    @Override
    public List<WorkTaskType> getNodes() {
        return List.of(parent, child);
    }
}



