package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.AutoCarouselGroupOptionDto;
import com.futuredyme.EntityViews.WorkSchemaNode.AutoCarouselGroupOption;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface AutoCarouselGroupOptionMapper {

    @Mapping(target = "carouselGroupName", source = "id.carouselGroupName")
    @Mapping(target = "workTypeCategory", source = "id.workProjectSeriesSchemaSummary.workTypeCategory")
    @Mapping(target = "knowledgeDomainName", source = "id.workProjectSeriesSchemaSummary.knowledgeDomainName")
    @Mapping(target = "knowledgeLevelName", source = "id.workProjectSeriesSchemaSummary.knowledgeLevelName")
    @Mapping(target = "allocationList", source = "id.workProjectSeriesSchemaSummary.allocationList")
    AutoCarouselGroupOptionDto toDto(AutoCarouselGroupOption autoCarouselGroupOption);


}