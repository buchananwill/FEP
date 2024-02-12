package com.futuredyme.Data.Generic.Physical.Product.Transformations;

import com.futuredyme.Data.Generic.Physical.Product.ProductComponent;
import jakarta.persistence.*;

@Entity
@Table(name = "product_transformation")
public class ProductTransformation {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "product_component_id", nullable = false)
    private ProductComponent productComponent;



    public ProductComponent getProductComponent() {
        return productComponent;
    }

    public void setProductComponent(ProductComponent productComponent) {
        this.productComponent = productComponent;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}