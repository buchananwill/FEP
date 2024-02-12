package com.futuredyme.Data.Generic.Physical.Product.State;

import com.futuredyme.Data.Generic.Physical.Product.ProductComponent;
import com.futuredyme.Data.Generic.Physical.State.ReferencedState;
import com.futuredyme.Data.Generic.Physical.State.Vector;
import jakarta.persistence.*;

@Entity
@Table(name = "product_component_orientation")
public class ProductComponentOrientation implements ReferencedState<ProductComponent, Vector> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private ProductComponent reference;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private ProductComponent entity;

    @Override
    public ProductComponent getEntity() {
        return entity;
    }

    @Override
    public Vector getState() {
        return orientation;
    }

    @Embedded
    private Vector orientation;

    public Vector getOrientation() {
        return orientation;
    }

    public void setOrientation(Vector orientation) {
        this.orientation = orientation;
    }



    public void setEntity(ProductComponent entity) {
        this.entity = entity;
    }

    @Override
    public ProductComponent getReference() {
        return reference;
    }

    public void setReference(ProductComponent reference) {
        this.reference = reference;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}