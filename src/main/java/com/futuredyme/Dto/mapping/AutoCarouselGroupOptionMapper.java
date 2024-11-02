package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.AutoCarouselGroupOptionDto;
import com.futuredyme.EntityViews.WorkSchemaNode.AutoCarouselGroupOption;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface AutoCarouselGroupOptionMapper {

    @Mapping(target = "carouselGroupName", source = "id.carouselGroupName")
    @Mapping(target = "taskTypeName", source = "id.taskTypeName")
    @Mapping(target = "knowledgeDomainName", source = "id.knowledgeDomainName")
    @Mapping(target = "knowledgeLevelName", source = "id.knowledgeLevelName")
    @Mapping(target = "allocationList", source = "id.allocationList")
    AutoCarouselGroupOptionDto toDto(AutoCarouselGroupOption autoCarouselGroupOption);


}