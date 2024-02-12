package com.futuredyme.Data.Generic.Physical.Product.State;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Physical.Product.ProductComponent;
import com.futuredyme.Data.Generic.Physical.State.ReferencedState;
import jakarta.persistence.*;

@Entity
@Table(name = "product_component_attachment")
public class ProductComponentAttachment extends ProductComponentState<Boolean> implements ReferencedState<ProductComponent, Boolean>, LongIdentifiable {

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "product_component_id", nullable = false)
    private ProductComponent entity;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private ProductComponent reference;

    @Column(name = "attached")
    private Boolean attached;

    public Boolean getAttached() {
        return attached;
    }

    public void setAttached(Boolean attached) {
        this.attached = attached;
    }

    @Override
    public ProductComponent getReference() {
        return reference;
    }

    public void setReference(ProductComponent reference) {
        this.reference = reference;
    }

    @Override
    public ProductComponent getEntity() {
        return entity;
    }

    @Override
    public Boolean getState() {
        return attached;
    }

    public void setEntity(ProductComponent entity) {
        this.entity = entity;
    }

}