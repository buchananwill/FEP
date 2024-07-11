package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.ClassificationType;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.TaskTypeClassification;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;

/**
 * DTO for {@link TaskTypeClassification}
 */
@GenerateZodSchema
public record TaskTypeClassificationDto(
        Long id,
        ProviderRoleTypeDto providerRoleType,
        AssetRoleTypeDto assetRoleType,
        Integer cycleSubspanTotal,
        Long feasibilityReportId,
        List<TaskTypeClassificationItemDto> taskTypeClassificationItems,
        List<PartyClassificationItemDto> partyClassificationItems,
        List<AssetClassificationItemDto> assetClassificationItems,
        String classificationType,
        String name) implements Serializable {
}