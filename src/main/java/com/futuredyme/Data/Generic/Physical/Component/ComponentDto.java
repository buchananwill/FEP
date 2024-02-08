package com.futuredyme.Data.Generic.Physical.Component;

import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.ComponentTypeDto;

import java.io.Serializable;

/**
 * DTO for {@link Component}
 */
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