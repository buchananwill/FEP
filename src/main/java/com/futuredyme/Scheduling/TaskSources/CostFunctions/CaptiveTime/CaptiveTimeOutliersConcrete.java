package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;

import java.time.Duration;
import java.util.*;

/**
 * Needs to answer in the following way:
 * 1. Does the cycleSubspanGroup overlap any existing CSGs?
 *      if no -> return increase in earliest + increase in latest.
 * 2. Does the CSG overlap create a new maximum concurrency?
 *      if yes -> return duration of CSG. DONE
 *      if no ->
 *          i. find the other groups of overlapping outliers with equal or greater number of overlaps.
 *          ii. For the end use the earliest finish, for the beginning the latest start.
 *          iii. Return the outlier delta relative to this pair of CSGs
 * */
public class CaptiveTimeOutliersConcrete implements CaptiveTimeOutliers{

    private final List<Set<OutlierPair>> outlierPairsByOverlapCount;

    private final Map<Integer, Map<CycleSubspan, Set<CycleSubspanGroup>>> zeroIndexedCycleDayCycleSubspanToGroupMap;

    private CycleSubspanGroup earliestCycleSubspanGroup;

    private CycleSubspanGroup latestCycleSubspanGroup;

    private CycleSubspanGroup earliestOverlappingCycleSubspanGroup;

    private CycleSubspanGroup latestOverlappingCycleSubspanGroup;

    @Override
    public Duration computeCaptiveTimeDelta(CycleSubspanGroup cycleSubspanGroup) {
        List<Set<CycleSubspanGroup>> cycleSubspanGroups = getOverlappingGroupsCouldBeNull(cycleSubspanGroup);
        return compareCycleSubspanWithOutliers(cycleSubspanGroup, cycleSubspanGroups);
    }

    private Duration compareCycleSubspanWithOutliers(CycleSubspanGroup cycleSubspanGroup, List<Set<CycleSubspanGroup>> cycleSubspanGroups) {
        int outlierCount = cycleSubspanGroups == null ? 0 : cycleSubspanGroups.stream().mapToInt(Set::size).max().orElse(0);
        if (outlierCount >= getHighestOverlapCount()) return Duration.between(cycleSubspanGroup.getStartTime(), cycleSubspanGroup.getEndTime());
        Set<OutlierPair> comparableOutliers = outlierPairsByOverlapCount.get(outlierCount);
        /*
        * TODO :
        *  1. Figure out how to filter out the equal concurrency outliers which overlap (therefore couldn't be combined),
        *  2. and establish whether the remaining narrowest outlier pair would need to be enlarged.
        * */

    }

    private int getHighestOverlapCount() {
        return outlierPairsByOverlapCount.size();
    }


    private List<Set<CycleSubspanGroup>> getOverlappingGroupsCouldBeNull(CycleSubspanGroup cycleSubspanGroup) {
        Map<CycleSubspan, Set<CycleSubspanGroup>> dayMap = getDayMap(cycleSubspanGroup.getCycleDay());
        if (dayMap == null) return null;
        return cycleSubspanGroup.getCycleSubSpans().stream()
                .map(dayMap::get)
                .filter(Objects::nonNull)
                .toList();
    }

    private Map<CycleSubspan,Set<CycleSubspanGroup>> getDayMap(int cycleDay) {
        return zeroIndexedCycleDayCycleSubspanToGroupMap.get(cycleDay);
    }

    public CaptiveTimeOutliersConcrete(List<Set<OutlierPair>> outlierPairsByOverlapCount, Map<Integer, Map<CycleSubspan, Set<CycleSubspanGroup>>> zeroIndexedCycleDayCycleSubspanToGroupBiMap) {
        this.outlierPairsByOverlapCount = outlierPairsByOverlapCount;
        this.zeroIndexedCycleDayCycleSubspanToGroupMap = zeroIndexedCycleDayCycleSubspanToGroupBiMap;
    }
}
