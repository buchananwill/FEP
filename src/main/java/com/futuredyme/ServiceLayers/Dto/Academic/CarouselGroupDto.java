package com.futuredyme.ServiceLayers.Dto.Academic;

import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link com.futuredyme.Data.Generic.CarouselScheduling.CarouselGroup}
 */
@GenerateZodSchema
public record CarouselGroupDto(UUID id, String name) implements Serializable {
}