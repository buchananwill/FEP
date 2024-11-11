package com.futuredyme.Dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import io.swagger.v3.oas.annotations.media.Schema;
import org.javatozod.GenerateZodSchema;

import java.time.DayOfWeek;
import java.time.LocalTime;

@GenerateZodSchema
public record AvailabilitySummaryDto(
        DayOfWeek day,
        @JsonFormat(pattern = HOURS_MINUTES_SECONDS)
        @Schema(type = "string", format = "time", example = "10:20:00")
        LocalTime startTime,
        @JsonFormat(pattern = HOURS_MINUTES_SECONDS)
        @Schema(type = "string", format = "time", example = "11:00:00")
        LocalTime endTime,
        String roleTypeName,
        AvailabilityCode availabilityCode
) {
        public static final String HOURS_MINUTES_SECONDS = "HH:mm:ss";
}
