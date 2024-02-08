package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.Data.Generic.Physical.Component.Component;
import com.futuredyme.Data.Generic.Physical.Component.ComponentDto;
import com.futuredyme.Data.Generic.Physical.Product.Product;
import com.futuredyme.Data.Generic.Physical.Product.ProductComponent;

import java.io.Serializable;

/**
 * DTO for {@link com.futuredyme.Data.Generic.Physical.Product.ProductComponent}
 */
public record ProductComponentDto(Long id, ProductDtoShort product, ComponentDto component) implements Serializable {
    public static ProductComponentDto extract(ProductComponent productComponent) {
        Product product = productComponent.getProduct();
        Component component = productComponent.getComponent();

        return new ProductComponentDto(
                productComponent.getId(),
                new ProductDtoShort(product.getId(), product.getName()),
                ComponentDto.extract(component)
        );
    }

    /**
     * DTO for {@link com.futuredyme.Data.Generic.Physical.Product.Product}
     */
    public record ProductDtoShort(Long id, String name) implements Serializable {
    }
}