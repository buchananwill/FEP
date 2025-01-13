package com.futuredyme.Dto.Time.Creation;

import java.time.DayOfWeek;
import java.util.List;

public record CycleInitWithCycleSubspanDefinitions(DayOfWeek cycleDayZero, List<CycleSubspanDefinitionDto> cycleSubspanDefinitions) {
}
