package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Roles.ResourceWithAvailability;
import com.futuredyme.EntityViews.ResourceRequirementItemWithClassification;
import com.futuredyme.EntityViews.ResourceRoleSuitability;

import java.util.*;

public class ScheduleBuildConstraintsCache<T> {

    private final Map<Integer, List<ResourceRoleSuitability<T>>> workTaskTypeIndexToSuitabilityListMap;

    private final Map<Long, ResourceWithAvailability<T>> resourceIdToResourceMap;

    private final Map<Integer, List<ResourceRequirementItemWithClassification<T>>> workTaskTypeIdToRequirementListMap;

    public ScheduleBuildConstraintsCache(Map<Integer, List<ResourceRoleSuitability<T>>> workTaskTypeIndexToSuitabilityListMap, Map<Long, ResourceWithAvailability<T>> resourceIdToResourceMap, Map<Integer, List<ResourceRequirementItemWithClassification<T>>> workTaskTypeIndexToRequirementListMap) {
        this.workTaskTypeIndexToSuitabilityListMap = Map.copyOf(workTaskTypeIndexToSuitabilityListMap);
        this.resourceIdToResourceMap = resourceIdToResourceMap;
        this.workTaskTypeIdToRequirementListMap = workTaskTypeIndexToRequirementListMap;
    }


    public List<ResourceRoleSuitability<T>> getSuitabilityList(Set<Integer> workTaskTypeIndexList) {
        return workTaskTypeIndexList
                .stream()
                .map(workTaskTypeIndexToSuitabilityListMap::get)
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .toList();
    }

    public List<ResourceRequirementItemWithClassification<T>> getRequirementList(Set<Integer> workTaskTypeIdSet) {
        return workTaskTypeIdSet.stream().map(workTaskTypeIdToRequirementListMap::get).filter(Objects::nonNull).flatMap(Collection::stream).toList();
    }
}
