package com.futuredyme.Entities.Scheduling.Series.Task;

import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;

import javax.swing.text.html.Option;
import java.io.Serializable;
import java.util.Optional;

/**
 * DTO for {@link WorkTaskSeriesResourceRequirementItem}
 */
public record WorkTaskSeriesResourceRequirementItemDto(
        Long id,
        Long workTaskSeriesId,
        Long assetRoleTypeId,
        Long providerRoleTypeId,
        Long assetRoleFulfillmentId,
        Long providerRoleFulfillmentId
) implements Serializable {
    public static WorkTaskSeriesResourceRequirementItemDto extract(WorkTaskSeriesResourceRequirementItem workTaskSeriesResourceRequirementItem) {
        return new WorkTaskSeriesResourceRequirementItemDto(
                workTaskSeriesResourceRequirementItem.getId(),
                workTaskSeriesResourceRequirementItem.getWorkTaskSeries().getId(),
                Optional.ofNullable(workTaskSeriesResourceRequirementItem.getAssetRoleType()).map(Identifiable::getId).orElse(null),
                Optional.ofNullable(workTaskSeriesResourceRequirementItem.getProviderRoleType()).map(Identifiable::getId).orElse(null),
                Optional.ofNullable(workTaskSeriesResourceRequirementItem.getAssetRoleFulfillment()).map(Identifiable::getId).orElse(null),
                Optional.ofNullable(workTaskSeriesResourceRequirementItem.getProviderRoleFulfillment()).map(Identifiable::getId).orElse(null)


        );
    }
}