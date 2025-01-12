package com.futuredyme.Dto;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Metrics.QueueTreeNodeTask;

import java.io.Serializable;

/**
 * DTO for {@link com.futuredyme.Entities.Metrics.QueueTreeNodeTask}
 */
public record QueueTreeNodeTaskDto(Long id, Long queueTreeNodeId, Integer queueTreeNodeTaskSize,
                                   Long taskSourceEntityId, Long cycleSubspanGroupId) implements Serializable, DtoWrapper<QueueTreeNodeTask, QueueTreeNodeTaskDto, Long> {
    @Override
    public Long getId() {
        return id;
    }
}