package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.PartyClassificationItem;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link PartyClassificationItem}
 */
@GenerateZodSchema
public record PartyClassificationItemDto(Long id, Long taskTypeClassificationId, Long partyId) implements Serializable {
}