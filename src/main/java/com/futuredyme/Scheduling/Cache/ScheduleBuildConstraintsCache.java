package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Roles.ResourceWithAvailability;
import com.futuredyme.EntityViews.ResourceRequirementItemWithClassification;
import com.futuredyme.EntityViews.ResourceRoleSuitability;
import lombok.Getter;

import java.util.*;

public class ScheduleBuildConstraintsCache {

    @Getter
    private final Map<Integer, List<ResourceRoleSuitability>> workTypeIndexToSuitabilityListMap;

    @Getter
    private final Map<Long, ResourceWithAvailability> resourceIdToResourceMap;

    @Getter
    private final Map<Integer, List<ResourceRequirementItemWithClassification>> workTypeIndexToRequirementListMap;

    public ScheduleBuildConstraintsCache(Map<Integer, List<ResourceRoleSuitability>> workTypeIndexToSuitabilityListMap, Map<Long, ResourceWithAvailability> resourceIdToResourceMap, Map<Integer, List<ResourceRequirementItemWithClassification>> workTypeIndexToRequirementListMap) {
        this.workTypeIndexToSuitabilityListMap = Map.copyOf(workTypeIndexToSuitabilityListMap);
        this.resourceIdToResourceMap = resourceIdToResourceMap;
        this.workTypeIndexToRequirementListMap = workTypeIndexToRequirementListMap;
    }


    public List<ResourceRoleSuitability> getSuitabilityList(Collection<Integer> workTypeIndexList) {
        return workTypeIndexList
                .stream()
                .map(workTypeIndexToSuitabilityListMap::get)
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .toList();
    }

    public List<ResourceRequirementItemWithClassification> getRequirementList(Collection<Integer> workTypeIndexCollection) {
        return workTypeIndexCollection.stream().map(workTypeIndexToRequirementListMap::get).filter(Objects::nonNull).flatMap(Collection::stream).toList();
    }
}
