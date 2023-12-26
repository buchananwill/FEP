package com.futuredyme.ServiceLayers.AcademicScheduling.DTO;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link com.futuredyme.GenericData.CarouselScheduling.CarouselGroup}
 */
public record CarouselGroupDto(UUID id, String name) implements Serializable {
}