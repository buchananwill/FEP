package com.futuredyme.Dto.DataSummaries;

import java.io.Serializable;

/**
 * DTO for {@link com.futuredyme.EntityViews.Party.OrganizationLeafTotalAllocationFeasibility}
 */
public record OrganizationLeafTotalAllocationFeasibilityDto(
        Long organizationId,
        Long cycleId,
        Integer totalAllocationAllSizes,
        Integer residualCycleSubspanCount
) implements Serializable {
}