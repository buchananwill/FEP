package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.AutoCarouselGroupOptionDto;
import com.futuredyme.EntityViews.WorkSchemaNode.AutoCarouselGroupOption;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkProjectSeriesSchemaSummaryId;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface AutoCarouselGroupOptionDtoMapper {
    AutoCarouselGroupOption toEntity(AutoCarouselGroupOptionDto autoCarouselGroupOptionDto);


    WorkProjectSeriesSchemaSummaryId toWorkProjectSchemaSeriesSummaryId(AutoCarouselGroupOptionDto autoCarouselGroupOptionDto);
}