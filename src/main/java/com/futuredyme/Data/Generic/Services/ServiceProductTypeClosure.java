package com.futuredyme.Data.Generic.Services;

import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.WorkScheduling.Tasks.WorkTaskType;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

@NamedEntityGraph(
        name = ServiceProductTypeClosure.SERVICE_PRODUCT_TYPE_CLOSURE,
        attributeNodes = {
                @NamedAttributeNode(value = "ancestor"),
                @NamedAttributeNode(value = "descendant", subgraph = "descendant.subgraph"),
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
        name = "service_product_type_closure",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"descendant", "ancestor"}),
        }
)
@Entity
@Audited
public class ServiceProductTypeClosure {
    public static final String SERVICE_PRODUCT_TYPE_CLOSURE = "serviceProductTypeClosure";
    @Id
    @GeneratedValue
    private Integer id;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "ancestor")
    private WorkTaskType ancestor;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "descendant")
    private WorkTaskType descendant;
    private int depth;

    public ServiceProductTypeClosure(@NotNull WorkTaskType ancestor, @NotNull WorkTaskType descendant, int depth) {
        this.ancestor = ancestor;
        this.descendant = descendant;
        this.depth = depth;
    }

    public ServiceProductTypeClosure() {
    }


    public WorkTaskType getAncestor() {
        return ancestor;
    }

    public WorkTaskType getDescendant() {
        return descendant;
    }

    public int getDepth() {
        return depth;
    }

    @Override
    public int hashCode() {

        return Objects.hash(ancestor, descendant);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof com.futuredyme.Data.Generic.Services.ServiceProductTypeClosure that)) return false;

        return Objects.equals(ancestor, that.getAncestor()) && Objects.equals(descendant, that.getDescendant());
    }
}



