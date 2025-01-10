package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.AutoCarouselGroupOptionDto;
import com.futuredyme.EntityViews.WorkSchemaNode.AutoCarouselGroupOption;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaSummaryId;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface AutoCarouselGroupOptionDtoMapper {
    AutoCarouselGroupOption toEntity(AutoCarouselGroupOptionDto autoCarouselGroupOptionDto);


    WorkSchemaSummaryId toWorkProjectSchemaSeriesSummaryId(AutoCarouselGroupOptionDto autoCarouselGroupOptionDto);
}