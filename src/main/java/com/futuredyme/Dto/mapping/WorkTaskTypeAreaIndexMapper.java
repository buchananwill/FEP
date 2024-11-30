package com.futuredyme.Dto.mapping;

import com.futuredyme.EntityViews.WorkTaskTypeAreaRank;
import com.futuredyme.EntityViews.WorkTaskTypeAreaRankDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface WorkTaskTypeAreaIndexMapper {
    WorkTaskTypeAreaRank toEntity(WorkTaskTypeAreaRankDto workTaskTypeAreaRankDto);

    WorkTaskTypeAreaRankDto toDto(WorkTaskTypeAreaRank workTaskTypeAreaRank);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    WorkTaskTypeAreaRank partialUpdate(WorkTaskTypeAreaRankDto workTaskTypeAreaRankDto, @MappingTarget WorkTaskTypeAreaRank workTaskTypeAreaRank);
}