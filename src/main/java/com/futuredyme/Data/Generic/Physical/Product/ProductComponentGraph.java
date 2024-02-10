package com.futuredyme.Data.Generic.Physical.Product;

import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureGraph;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNodeWithGraph;
import com.futuredyme.Data.Generic.MetaData.Relationships.GraphType;
import jakarta.persistence.*;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "product_component_graph", uniqueConstraints = {
        @UniqueConstraint(name = "uc_product_component_graph", columnNames = {"product_id", "graph_type_id"})
})

public class ProductComponentGraph implements ClosureGraph<ProductComponent, ProductComponentClosure, ProductComponentGraph> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.MERGE,CascadeType.PERSIST})
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /**
     * GraphType is allowed to be null, but hashcode depends on graphType, so changing this is not hash-safe.
     * */
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "graph_type_id")
    private GraphType graphType;

    @OneToMany(mappedBy = "graph", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProductComponentClosure> productComponentClosures = new LinkedHashSet<>();

    public ProductComponentGraph(GraphType graphType, Product product) {
        this.graphType = graphType;
        this.product = product;
    }

    protected ProductComponentGraph() {
    }

    public Set<ProductComponentClosure> getProductComponentClosures() {
        return productComponentClosures;
    }



    public void setProductComponentClosures(Set<ProductComponentClosure> productComponentClosures) {
        this.productComponentClosures = productComponentClosures;
    }


    public GraphType getGraphType() {
        return graphType;
    }

    public void setGraphType(GraphType graphType) {
        this.graphType = graphType;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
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
        if (!(o instanceof ProductComponentGraph that)) return false;
        if (id != null && that.getId() != null) return id.equals(that.getId());
        return Objects.equals(product, that.getProduct()) && Objects.equals(graphType, that.getGraphType());
    }

    @PrePersist
    public void prePersist() {

    }

    @Override
    public int hashCode() {
        return Objects.hash(product, graphType);
    }

    @Override
    public ClosureNodeWithGraph<ProductComponent, ProductComponentClosure, ProductComponentGraph> getRoot() {
        if (!productComponentClosures.isEmpty()) {
            return productComponentClosures.stream()
                    .map(ProductComponentClosure::getParent)
                    .filter(pc -> pc.getClosuresAsChild(this).size() <= 1)
                    .findFirst()
                    .orElse(null);

        }
        return null;
    }
}