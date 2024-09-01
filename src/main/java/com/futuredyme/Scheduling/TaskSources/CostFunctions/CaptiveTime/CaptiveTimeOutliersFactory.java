package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Entities.Time.CycleSlice;

import java.util.*;
import java.util.stream.Collectors;

public class CaptiveTimeOutliersFactory {

    public static CaptiveTimeOutliers create(List<CycleSlice> cycleSliceList) {
        List<CycleSlice> cycleSliceArrayList = new ArrayList<>(cycleSliceList);
        cycleSliceArrayList.sort(CycleSlice.comparator());
        Map<Integer, List<CycleSlice>> cycleDayToSliceList = cycleSliceArrayList.stream().collect(Collectors.groupingBy(CycleSlice::getCycleDay));

        Map<Integer, List<ConcurrencySlice>> cycleDayToConcurrencySliceMap = new HashMap<>();
        Map<Integer, List<OutlierPair>> outlierPairMap = new HashMap<>();

        for (Integer cycleDayIndex : cycleDayToSliceList.keySet()) {
            List<CycleSlice> cycleSlices = cycleDayToSliceList.get(cycleDayIndex);
            List<ConcurrencySlice> concurrencySlices = ConcurrencySliceFactory.create(cycleSlices);
            cycleDayToConcurrencySliceMap.put(cycleDayIndex, concurrencySlices);
            Deque<CycleSlice> sliceArrayDeque = new ArrayDeque<>(cycleSlices);
            CycleSlice earliestConcurrencySlice = sliceArrayDeque.pollFirst();
            CycleSlice latestConcurrencySlice = sliceArrayDeque.isEmpty() ? earliestConcurrencySlice : sliceArrayDeque.pollLast();
            List<OutlierPair> outlierPairList = outlierPairMap.computeIfAbsent(cycleDayIndex, k -> new ArrayList<>());
            outlierPairList.add(new OutlierPair(earliestConcurrencySlice, latestConcurrencySlice));
            // TODO: extract the max concurrency from the concurrencySlice list, and keep adding Outlier Pairs until we have this number.

        }

        return new CaptiveTimeOutliersConcrete(
                outlierPairMap,
                cycleDayToConcurrencySliceMap
        );
    }

}
