package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility;

import java.io.Serializable;

/**
 * DTO for {@link CycleSubspanGroupSnapshot}
 */
public record CycleSubspanGroupSnapshotDto(Long id, Integer availableAllocationAreaDimensionX,
                                           Integer availableAllocationAreaDimensionY,
                                           Long ownerId, String ownerType) implements Serializable {
}