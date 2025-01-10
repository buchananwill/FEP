package com.futuredyme.Dto.mapping;

import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaSummaryId;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaNodeManualDefinition;
import com.futuredyme.Dto.WorkSchemaNodeManualDefinitionDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface WorkSchemaNodeManualDefinitionMapper {

    @Mapping(target = "workTypeCategory", source = "workSchemaSummary.workTypeCategory")
    @Mapping(target = "knowledgeDomainName", source = "workSchemaSummary.knowledgeDomainName")
    @Mapping(target = "knowledgeLevelName", source = "workSchemaSummary.knowledgeLevelName")
    @Mapping(target = "allocationList", source = "workSchemaSummary.allocationList")
    WorkSchemaNodeManualDefinitionDto toDto(WorkSchemaNodeManualDefinition workSchemaNodeManualDefinition);

    WorkSchemaSummaryId dtoToWorkSchemaSummaryId(WorkSchemaNodeManualDefinitionDto dto);

}