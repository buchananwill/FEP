package com.futuredyme.Data.Generic.Services;

import com.futuredyme.Data.Generic.Scheduling.EntityGraphNames;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

@NamedEntityGraph(
        name = EntityGraphNames.SERVICE_PRODUCT_TYPE_CLOSURE,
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
public class ServiceProductTypeClosure {
    @Id
    @GeneratedValue
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "ancestor")
    private ServiceProductType ancestor;

    @ManyToOne
    @JoinColumn(name = "descendant")
    private ServiceProductType descendant;
    private int depth;

    public ServiceProductTypeClosure(@NotNull ServiceProductType ancestor, @NotNull ServiceProductType descendant, int depth) {
        this.ancestor = ancestor;
        this.descendant = descendant;
        this.depth = depth;
    }

    public ServiceProductTypeClosure() {
    }


    public ServiceProductType getAncestor() {
        return ancestor;
    }

    public ServiceProductType getDescendant() {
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



