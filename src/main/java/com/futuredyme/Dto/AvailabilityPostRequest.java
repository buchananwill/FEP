package com.futuredyme.Dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;


import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;


public record AvailabilityPostRequest(
        DayOfWeek day,
        @JsonFormat(pattern = HOURS_MINUTES_SECONDS)
        LocalTime startTime,
        @JsonFormat(pattern = HOURS_MINUTES_SECONDS)
        LocalTime endTime,
        @Min(value = 1, message = "Please provide exactly one role type")
        @Max(value = 1, message = "Please provide exactly one role type")
        List<String> roleTypeNames,
        AvailabilityCode availabilityCode
) {
        public static final String HOURS_MINUTES_SECONDS = "HH:mm:ss";
}
