package com.futuredyme.Scheduling.ResourceFulfillment;

import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesResourceRequirementItem;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesResourceRequirementItemDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SimpleWorkTaskSeriesResourceAssigner implements WorkTaskSeriesResourceAssigner {
    private static <RoleType> @NotNull Map<RoleType, List<WorkTaskSeriesResourceRequirementItem>> getRequirements(Stream<WorkTaskSeriesResourceRequirementItem> flatStreamFromSet, Function<WorkTaskSeriesResourceRequirementItem, RoleType> roleTypeFunction) {
        return flatStreamFromSet
                .filter(workTaskSeriesResourceRequirementItem -> roleTypeFunction.apply(workTaskSeriesResourceRequirementItem) != null)
                .collect(Collectors.groupingBy(roleTypeFunction));
    }

    @Override
    public List<WorkTaskSeriesResourceRequirementItemDto> assignFulfillments(Set<WorkTaskSeries> workTaskSeriesSet) {
        Stream<WorkTaskSeriesResourceRequirementItem> flatStreamFromSet = getFlatStreamFromSet(workTaskSeriesSet);
        return flatStreamFromSet.map(this::fulfullRequirement).toList();
    }

    private static @NotNull Stream<WorkTaskSeriesResourceRequirementItem> getFlatStreamFromSet(Set<WorkTaskSeries> workTaskSeriesSet) {
        return workTaskSeriesSet.stream().map(WorkTaskSeries::getWorkTaskSeriesResourceRequirementItems)
                .flatMap(Collection::stream);
    }

    private WorkTaskSeriesResourceRequirementItemDto fulfullRequirement(WorkTaskSeriesResourceRequirementItem workTaskSeriesResourceRequirementItem) {
        AssetRoleType assetRoleType = workTaskSeriesResourceRequirementItem.getAssetRoleType();
        ProviderRoleType providerRoleType = workTaskSeriesResourceRequirementItem.getProviderRoleType();
        WorkTaskType workTaskType = workTaskSeriesResourceRequirementItem.getWorkTaskSeries().getWorkTaskType();
        if (assetRoleType != null) {
            workTaskType.getAssetRoleTypeWorkTaskTypeSuitabilities()
                    .stream()
                    .filter(assetRoleTypeWorkTaskTypeSuitability -> assetRoleTypeWorkTaskTypeSuitability.getAssetRoleType().equals(assetRoleType))
                    .max(Comparator.comparing(AssetRoleTypeWorkTaskTypeSuitability::getRating))
                    .map(AssetRoleTypeWorkTaskTypeSuitability::getAsset)
                    .flatMap(asset -> asset.getAssetRole(assetRoleType))
                    .ifPresent(workTaskSeriesResourceRequirementItem::setAssetRoleFulfillment);
        }
        if (providerRoleType != null) {
            workTaskType.getProviderRoleTypeWorkTaskTypeSuitabilities()
                    .stream()
                    .filter(providerRoleTypeWorkTaskTypeSuitability -> providerRoleTypeWorkTaskTypeSuitability.getProviderRoleType().equals(providerRoleType))
                    .max(Comparator.comparing(ProviderRoleTypeWorkTaskTypeSuitability::getRating))
                    .map(ProviderRoleTypeWorkTaskTypeSuitability::getParty)
                    .flatMap(party -> party.getProviderRole(providerRoleType))
                    .ifPresent(workTaskSeriesResourceRequirementItem::setProviderRoleFulfillment);
        }
        return WorkTaskSeriesResourceRequirementItemDto.extract(workTaskSeriesResourceRequirementItem);
    }


}
