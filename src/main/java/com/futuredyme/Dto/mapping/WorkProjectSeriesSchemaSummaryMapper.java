package com.futuredyme.Dto.mapping;

import com.futuredyme.EntityViews.WorkSchemaNode.WorkProjectSeriesSchemaSummary;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkProjectSeriesSchemaSummaryDto;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkTaskTypeViewId;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface WorkProjectSeriesSchemaSummaryMapper {
    @Mapping(source = "allocationList", target = "id.allocationList")
    @Mapping(source = "knowledgeLevelName", target = "id.knowledgeLevelName")
    @Mapping(source = "knowledgeDomainName", target = "id.knowledgeDomainName")
    @Mapping(source = "taskTypeName", target = "id.taskTypeName")
    WorkProjectSeriesSchemaSummary toEntity(WorkProjectSeriesSchemaSummaryDto workProjectSeriesSchemaSummaryDto);

    @InheritInverseConfiguration(name = "toEntity")
    WorkProjectSeriesSchemaSummaryDto toDto(WorkProjectSeriesSchemaSummary workProjectSeriesSchemaSummary);

    @Mapping(target = "knowledgeLevelName", source = "id.knowledgeLevelName")
    @Mapping(target = "knowledgeDomainName", source = "id.knowledgeDomainName")
    @Mapping(target = "taskTypeName", source = "id.taskTypeName")
    WorkTaskTypeViewId toWorkTaskTypeViewId(WorkProjectSeriesSchemaSummary workProjectSeriesSchemaSummary);
}