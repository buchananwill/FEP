package com.futuredyme.Dto;

import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link WorkProjectSeries}
 */
public record WorkProjectSeriesWithSchemaLabelsDto(
        UUID id,
        Long scheduleId,
        boolean completedStatus,
        WorkProjectSeriesSchemaWithLabelsDto workProjectSeriesSchema
) implements Serializable, Identifiable<UUID> {
    @Override
    public UUID getId() {
        return id();
    }

    /**
     * DTO for {@link com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema}
     */
    public record WorkProjectSeriesSchemaWithLabelsDto(
            UUID id,
            String name,
            WorkTaskTypeDto workTaskType,
            int workProjectBandwidth,
            float userToProviderRatio) implements Serializable {
    }
}