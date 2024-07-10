package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.CycleSubspanGroupSnapshot;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link CycleSubspanGroupSnapshot}
 */
@GenerateZodSchema
public record CycleSubspanGroupSnapshotDto(
        Long id, Integer count,
        Integer size,
        Long ownerId,
        String ownerType,
        Integer residual
) implements Serializable {
}