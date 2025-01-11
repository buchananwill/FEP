package com.futuredyme.Dto;

import com.futuredyme.Entities.Metrics.QueueTreeNodeTask;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link QueueTreeNodeTask}
 */
public record WorkProjectSeriesNodeLinkDto(
        Long id,
        UUID workProjectSeriesId,
        Long outcomeId) implements Serializable {
}