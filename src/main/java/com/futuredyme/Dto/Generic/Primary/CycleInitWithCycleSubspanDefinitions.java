package com.futuredyme.Dto.Generic.Primary;

import com.futuredyme.Dto.CycleSubspanDefinitionDto;

import java.time.DayOfWeek;
import java.util.List;

public record CycleInitWithCycleSubspanDefinitions(DayOfWeek cycleDayZero, List<CycleSubspanDefinitionDto> cycleSubspanDefinitions) {
}
