package com.futuredyme.Scheduling.ResourceFulfillment;

import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Roles.Asset.ResourceRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesResourceRequirementItem;
import com.futuredyme.Dto.WorkTaskSeriesResourceRequirementItemDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SimpleWorkTaskSeriesResourceAssigner implements WorkTaskSeriesResourceAssigner {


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
                    .sorted(Comparator.comparing(AssetRoleTypeWorkTaskTypeSuitability::getRating).reversed())
                    .map(AssetRoleTypeWorkTaskTypeSuitability::getAsset)
                    .map(asset -> asset.getAssetRole(assetRoleType))
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .filter(assetRole -> this.checkIsAvailable(assetRole, workTaskSeriesResourceRequirementItem))
                    .findFirst()
                    .ifPresent(workTaskSeriesResourceRequirementItem::setAssetRoleFulfillment);
        }
        if (providerRoleType != null) {
            workTaskType.getProviderRoleTypeWorkTaskTypeSuitabilities()
                    .stream()
                    .filter(providerRoleTypeWorkTaskTypeSuitability -> providerRoleTypeWorkTaskTypeSuitability.getProviderRoleType().equals(providerRoleType))
                    .sorted(Comparator.comparing(ProviderRoleTypeWorkTaskTypeSuitability::getRating).reversed())
                    .map(ProviderRoleTypeWorkTaskTypeSuitability::getParty)
                    .map(party -> party.getProviderRole(providerRoleType))
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .filter(providerRole -> this.checkIsAvailable(providerRole, workTaskSeriesResourceRequirementItem))
                    .findFirst()
                    .ifPresent(workTaskSeriesResourceRequirementItem::setProviderRoleFulfillment);
        }
        return WorkTaskSeriesResourceRequirementItemDto.extract(workTaskSeriesResourceRequirementItem);
    }

    private boolean checkIsAvailable(ResourceRole resourceRole, WorkTaskSeriesResourceRequirementItem workTaskSeriesResourceRequirementItem) {
        Schedule schedule = workTaskSeriesResourceRequirementItem.getSchedule();
        Set<Long> cycleSubspans = workTaskSeriesResourceRequirementItem.getWorkTaskSeries().getCycleSubspans().stream().map(CycleSubspan::getId).collect(Collectors.toSet());
        Set<Long> allowableCycleSubspans = resourceRole.getAllowableCycleSubspansIdList();
        Set<Long> cycleSubspanSet = resourceRole.getAllocatedCycleSubspansIdList(schedule);

        boolean anyOverlaps = cycleSubspans.stream().anyMatch(cycleSubspanSet::contains);
        boolean allAvailable = allowableCycleSubspans.containsAll(cycleSubspans);

        return !anyOverlaps && allAvailable;
    }


}
