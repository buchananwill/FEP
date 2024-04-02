package com.futuredyme.Data.Generic.Physical.Product;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Interfaces.Nameable;
import com.futuredyme.Data.Generic.Interfaces.TypeFor;
import jakarta.persistence.*;
import org.hibernate.annotations.NaturalId;

import java.util.ArrayList;
import java.util.Collection;

/**
 * <strong>ProductType</strong> is just a classifier for the utility entity, "product".
 * */
@Entity
@Table(name = "product_type")
public class ProductType implements Nameable, LongIdentifiable, TypeFor<Product, ProductType> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @NaturalId
    @Column(name = "name", unique = true, length = 36)
    private String name;
    @OneToMany(mappedBy = "type")
    private Collection<Product> entities = new ArrayList<>();

    protected ProductType() {
    }

    public ProductType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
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

    public Collection<Product> getEntities() {
        return entities;
    }

    public void setEntities(Collection<Product> entities) {
        this.entities = entities;
    }
}