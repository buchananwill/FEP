package com.futuredyme.Sandbox.GeneratorsV2;

import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Sandbox.CycleModelGenerator;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanGroupRepository;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

public class CycleSubspanGroupGenerator {
    public static List<CycleSubspanGroup> generateContiguousCycleSubspanGroups(Cycle cycle, Set<LocalTime> exceptionTimes, CycleSubspanGroupRepository cycleSubspanGroupRepository, CycleSubspanRepository cycleSubspanRepository, Set<Integer> validCycleSubspanGroupSizes) {
        Function<List<CycleSubspan>, Boolean> continuousLessonCalculator = CycleModelGenerator.getContinuousLessonCalculator(cycle, exceptionTimes);
        List<CycleSubspan> allCycleSubspans = new ArrayList<>(cycle.getCycleSubSpans());
        allCycleSubspans.sort(CycleSubspan::compareTo);

        List<CycleSubspanGroup> list = new ArrayList<>();
        for (Integer size : validCycleSubspanGroupSizes) {
            int bound = allCycleSubspans.size() - size + 1;
            for (int i = 0; i < bound; i++) {
                List<CycleSubspan> currentSubsetOfSubspansToCheckForMakingIntoGroup = allCycleSubspans.subList(i, i + size);
                if (continuousLessonCalculator.apply(currentSubsetOfSubspansToCheckForMakingIntoGroup)) {
                    CycleSubspanGroup cycleSubspanGroup = CycleSubspanGroup.createCycleSubspanGroup(currentSubsetOfSubspansToCheckForMakingIntoGroup, cycleSubspanGroupRepository);
                    list.add(cycleSubspanGroup);
                }
            }
        }
        return list;
    }
}
