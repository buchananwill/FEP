package com.futuredyme.Data.Generic.Physical.Product;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Interfaces.Nameable;
import jakarta.persistence.*;
import org.hibernate.annotations.NaturalId;

/**
 * <strong>ProductType</strong> is concerned with the functional features of a product.
 * */
@Entity
@Table(name = "product_type")
public class ProductType implements Nameable, LongIdentifiable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @NaturalId
    @Column(name = "name", unique = true, length = 36)
    private String name;

    public String getName() {
        return name;
    }

    protected ProductType() {
    }

    public ProductType(String name) {
        this.name = name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}