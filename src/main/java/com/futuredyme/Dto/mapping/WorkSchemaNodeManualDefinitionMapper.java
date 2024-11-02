package com.futuredyme.Dto.mapping;

import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaNodeManualDefinition;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaNodeManualDefinitionDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface WorkSchemaNodeManualDefinitionMapper {

    WorkSchemaNodeManualDefinitionDto toDto(WorkSchemaNodeManualDefinition workSchemaNodeManualDefinition);

}