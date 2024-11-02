package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.AutoCarouselGroupOptionDto;
import com.futuredyme.EntityViews.WorkSchemaNode.AutoCarouselGroupOption;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface AutoCarouselGroupOptionMapper {

    AutoCarouselGroupOptionDto toDto(AutoCarouselGroupOption autoCarouselGroupOption);


}