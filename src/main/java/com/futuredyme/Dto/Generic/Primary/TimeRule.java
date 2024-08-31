package com.futuredyme.Dto.Generic.Primary;

import java.time.LocalTime;
import java.util.Map;

public record TimeRule(
        LocalTime defaultTime,
        Map<Integer, LocalTime> exceptions
) {
}
