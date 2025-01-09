package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.ResourceRequirementItemSummaryDto;
import com.futuredyme.ServiceLayers.V2.Services.ResourceRequirementItemSummary;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface ResourceRequirementItemSummaryMapper {
    @Mapping(source = "knowledgeLevelName", target = "workTypeViewId.knowledgeLevelName")
    @Mapping(source = "knowledgeDomainName", target = "workTypeViewId.knowledgeDomainName")
    @Mapping(source = "workTypeCategory", target = "workTypeViewId.workTypeCategory")
    ResourceRequirementItemSummary toEntity(ResourceRequirementItemSummaryDto resourceRequirementItemSummaryDto);

    @InheritInverseConfiguration(name = "toEntity")
    ResourceRequirementItemSummaryDto toDto(ResourceRequirementItemSummary resourceRequirementItemSummary);

    @InheritConfiguration(name = "toEntity")
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    ResourceRequirementItemSummary partialUpdate(ResourceRequirementItemSummaryDto resourceRequirementItemSummaryDto, @MappingTarget ResourceRequirementItemSummary resourceRequirementItemSummary);
}