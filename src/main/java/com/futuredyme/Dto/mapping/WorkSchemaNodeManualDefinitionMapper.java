package com.futuredyme.Dto.mapping;

import com.futuredyme.EntityViews.WorkSchemaNode.WorkProjectSeriesSchemaSummaryId;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaNodeManualDefinition;
import com.futuredyme.Dto.WorkSchemaNodeManualDefinitionDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface WorkSchemaNodeManualDefinitionMapper {

    @Mapping(target = "workTypeCategory", source = "workProjectSeriesSchemaSummary.workTypeCategory")
    @Mapping(target = "knowledgeDomainName", source = "workProjectSeriesSchemaSummary.knowledgeDomainName")
    @Mapping(target = "knowledgeLevelName", source = "workProjectSeriesSchemaSummary.knowledgeLevelName")
    @Mapping(target = "allocationList", source = "workProjectSeriesSchemaSummary.allocationList")
    WorkSchemaNodeManualDefinitionDto toDto(WorkSchemaNodeManualDefinition workSchemaNodeManualDefinition);

    WorkProjectSeriesSchemaSummaryId dtoToWorkProjectSeriesSchemaSummaryId(WorkSchemaNodeManualDefinitionDto dto);

}