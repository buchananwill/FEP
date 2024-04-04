package com.futuredyme.Entities.Physical.Product;

import com.futuredyme.Dto.Generic.Types.ProductTypeDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;
import jakarta.persistence.*;
import org.hibernate.annotations.NaturalId;

import java.util.ArrayList;
import java.util.Collection;

/**
 * <strong>ProductType</strong> is just a classifier for the utility entity, "product".
 * */
@Entity
@Table(name = "product_type")
public class ProductType implements Nameable, LongIdentifiable, TypeFor<Product, ProductType, ProductTypeDto>, SelfSerializing<ProductType, ProductTypeDto, Long> {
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

    @Override
    public ProductTypeDto convertToDto() {
        return new ProductTypeDto(getId(), getName());
    }
}