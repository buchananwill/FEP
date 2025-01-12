package com.futuredyme.Dto.mapping;

import com.futuredyme.Dto.QueueTreeNodeTaskDto;
import com.futuredyme.Entities.Metrics.QueueTreeNodeTask;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.WARN, componentModel = MappingConstants.ComponentModel.SPRING)
public interface QueueTreeNodeTaskMapper {

    @Mapping(target = "taskSourceEntityId", source = "taskSourceEntity.id")
    @Mapping(target = "cycleSubspanGroupId", source = "cycleSubspanGroup.id")
    @Mapping(target = "queueTreeNodeId", source = "queueTreeNode.id")
    QueueTreeNodeTaskDto toDto(QueueTreeNodeTask queueTreeNodeTask);

}