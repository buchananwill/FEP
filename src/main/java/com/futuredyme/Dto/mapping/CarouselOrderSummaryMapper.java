package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.CarouselOrderSummaryDto;
import com.futuredyme.EntityViews.Party.CarouselOrderSummary;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface CarouselOrderSummaryMapper {
    CarouselOrderSummary toEntity(CarouselOrderSummaryDto carouselOrderSummaryDto);

    CarouselOrderSummaryDto toDto(CarouselOrderSummary carouselOrderSummary);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    CarouselOrderSummary partialUpdate(CarouselOrderSummaryDto carouselOrderSummaryDto, @MappingTarget CarouselOrderSummary carouselOrderSummary);
}