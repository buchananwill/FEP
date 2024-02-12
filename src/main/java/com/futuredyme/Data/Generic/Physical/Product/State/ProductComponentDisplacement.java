package com.futuredyme.Data.Generic.Physical.Product.State;

import com.futuredyme.Data.Generic.Physical.Product.ProductComponent;
import com.futuredyme.Data.Generic.Physical.State.ReferencedState;
import com.futuredyme.Data.Generic.Physical.State.Vector;
import jakarta.persistence.*;

@Entity
@Table(name = "product_component_displacement")
public class ProductComponentDisplacement implements ReferencedState<ProductComponent, Vector>{
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Embedded
    private Vector vector;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "child_id")
    private ProductComponent entity;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "parent_id")
    private ProductComponent reference;


    public ProductComponent getReference() {
        return reference;
    }

    public void setReference(ProductComponent reference) {
        this.reference = reference;
    }

    public ProductComponent getEntity() {
        return entity;
    }

    @Override
    public Vector getState() {
        return vector;
    }

    public void setEntity(ProductComponent entity) {
        this.entity = entity;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}