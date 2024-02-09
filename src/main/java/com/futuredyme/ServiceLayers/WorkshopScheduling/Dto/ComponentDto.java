package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.Data.Generic.Physical.Component.Component;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link Component}
 */
@GenerateZodSchema
public record ComponentDto(Long id, String partCode, String name, Long quantityInStock, String description,
                           ComponentTypeDto componentType, Double physicalAttributesLength,
                           Double physicalAttributesWidth, Double physicalAttributesDepth,
                           Double physicalAttributesWeight) implements Serializable {
    public static ComponentDto extract(Component component) {
        ComponentTypeDto componentTypeDto = ComponentTypeDto.extract(component.getComponentType());
        return new ComponentDto(
                component.getId(),
                component.getPartCode(),
                component.getName(),
                component.getQuantityInStock(),
                component.getDescription(),
                componentTypeDto,
                component.getLength(),
                component.getWidth(),
                component.getDepth(),
                component.getWeight()
        );
    }
}