package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.PersonProviderSuitabilitySummaryDto;
import com.futuredyme.EntityViews.Party.PersonProviderSuitabilitySummary;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkTaskTypeViewId;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface PersonProviderSuitabilitySummaryMapper {
    @Mapping(target = "knowledgeLevelName", source = "id.knowledgeLevelName")
    @Mapping(target = "knowledgeDomainName", source = "id.knowledgeDomainName")
    @Mapping(target = "taskTypeName", source = "id.taskTypeName")
    @Mapping(target = "providerRoleTypeName", source = "id.providerRoleTypeName")
    @Mapping(target = "lastName", source = "id.lastName")
    @Mapping(target = "firstName", source = "id.firstName")
    PersonProviderSuitabilitySummaryDto toDto(PersonProviderSuitabilitySummary personProviderSuitabilitySummary);

    WorkTaskTypeViewId toWorkTaskTypeViewId(PersonProviderSuitabilitySummaryDto personProviderSuitabilitySummaryDto);
}