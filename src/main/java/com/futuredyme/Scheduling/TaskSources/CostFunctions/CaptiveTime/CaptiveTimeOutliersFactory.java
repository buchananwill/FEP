package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Entities.Time.CycleSlice;

import java.util.*;
import java.util.stream.Collectors;

public class CaptiveTimeOutliersFactory {

    public static CaptiveTimeOutliers create(List<? extends CycleSlice> cycleSliceList) {
        List<CycleSlice> cycleSliceArrayList = new ArrayList<>(cycleSliceList);
        cycleSliceArrayList.sort(CycleSlice.comparator());
        Map<Integer, List<CycleSlice>> cycleDayToSliceList = cycleSliceArrayList.stream().collect(Collectors.groupingBy(CycleSlice::getCycleDay));

        Map<Integer, List<ConcurrencySlice>> cycleDayToConcurrencySliceMap = new HashMap<>();
        Map<Integer, List<OutlierPair>> outlierPairMap = new HashMap<>();

        for (Integer cycleDayIndex : cycleDayToSliceList.keySet()) {
            List<CycleSlice> cycleSlices = cycleDayToSliceList.get(cycleDayIndex);
            List<ConcurrencySlice> concurrencySlices = ConcurrencySliceFactory.create(cycleSlices);
            cycleDayToConcurrencySliceMap.put(cycleDayIndex, concurrencySlices);
            Deque<ConcurrencySlice> sliceArrayDeque = new ArrayDeque<>(concurrencySlices);
            int maxConcurrencyCount = concurrencySlices.stream().mapToInt(ConcurrencySlice::getConcurrencyCount).max().orElse(0);
            int currentConcurrencyOutlierLevel = 1;
            while (currentConcurrencyOutlierLevel <= maxConcurrencyCount && !sliceArrayDeque.isEmpty()) {
                ConcurrencySlice earliestConcurrencySlice = sliceArrayDeque.pollFirst();
                ConcurrencySlice latestConcurrencySlice = sliceArrayDeque.isEmpty() ? earliestConcurrencySlice : sliceArrayDeque.pollLast();
                while (earliestConcurrencySlice.getConcurrencyCount() < currentConcurrencyOutlierLevel && !sliceArrayDeque.isEmpty()) {
                    earliestConcurrencySlice = sliceArrayDeque.pollFirst();
                }
                while (latestConcurrencySlice.getConcurrencyCount() < currentConcurrencyOutlierLevel && !sliceArrayDeque.isEmpty()) {
                    latestConcurrencySlice = sliceArrayDeque.pollLast();
                }
                List<OutlierPair> outlierPairList = outlierPairMap.computeIfAbsent(cycleDayIndex, k -> new ArrayList<>());
                outlierPairList.add(new OutlierPair(earliestConcurrencySlice, latestConcurrencySlice));
                currentConcurrencyOutlierLevel++;
            }
        }

        return new CaptiveTimeOutliersConcrete(
                outlierPairMap,
                cycleDayToConcurrencySliceMap
        );
    }

}
