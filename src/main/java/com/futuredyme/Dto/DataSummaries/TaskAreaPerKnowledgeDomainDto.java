package com.futuredyme.Dto.DataSummaries;

import com.futuredyme.Dto.Generic.Primary.ColorDto;
import com.futuredyme.EntityViews.TaskAreaPerKnowledgeDomain;
import jakarta.validation.constraints.Size;

import java.io.Serializable;

/**
 * DTO for {@link TaskAreaPerKnowledgeDomain}
 */
public record TaskAreaPerKnowledgeDomainDto(
        Long id, Integer taskArea,
        @Size(max = 255) String name,
        @Size(max = 3) String shortCode,
        ColorDto color
) implements Serializable {
}