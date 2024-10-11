package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.DataSummaries.OrganizationLeafTotalAllocationFeasibilityDto;
import com.futuredyme.EntityViews.Party.OrganizationLeafTotalAllocationFeasibility;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrganizationLeafTotalAllocationFeasibilityMapper {

    @Mapping(target = "organizationId", source = "id.organizationId")
    @Mapping(target = "cycleId", source = "id.cycleId")
    OrganizationLeafTotalAllocationFeasibilityDto toDto(OrganizationLeafTotalAllocationFeasibility organizationLeafTotalAllocationFeasibility);

}