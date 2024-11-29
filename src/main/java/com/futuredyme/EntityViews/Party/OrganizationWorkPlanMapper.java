package com.futuredyme.EntityViews.Party;

import com.futuredyme.Dto.ScheduleBom.OrganizationWorkPlanDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrganizationWorkPlanMapper {


    OrganizationWorkPlanDto toDto(OrganizationWorkPlan organizationWorkPlan);


}