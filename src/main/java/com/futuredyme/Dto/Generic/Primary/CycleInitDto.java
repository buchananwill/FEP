package com.futuredyme.Dto.Generic.Primary;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;

public record CycleInitDto(
        DayOfWeek startDay,
        Integer durationInWeeks,
        List<Integer> omitDays,
        TimeRule startOfDay,
        TimeRule endOfDay,
        Integer cycleSubspanDuration,
        Map<Integer, List<BreakDto>> breaks,
        List<Integer> groupSizes
) {
}
