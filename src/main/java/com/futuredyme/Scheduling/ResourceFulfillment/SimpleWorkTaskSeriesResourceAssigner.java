package com.futuredyme.Scheduling.ResourceFulfillment;

import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTypeSuitability;
import com.futuredyme.Entities.Roles.Asset.ResourceRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTypeSuitability;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTask;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskResourceRequirementItem;
import com.futuredyme.Dto.WorkTaskResourceRequirementItemDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import com.futuredyme.Entities.Time.CycleSubspan;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SimpleWorkTaskSeriesResourceAssigner implements WorkTaskSeriesResourceAssigner {


    @Override
    public List<WorkTaskResourceRequirementItemDto> assignFulfillments(Set<WorkTask> workTaskSet) {
        Stream<WorkTaskResourceRequirementItem> flatStreamFromSet = getFlatStreamFromSet(workTaskSet);
        return flatStreamFromSet.map(this::fulfullRequirement).toList();
    }

    private static @NotNull Stream<WorkTaskResourceRequirementItem> getFlatStreamFromSet(Set<WorkTask> workTaskSet) {
        return workTaskSet.stream().map(WorkTask::getWorkTaskResourceRequirementItems)
                .flatMap(Collection::stream);
    }

    private WorkTaskResourceRequirementItemDto fulfullRequirement(WorkTaskResourceRequirementItem workTaskResourceRequirementItem) {
        AssetRoleType assetRoleType = workTaskResourceRequirementItem.getAssetRoleType();
        ProviderRoleType providerRoleType = workTaskResourceRequirementItem.getProviderRoleType();
        WorkType workType = workTaskResourceRequirementItem.getWorkTaskSeries().getWorkType();
        if (assetRoleType != null) {
            workType.getAssetRoleTypeWorkTypeSuitabilities()
                    .stream()
                    .filter(assetRoleTypeWorkTypeSuitability -> assetRoleTypeWorkTypeSuitability.getAssetRoleType().equals(assetRoleType))
                    .sorted(Comparator.comparing(AssetRoleTypeWorkTypeSuitability::getRating).reversed())
                    .map(AssetRoleTypeWorkTypeSuitability::getAsset)
                    .map(asset -> asset.getAssetRole(assetRoleType))
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .filter(assetRole -> this.checkIsAvailable(assetRole, workTaskResourceRequirementItem))
                    .findFirst()
                    .ifPresent(workTaskResourceRequirementItem::setAssetRoleFulfillment);
        }
        if (providerRoleType != null) {
            workType.getProviderRoleTypeWorkTypeSuitabilities()
                    .stream()
                    .filter(providerRoleTypeWorkTypeSuitability -> providerRoleTypeWorkTypeSuitability.getProviderRoleType().equals(providerRoleType))
                    .sorted(Comparator.comparing(ProviderRoleTypeWorkTypeSuitability::getRating).reversed())
                    .map(ProviderRoleTypeWorkTypeSuitability::getParty)
                    .map(party -> party.getProviderRole(providerRoleType))
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .filter(providerRole -> this.checkIsAvailable(providerRole, workTaskResourceRequirementItem))
                    .findFirst()
                    .ifPresent(workTaskResourceRequirementItem::setProviderRoleFulfillment);
        }
        return WorkTaskResourceRequirementItemDto.extract(workTaskResourceRequirementItem);
    }

    private boolean checkIsAvailable(ResourceRole resourceRole, WorkTaskResourceRequirementItem workTaskResourceRequirementItem) {
        Schedule schedule = workTaskResourceRequirementItem.getSchedule();
        Set<Long> cycleSubspans = workTaskResourceRequirementItem.getWorkTaskSeries().getCycleSubspans().stream().map(CycleSubspan::getId).collect(Collectors.toSet());
        Set<Long> allowableCycleSubspans = resourceRole.getAllowableCycleSubspansIdList();
        Set<Long> cycleSubspanSet = resourceRole.getAllocatedCycleSubspansIdList(schedule);

        boolean anyOverlaps = cycleSubspans.stream().anyMatch(cycleSubspanSet::contains);
        boolean allAvailable = allowableCycleSubspans.containsAll(cycleSubspans);

        return !anyOverlaps && allAvailable;
    }


}
