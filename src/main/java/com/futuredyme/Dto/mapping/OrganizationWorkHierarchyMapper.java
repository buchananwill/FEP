package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.OrganizationWorkHierarchyDto;
import com.futuredyme.EntityViews.Party.OrganizationWorkHierarchy;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrganizationWorkHierarchyMapper {
    OrganizationWorkHierarchy toEntity(OrganizationWorkHierarchyDto organizationWorkHierarchyDto);

    OrganizationWorkHierarchyDto toDto(OrganizationWorkHierarchy organizationWorkHierarchy);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    OrganizationWorkHierarchy partialUpdate(OrganizationWorkHierarchyDto organizationWorkHierarchyDto, @MappingTarget OrganizationWorkHierarchy organizationWorkHierarchy);
}