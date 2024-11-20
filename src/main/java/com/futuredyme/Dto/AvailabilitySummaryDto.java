package com.futuredyme.Dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.futuredyme.Entities.Roles.AvailabilityCode;

import java.time.DayOfWeek;
import java.time.LocalTime;


public record AvailabilitySummaryDto(
        DayOfWeek day,
        @JsonFormat(pattern = HOURS_MINUTES_SECONDS)
        LocalTime startTime,
        @JsonFormat(pattern = HOURS_MINUTES_SECONDS)
        LocalTime endTime,
        String roleTypeName,
        AvailabilityCode availabilityCode
) {
        public static final String HOURS_MINUTES_SECONDS = "HH:mm:ss";
}
