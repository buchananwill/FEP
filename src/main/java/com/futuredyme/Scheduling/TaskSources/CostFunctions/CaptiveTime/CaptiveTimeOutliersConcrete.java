package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Entities.Time.CycleSlice;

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

    private final Map<Integer, List<OutlierPair>> outlierPairsByOverlapCount;

    private final Map<Integer, List<ConcurrencySlice>> cycleDayToStartTimeToCycleSliceMap;

    public CaptiveTimeOutliersConcrete(Map<Integer, List<OutlierPair>> outlierPairsByOverlapCount, Map<Integer, List<ConcurrencySlice>> cycleDayToOverlapSliceListMap) {
        this.outlierPairsByOverlapCount = outlierPairsByOverlapCount;
        this.cycleDayToStartTimeToCycleSliceMap = cycleDayToOverlapSliceListMap;
    }

    @Override
    public Duration computeCaptiveTimeDelta(CycleSlice cycleSlice) {
        List<ConcurrencySlice> overlappingSlicesCouldBeNull = getOverlappingSlicesCouldBeNull(cycleSlice);
        return compareCycleSubspanWithOutliers(cycleSlice, overlappingSlicesCouldBeNull);
    }



    private Duration compareCycleSubspanWithOutliers(CycleSlice cycleSlice, List<ConcurrencySlice> concurrencySlices) {
        int outlierCount = concurrencySlices == null ? 0 : concurrencySlices.stream().mapToInt(ConcurrencySlice::getConcurrencyCount).max().orElse(0);
        if (outlierCount >= getMaxOutlierPairsCount(cycleSlice.getCycleDay())) return Duration.between(cycleSlice.getStartTime(), cycleSlice.getEndTime());
        List<OutlierPair> comparableOutliers = outlierPairsByOverlapCount.get(cycleSlice.getCycleDay()).subList(0, outlierCount+1);
        /*
        * TODO :
        *  1. Figure out how to filter out the equal concurrency outliers which overlap (therefore couldn't be combined),
        *  2. and establish whether the remaining narrowest outlier pair would need to be enlarged.
        * */

        Duration deltaOutlierStart = comparableOutliers.stream()
                .map(OutlierPair::earliest)
                .filter(csg1 -> !csg1.overlaps(cycleSlice))
                .max(Comparator.comparing(CycleSlice::getStartTime))
                .map(CycleSlice::getStartTime)
                .map(prevOutlierStart -> prevOutlierStart.isAfter(cycleSlice.getStartTime()) ? Duration.between(cycleSlice.getStartTime(), prevOutlierStart) : Duration.ZERO)
                .orElse(Duration.ZERO);
        Duration deltaOutlierEnd = comparableOutliers.stream()
                .map(OutlierPair::latest)
                .filter(slice -> !slice.overlaps(cycleSlice))
                .min(Comparator.comparing(CycleSlice::getEndTime))
                .map(CycleSlice::getEndTime)
                .map(prevOutlierEnd -> prevOutlierEnd.isBefore(cycleSlice.getEndTime()) ? Duration.between(prevOutlierEnd, cycleSlice.getEndTime()) : Duration.ZERO)
                .orElse(Duration.ZERO);
        return deltaOutlierStart.plus(deltaOutlierEnd);

    }

    private int getMaxOutlierPairsCount(int cycleDay) {
        return outlierPairsByOverlapCount.getOrDefault(cycleDay, new ArrayList<>()).size();
    }

    private List<ConcurrencySlice> getOverlappingSlicesCouldBeNull(CycleSlice cycleSlice) {
        List<ConcurrencySlice> dayMap = getDayMap(cycleSlice.getCycleDay());
        if (dayMap == null) return null;
        return dayMap.stream().
                filter(value -> value.overlaps(cycleSlice))
                .toList();
    }

    @Override
    public String toString() {
        return "CaptiveTimeOutliersConcrete{" +
                "outlierPairsByOverlapCount=" + outlierPairsByOverlapCount +
                ", cycleDayToStartTimeToCycleSliceMap=" + cycleDayToStartTimeToCycleSliceMap +
                '}';
    }

    private List<ConcurrencySlice> getDayMap(int cycleDay) {
        return cycleDayToStartTimeToCycleSliceMap.get(cycleDay);
    }
}
