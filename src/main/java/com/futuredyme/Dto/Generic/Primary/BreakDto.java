package com.futuredyme.Dto.Generic.Primary;

import java.time.LocalTime;

public record BreakDto(
        LocalTime startTime,
        LocalTime endTime
) {
}
