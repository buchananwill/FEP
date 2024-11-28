package com.futuredyme.Dto.mapping;

import com.futuredyme.EntityViews.WorkSchemaNode.ParallelWpsNeededForCarouselOption;
import com.futuredyme.EntityViews.WorkSchemaNode.ParallelWpsNeededForCarouselOptionDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface ParallelWpsNeededForCarouselOptionMapper {
    ParallelWpsNeededForCarouselOption toEntity(ParallelWpsNeededForCarouselOptionDto parallelWpsNeededForCarouselOptionDto);

    ParallelWpsNeededForCarouselOptionDto toDto(ParallelWpsNeededForCarouselOption parallelWpsNeededForCarouselOption);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    ParallelWpsNeededForCarouselOption partialUpdate(ParallelWpsNeededForCarouselOptionDto parallelWpsNeededForCarouselOptionDto, @MappingTarget ParallelWpsNeededForCarouselOption parallelWpsNeededForCarouselOption);
}