package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Roles.ResourceWithAvailability;
import com.futuredyme.EntityViews.ResourceRequirementItemWithClassification;
import com.futuredyme.EntityViews.ResourceRoleSuitability;

import java.util.*;

public class ScheduleBuildConstraintsCache<T> {

    private final Map<Long, List<ResourceRoleSuitability<T>>> workTaskTypeIdToSuitabilityListMap;

    private final Map<Long, ResourceWithAvailability<T>> resourceIdToResourceMap;

    private final Map<Long, List<ResourceRequirementItemWithClassification<T>>> workTaskTypeIdToRequirementListMap;

    public ScheduleBuildConstraintsCache(Map<Long, List<ResourceRoleSuitability<T>>> workTaskTypeIdToSuitabilityListMap, Map<Long, ResourceWithAvailability<T>> resourceIdToResourceMap, Map<Long, List<ResourceRequirementItemWithClassification<T>>> workTaskTypeIdToRequirementListMap) {
        this.workTaskTypeIdToSuitabilityListMap = Map.copyOf(workTaskTypeIdToSuitabilityListMap);
        this.resourceIdToResourceMap = resourceIdToResourceMap;
        this.workTaskTypeIdToRequirementListMap = workTaskTypeIdToRequirementListMap;
    }


    public List<ResourceRoleSuitability<T>> getSuitabilityList(Set<Long> workTaskTypeIdList) {
        return workTaskTypeIdList
                .stream()
                .map(workTaskTypeIdToSuitabilityListMap::get)
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .toList();
    }

    public List<ResourceRequirementItemWithClassification<T>> getRequirementList(Set<Long> workTaskTypeIdSet) {
        return workTaskTypeIdSet.stream().map(workTaskTypeIdToRequirementListMap::get).filter(Objects::nonNull).flatMap(Collection::stream).toList();
    }
}
