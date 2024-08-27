package com.futuredyme.Dto;

import com.futuredyme.Entities.Roles.AvailabilityCode;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public record AvailabilityPostRequest(
        DayOfWeek day,
        LocalTime startTime,
        LocalTime endTime,
        List<String> roleTypeNames,
        AvailabilityCode availabilityCode
) {
}
