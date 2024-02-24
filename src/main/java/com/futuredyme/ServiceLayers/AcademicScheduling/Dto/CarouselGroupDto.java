package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link com.futuredyme.Data.Generic.CarouselScheduling.CarouselGroup}
 */
public record CarouselGroupDto(UUID id, String name) implements Serializable {
}