package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.DataSummaries.OrganizationLeafCycleSubspanGroupFeasibilityDto;
import com.futuredyme.EntityViews.Party.OrganizationLeafCycleSubspanGroupFeasibility;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrganizationLeafCycleSubspanGroupFeasibilityMapper {

    @Mapping(target = "organizationId", source = "id.organizationId")
    @Mapping(target = "cycleId", source = "id.cycleId")
    @Mapping(target = "rankSize", source = "id.rankSize")
    OrganizationLeafCycleSubspanGroupFeasibilityDto toDto(OrganizationLeafCycleSubspanGroupFeasibility organizationLeafCycleSubspanGroupFeasibility);


}