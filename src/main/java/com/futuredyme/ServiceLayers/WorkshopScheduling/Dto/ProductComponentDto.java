package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Physical.Component.Component;
import com.futuredyme.Data.Generic.Physical.Product.Product;
import com.futuredyme.Data.Generic.Physical.Product.ProductComponent;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.LongIdStringNameTuple;
import org.javatozod.GenerateZodSchema;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link ProductComponent}
 */
@GenerateZodSchema
public class ProductComponentDto implements Serializable, LongIdentifiable {
    @Serial
    private static final long serialVersionUID = 0L;
    private final Long id;
    private final LongIdStringNameTuple product;
    private final ComponentDto component;

    /**
     *
     */
    public ProductComponentDto(Long id, LongIdStringNameTuple product, ComponentDto component) {
        this.id = id;
        this.product = product;
        this.component = component;
    }

    public static ProductComponentDto extract(ProductComponent productComponent) {
        Product product = productComponent.getProduct();
        Component component = productComponent.getComponent();

        return new ProductComponentDto(
                productComponent.getId(),
                new LongIdStringNameTuple(product.getId(), product.getName()),
                ComponentDto.extract(component)
        );
    }

    public Long getId() {
        return id;
    }

    public LongIdStringNameTuple getProduct() {
        return product;
    }

    public ComponentDto getComponent() {
        return component;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (ProductComponentDto) obj;
        return Objects.equals(this.id, that.id) &&
                Objects.equals(this.product, that.product) &&
                Objects.equals(this.component, that.component);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, product, component);
    }

    @Override
    public String toString() {
        return "ProductComponentDto[" +
                "id=" + id + ", " +
                "product=" + product + ", " +
                "component=" + component + ']';
    }


}