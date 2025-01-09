package com.futuredyme.Dto.mapping;

import com.futuredyme.EntityViews.WorkTypeAreaRank;
import com.futuredyme.EntityViews.WorkTypeAreaRankDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface WorkTypeAreaIndexMapper {
    WorkTypeAreaRank toEntity(WorkTypeAreaRankDto workTypeAreaRankDto);

    WorkTypeAreaRankDto toDto(WorkTypeAreaRank workTypeAreaRank);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    WorkTypeAreaRank partialUpdate(WorkTypeAreaRankDto workTypeAreaRankDto, @MappingTarget WorkTypeAreaRank workTypeAreaRank);
}