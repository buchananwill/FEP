package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.DataSummaries.TaskAreaPerKnowledgeDomain;
import com.futuredyme.Dto.DataSummaries.TaskAreaPerKnowledgeDomainDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING, uses = {ColorMapper.class})
public interface TaskAreaPerKnowledgeDomainMapper {

    TaskAreaPerKnowledgeDomainDto toDto(TaskAreaPerKnowledgeDomain taskAreaPerKnowledgeDomain);

}