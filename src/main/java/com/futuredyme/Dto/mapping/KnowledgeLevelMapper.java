package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface KnowledgeLevelMapper {

    @Mapping(target = "knowledgeLevelSeriesId", source = "knowledgeLevelSeries.id")
    KnowledgeLevelDto toDto(KnowledgeLevel knowledgeLevel);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    KnowledgeLevel partialUpdate(KnowledgeLevelDto knowledgeLevelDto, @MappingTarget KnowledgeLevel knowledgeLevel);
}