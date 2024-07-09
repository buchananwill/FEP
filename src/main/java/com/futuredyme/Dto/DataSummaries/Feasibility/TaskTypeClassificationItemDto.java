package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.TaskTypeClassificationItem;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link TaskTypeClassificationItem}
 */
@GenerateZodSchema
public record TaskTypeClassificationItemDto(
        Long id,
        Long taskTypeClassificationId,
        Long workTaskTypeId
) implements Serializable {
}