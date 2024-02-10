package com.futuredyme.Data.Generic.Physical.Product;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureWithGraph;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "product_component_closure", uniqueConstraints = {
        @UniqueConstraint(name = "uc_product_component_closure", columnNames = {"parent_id", "child_id", "product_component_graph_id"})
})

public class ProductComponentClosure implements ClosureWithGraph<ProductComponent, ProductComponentClosure, ProductComponentGraph>, LongIdentifiable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private ProductComponent parent;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private ProductComponent child;

    @Column(name = "depth", nullable = false)
    private Integer depth;

    @Column(name = "attaches")
    private Boolean attaches;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "product_component_graph_id", nullable = false)
    private ProductComponentGraph graph;

    public Boolean getAttaches() {
        return attaches;
    }

    public void setAttaches(Boolean attaches) {
        this.attaches = attaches;
    }

    @Override
    @NotNull
    public ProductComponentGraph getGraph() {
        return graph;
    }

    @Override
    public void setGraph(ProductComponentGraph graph) {
        this.graph = graph;
    }

    protected ProductComponentClosure() {
    }

    public ProductComponentClosure(ProductComponent parent, ProductComponent child, Integer depth, ProductComponentGraph graph) {
        this.parent = parent;
        this.depth = depth;
        this.child = child;
        this.graph = graph;
        Set<ProductComponentClosure> productComponentClosures = this.graph.getProductComponentClosures();
        productComponentClosures.add(this);

    }

    public ProductComponent getChild() {
        return child;
    }

    public void setChild(ProductComponent child) {
        this.child = child;
    }

    public Integer getDepth() {
        return depth;
    }

    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    public ProductComponent getParent() {
        return parent;
    }

    public void setParent(ProductComponent parent) {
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
        if (!(o instanceof ProductComponentClosure that)) return false;
        if (id != null && that.getId() != null) return id.equals(that.getId());
        return Objects.equals(parent, that.getParent()) && Objects.equals(child, that.getChild()) && Objects.equals(graph, that.getGraph());
    }

    // TODO could this be computed and cached with a lifecycle callback?
    @Override
    public int hashCode() {
        return Objects.hash(parent, child, graph);
    }

    @Override
    public List<ProductComponent> getNodes() {
        return List.of(parent, child);
    }

}