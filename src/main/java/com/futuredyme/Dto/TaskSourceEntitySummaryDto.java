package com.futuredyme.Dto;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.EntityViews.TaskSourceEntitySummary;
import jakarta.validation.constraints.Size;

import java.io.Serializable;

/**
 * DTO for {@link TaskSourceEntitySummary}
 */
public record TaskSourceEntitySummaryDto(Long id, @Size(max = 255) String organizationName,
                                         @Size(max = 63) String workSchemaNodeName,
                                         @Size(max = 255) String knowledgeDomainName,
                                         @Size(max = 255) String knowledgeLevelName,
                                         @Size(max = 255) String workTypeCategory, Long buildMetricId,
                                         Long parentId) implements Serializable, DtoWrapper<TaskSourceEntitySummary, TaskSourceEntitySummaryDto, Long> {
    @Override
    public Long getId() {
        return id;
    }
}