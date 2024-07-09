package com.futuredyme.Dto.DataSummaries;

import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.CycleSubspanGroupSnapshot;

import java.io.Serializable;

/**
 * DTO for {@link CycleSubspanGroupSnapshot}
 */
public record CycleSubspanGroupSnapshotDto(Long id, Integer availableAllocationAreaDimensionX,
                                           Integer availableAllocationAreaDimensionY,
                                           Long ownerId, String ownerType) implements Serializable {
}