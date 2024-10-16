package com.futuredyme.Dto.DataSummaries;

import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaNodeRootTotalDeliveryAllocationRollup;
import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.util.Collection;

/**
 * DTO for {@link WorkSchemaNodeRootTotalDeliveryAllocationRollup}
 */
public record WorkSchemaNodeRootTotalDeliveryAllocationRollupDto(Long id, @Size(max = 50) String name,
                                                                 Long deliveryAllocationSum,
                                                                 Collection<WorkSchemaNodeLeafDto> workSchemaNodeLeaf) implements Serializable {
}