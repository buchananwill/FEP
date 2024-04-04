package com.futuredyme.Dto.Generic.Types;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Physical.Product.ProductType;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link ProductType}
 */
@GenerateZodSchema
public class ProductTypeDto implements Serializable, TypeDto<ProductType, ProductTypeDto> {
    private final Long id;
    private final String name;

    public ProductTypeDto(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductTypeDto entity = (ProductTypeDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.name, entity.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "name = " + name + ")";
    }

    @Override
    public ProductTypeDto unWrapDto() {
        return this;
    }
}