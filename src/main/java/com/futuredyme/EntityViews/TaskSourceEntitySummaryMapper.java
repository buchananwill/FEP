package com.futuredyme.EntityViews;

import com.futuredyme.Dto.TaskSourceEntitySummaryDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface TaskSourceEntitySummaryMapper {


    TaskSourceEntitySummaryDto toDto(TaskSourceEntitySummary taskSourceEntitySummary);

}