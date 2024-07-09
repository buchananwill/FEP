package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.CycleSubspanGroupSnapshot;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link CycleSubspanGroupSnapshot}
 */
@GenerateZodSchema
public record CycleSubspanGroupSnapshotDto(Long id, Integer availableAllocationAreaDimensionX,
                                           Integer availableAllocationAreaDimensionY,
                                           Long ownerId, String ownerType) implements Serializable {
}