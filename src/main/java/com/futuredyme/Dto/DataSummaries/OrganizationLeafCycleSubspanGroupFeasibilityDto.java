package com.futuredyme.Dto.DataSummaries;

import java.io.Serializable;

/**
 * DTO for {@link com.futuredyme.EntityViews.Party.OrganizationLeafCycleSubspanGroupFeasibility}
 */
public record OrganizationLeafCycleSubspanGroupFeasibilityDto(
        Long organizationId,
        Long cycleId,
        Integer rankSize,
        Integer rankSizeInheritedAllocation,
        Integer residualCycleSubspanGroupsPerSize
) implements Serializable {
}