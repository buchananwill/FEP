package com.futuredyme.Sandbox.GeneratorsV2;

import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Sandbox.CycleModelGenerator;

import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.IntStream;

public class CycleSubspanGroupGenerator {
    public static List<CycleSubspanGroup> generateContiguousCycleSubspanGroups(Cycle cycle, Set<LocalTime> exceptionTimes) {
        Function<List<CycleSubspan>, Boolean> continuousLessonCalculator = CycleModelGenerator.getContinuousLessonCalculator(cycle, exceptionTimes);


        return cycle.getValidCycleSubspanGroupSizes().stream()
                .flatMap(size -> IntStream.range(0, cycle.getCycleSubSpans().size() - size + 1)
                        .mapToObj(i -> cycle.getCycleSubSpans().subList(i, i + size))
                        .filter(continuousLessonCalculator::apply)
                        .map(CycleSubspanGroup::new))
                .toList();
    }
}
