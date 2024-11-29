package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Roles.ResourceWithAvailability;
import com.futuredyme.EntityViews.ResourceRequirementItemWithClassification;
import com.futuredyme.EntityViews.ResourceRoleSuitability;
import lombok.Getter;

import java.util.*;

public class ScheduleBuildConstraintsCache {

    @Getter
    private final Map<Integer, List<ResourceRoleSuitability>> workTaskTypeIndexToSuitabilityListMap;

    @Getter
    private final Map<Long, ResourceWithAvailability> resourceIdToResourceMap;

    @Getter
    private final Map<Integer, List<ResourceRequirementItemWithClassification>> workTaskTypeIndexToRequirementListMap;

    public ScheduleBuildConstraintsCache(Map<Integer, List<ResourceRoleSuitability>> workTaskTypeIndexToSuitabilityListMap, Map<Long, ResourceWithAvailability> resourceIdToResourceMap, Map<Integer, List<ResourceRequirementItemWithClassification>> workTaskTypeIndexToRequirementListMap) {
        this.workTaskTypeIndexToSuitabilityListMap = Map.copyOf(workTaskTypeIndexToSuitabilityListMap);
        this.resourceIdToResourceMap = resourceIdToResourceMap;
        this.workTaskTypeIndexToRequirementListMap = workTaskTypeIndexToRequirementListMap;
    }


    public List<ResourceRoleSuitability> getSuitabilityList(Collection<Integer> workTaskTypeIndexList) {
        return workTaskTypeIndexList
                .stream()
                .map(workTaskTypeIndexToSuitabilityListMap::get)
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .toList();
    }

    public List<ResourceRequirementItemWithClassification> getRequirementList(Collection<Integer> workTaskTypeIndexCollection) {
        return workTaskTypeIndexCollection.stream().map(workTaskTypeIndexToRequirementListMap::get).filter(Objects::nonNull).flatMap(Collection::stream).toList();
    }
}
