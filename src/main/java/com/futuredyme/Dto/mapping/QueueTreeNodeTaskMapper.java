package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.QueueTreeNodeTaskDto;
import com.futuredyme.Entities.Metrics.QueueTreeNodeTask;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface QueueTreeNodeTaskMapper {

    QueueTreeNodeTaskDto toDto(QueueTreeNodeTask queueTreeNodeTask);


}