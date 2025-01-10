package com.futuredyme.Dto.mapping;

import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaSummary;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkProjectSeriesSchemaSummaryDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface WorkSchemaSummaryMapper {
    @Mapping(source = "allocationList", target = "id.allocationList")
    @Mapping(source = "knowledgeLevelName", target = "id.knowledgeLevelName")
    @Mapping(source = "knowledgeDomainName", target = "id.knowledgeDomainName")
    @Mapping(source = "workTypeCategory", target = "id.workTypeCategory")
    WorkSchemaSummary toEntity(WorkProjectSeriesSchemaSummaryDto workProjectSeriesSchemaSummaryDto);

    @InheritInverseConfiguration(name = "toEntity")
    WorkProjectSeriesSchemaSummaryDto toDto(WorkSchemaSummary workSchemaSummary);


}