package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkTaskTypeViewId;
import org.mapstruct.*;

@Mapper(
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        componentModel = MappingConstants.ComponentModel.SPRING,
        uses = {
                WorkTaskTypeNameMapper.class,
                KnowledgeDomainMapper.class,
                KnowledgeLevelMapper.class,
                ValidationTypeMapper.class
        })
public interface WorkTaskTypeMapper {

    @Mapping(target = "name", source = "name")
    @Mapping(target = "id", source = "id")
    @Mapping(target = "knowledgeDomain", source = "knowledgeDomain")
    @Mapping(target = "knowledgeLevel", source = "knowledgeLevel")
    @Mapping(target = "validationType", source = "validationType")
    WorkTaskTypeDto toDto(WorkTaskType workTaskType);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    WorkTaskType partialUpdate(WorkTaskTypeDto workTaskTypeDto, @MappingTarget WorkTaskType workTaskType);

}