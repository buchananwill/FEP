package com.futuredyme.Dto;

import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskResourceRequirementItem;

import java.io.Serializable;
import java.util.Optional;

/**
 * DTO for {@link WorkTaskResourceRequirementItem}
 */
public record WorkTaskResourceRequirementItemDto(
        Long id,
        Long workTaskSeriesId,
        Long assetRoleTypeId,
        Long providerRoleTypeId,
        Long assetRoleFulfillmentId,
        Long providerRoleFulfillmentId
) implements Serializable {
    public static WorkTaskResourceRequirementItemDto extract(WorkTaskResourceRequirementItem workTaskResourceRequirementItem) {
        return new WorkTaskResourceRequirementItemDto(
                workTaskResourceRequirementItem.getId(),
                workTaskResourceRequirementItem.getWorkTaskSeries().getId(),
                Optional.ofNullable(workTaskResourceRequirementItem.getAssetRoleType()).map(Identifiable::getId).orElse(null),
                Optional.ofNullable(workTaskResourceRequirementItem.getProviderRoleType()).map(Identifiable::getId).orElse(null),
                Optional.ofNullable(workTaskResourceRequirementItem.getAssetRoleFulfillment()).map(Identifiable::getId).orElse(null),
                Optional.ofNullable(workTaskResourceRequirementItem.getProviderRoleFulfillment()).map(Identifiable::getId).orElse(null)


        );
    }
}