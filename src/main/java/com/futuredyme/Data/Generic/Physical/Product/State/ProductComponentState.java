package com.futuredyme.Data.Generic.Physical.Product.State;

import com.futuredyme.Data.Generic.Physical.Product.ProductComponent;
import com.futuredyme.Data.Generic.Physical.State.EntityState;
import jakarta.persistence.*;

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public abstract class ProductComponentState<S> implements EntityState<ProductComponent, S> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    public abstract ProductComponent getEntity();

    public abstract S getState();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
