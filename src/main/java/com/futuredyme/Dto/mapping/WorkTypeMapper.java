package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.Generic.Types.WorkTypeDto;
import com.futuredyme.Dto.SuitabilitySummaryDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaSummary;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkTypeViewId;
import org.mapstruct.*;

@Mapper(
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        componentModel = MappingConstants.ComponentModel.SPRING,
        uses = {
                WorkTypeCategoryMapper.class,
                KnowledgeDomainMapper.class,
                KnowledgeLevelMapper.class
        })
public interface WorkTypeMapper {

    @Mapping(target = "workTypeCategory", source = "workTypeCategory")
    @Mapping(target = "id", source = "id")
    @Mapping(target = "knowledgeDomain", source = "knowledgeDomain")
    @Mapping(target = "knowledgeLevel", source = "knowledgeLevel")
    WorkTypeDto toDto(WorkType workType);

    @Mapping(target = "knowledgeLevelName", source = "id.knowledgeLevelName")
    @Mapping(target = "knowledgeDomainName", source = "id.knowledgeDomainName")
    @Mapping(target = "workTypeCategory", source = "id.workTypeCategory")
    WorkTypeViewId toWorkTypeViewId(WorkSchemaSummary workSchemaSummary);

    @Mapping(target = "knowledgeLevelName", source = "knowledgeLevelName")
    @Mapping(target = "knowledgeDomainName", source = "knowledgeDomainName")
    @Mapping(target = "workTypeCategory", source = "workTypeCategory")
    WorkTypeViewId toWorkTypeViewId(SuitabilitySummaryDto suitabilitySummaryDto);

}