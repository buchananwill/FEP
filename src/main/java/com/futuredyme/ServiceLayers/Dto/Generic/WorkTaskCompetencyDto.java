package com.futuredyme.ServiceLayers.Dto.Generic;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Roles.Party.WorkTaskCompetency;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link WorkTaskCompetency}
 */
@GenerateZodSchema
public record WorkTaskCompetencyDto (
        Long id,
        Float competencyRating,
        String workTaskType,
        Long workTaskTypeId
) implements Serializable, LongIdentifiable {
    public WorkTaskCompetencyDto(Long id, Float competencyRating, String workTaskType, Long workTaskTypeId) {
        this.id = id;
        this.competencyRating = competencyRating;
        this.workTaskType = workTaskType;
        this.workTaskTypeId = workTaskTypeId;
    }

    public WorkTaskCompetencyDto(WorkTaskCompetency workTaskCompetency) {
        this(
                workTaskCompetency.getId(),
                workTaskCompetency.getCompetencyRating(),
                workTaskCompetency.getWorkTaskType().getName(),
                workTaskCompetency.getWorkTaskType().getId()
        );
    }

    @Override
    public Long getId() {
        return id;
    }
}