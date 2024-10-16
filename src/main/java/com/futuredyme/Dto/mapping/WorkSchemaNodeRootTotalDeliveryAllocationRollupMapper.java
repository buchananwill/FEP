package com.futuredyme.Dto.mapping;

import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaNodeRootTotalDeliveryAllocationRollup;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaNodeRootTotalDeliveryAllocationRollupDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING, uses = {WorkSchemaNodeMapper.class})
public interface WorkSchemaNodeRootTotalDeliveryAllocationRollupMapper {


    WorkSchemaNodeRootTotalDeliveryAllocationRollupDto toDto(WorkSchemaNodeRootTotalDeliveryAllocationRollup workSchemaNodeRootTotalDeliveryAllocationRollup);


}