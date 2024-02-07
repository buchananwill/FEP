package com.futuredyme.Data.Generic.Physical.Product;

import jakarta.persistence.*;

/**
 * <strong>ProductType</strong> is concerned with the functional features of a product.
 * */
@Entity
@Table(name = "product_type")
public class ProductType {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}