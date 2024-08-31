package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Entities.Time.CycleSlice;
import com.futuredyme.Entities.Time.CycleSubspanGroup;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;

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

    private final Map<Integer, List<OverlapSlice>> cycleDayToStartTimeToCycleSliceMap;

    @Override
    public Duration computeCaptiveTimeDelta(CycleSubspanGroup cycleSubspanGroup) {
        return computeCaptiveTimeDeltaFromCycleSlice(cycleSubspanGroup);
    }

    public Duration computeCaptiveTimeDeltaFromCycleSlice(CycleSlice cycleSlice) {
        List<OverlapSlice> cycleSubspanGroups = getOverlappingSlicesCouldBeNull(cycleSlice);
        return compareCycleSubspanWithOutliers(cycleSlice, cycleSubspanGroups);
    }

    private Duration compareCycleSubspanWithOutliers(CycleSlice cycleSubspanGroup, List<OverlapSlice> overlapSlices) {
        int outlierCount = overlapSlices == null ? 0 : overlapSlices.stream().mapToInt(OverlapSlice::getOverlapCount).max().orElse(0);
        if (outlierCount >= getHighestOverlapCount()) return Duration.between(cycleSubspanGroup.getStartTime(), cycleSubspanGroup.getEndTime());
        Set<OutlierPair> comparableOutliers = outlierPairsByOverlapCount.get(outlierCount);
        /*
        * TODO :
        *  1. Figure out how to filter out the equal concurrency outliers which overlap (therefore couldn't be combined),
        *  2. and establish whether the remaining narrowest outlier pair would need to be enlarged.
        * */
        Function<CycleSlice, LocalTime> startTimeRef = CycleSlice::getStartTime;
        Function<OutlierPair, CycleSlice> outlierRefEarliest = OutlierPair::earliest;
        Comparator<CycleSlice> latestStartComparatorForMax = Comparator.comparing(CycleSlice::getStartTime);
        Function<CycleSlice, LocalTime> endTimeRef = CycleSlice::getStartTime;
        Function<OutlierPair, CycleSlice> outlierRefLatest = OutlierPair::earliest;
        Comparator<CycleSlice> earliestEndComparatorForMax = Comparator.comparing(CycleSlice::getEndTime).reversed();

        Duration deltaOutlierStart = getDeltaOutlier(cycleSubspanGroup, comparableOutliers, outlierRefEarliest, latestStartComparatorForMax, startTimeRef);
        Duration deltaOutlierEnd = getDeltaOutlier(cycleSubspanGroup, comparableOutliers, outlierRefLatest, earliestEndComparatorForMax, endTimeRef);
        return deltaOutlierStart.plus(deltaOutlierEnd);

    }

    private static Duration getDeltaOutlier(CycleSlice cycleSubspanGroup, Set<OutlierPair> comparableOutliers, Function<OutlierPair, CycleSlice> outlierRef, Comparator<CycleSlice> csgComparator, Function<CycleSlice, LocalTime> startTimeRef) {
        return comparableOutliers.stream()
                .map(outlierRef)
                .filter(csg -> !csg.overlaps(cycleSubspanGroup))
                .max(csgComparator)
                .map(startTimeRef)
                .map(prevOutlierStart -> prevOutlierStart.isAfter(startTimeRef.apply(cycleSubspanGroup)) ? Duration.between(startTimeRef.apply(cycleSubspanGroup), prevOutlierStart) : Duration.ZERO)
                .orElse(Duration.ZERO);
    }

    private int getHighestOverlapCount() {
        return outlierPairsByOverlapCount.size();
    }


    private List<OverlapSlice> getOverlappingSlicesCouldBeNull(CycleSlice cycleSlice) {
        List<OverlapSlice> dayMap = getDayMap(cycleSlice.getCycleDay());
        if (dayMap == null) return null;
        return dayMap.stream().
                filter(value -> value.overlaps(cycleSlice))
                .toList();
    }

    private List<OverlapSlice> getDayMap(int cycleDay) {
        return cycleDayToStartTimeToCycleSliceMap.get(cycleDay);
    }

    public CaptiveTimeOutliersConcrete(List<Set<OutlierPair>> outlierPairsByOverlapCount, Map<Integer, List<OverlapSlice>> cycleDayToOverlapSliceListMap) {
        this.outlierPairsByOverlapCount = outlierPairsByOverlapCount;
        this.cycleDayToStartTimeToCycleSliceMap = cycleDayToOverlapSliceListMap;
    }
}
