package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.Data.Generic.Physical.Component.Component;
import com.futuredyme.Data.Generic.Physical.Product.Product;
import com.futuredyme.Data.Generic.Physical.Product.ProductComponent;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.LongIdStringNameTuple;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link com.futuredyme.Data.Generic.Physical.Product.ProductComponent}
 */
@GenerateZodSchema
public record ProductComponentDto(Long id, LongIdStringNameTuple product, ComponentDto component) implements Serializable {
    public static ProductComponentDto extract(ProductComponent productComponent) {
        Product product = productComponent.getProduct();
        Component component = productComponent.getComponent();

        return new ProductComponentDto(
                productComponent.getId(),
                new LongIdStringNameTuple(product.getId(), product.getName()),
                ComponentDto.extract(component)
        );
    }

}