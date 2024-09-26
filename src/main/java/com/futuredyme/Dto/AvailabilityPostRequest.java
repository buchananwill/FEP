package com.futuredyme.Dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.javatozod.GenerateZodSchema;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@GenerateZodSchema
public record AvailabilityPostRequest(
        DayOfWeek day,
        @JsonFormat(pattern = HOURS_MINUTES_SECONDS)
        @Schema(type = "string", format = "time", example = "10:20:00")
        LocalTime startTime,
        @JsonFormat(pattern = HOURS_MINUTES_SECONDS)
        @Schema(type = "string", format = "time", example = "11:00:00")
        LocalTime endTime,
        @Min(value = 1, message = "Please provide exactly one role type")
        @Max(value = 1, message = "Please provide exactly one role type")
        List<String> roleTypeNames,
        AvailabilityCode availabilityCode
) {
        public static final String HOURS_MINUTES_SECONDS = "HH:mm:ss";
}
