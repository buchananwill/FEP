package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.Data.Generic.Physical.Component.ComponentType;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link com.futuredyme.Data.Generic.Physical.Component.ComponentType}
 */
@GenerateZodSchema
public record ComponentTypeDto(Long id, String typeCode, String name, Long rootGraphId,
                               String rootGraphName) implements Serializable {
    public static ComponentTypeDto extract(ComponentType componentType) {
        return new ComponentTypeDto(
                componentType.getId(),
                componentType.getTypeCode(),
                componentType.getName(),
                componentType.getRootGraph().getId(),
                componentType.getRootGraph().getName()
        );
    }
}