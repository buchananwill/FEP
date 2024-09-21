package com.futuredyme.Dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import io.swagger.v3.oas.annotations.media.Schema;
import org.javatozod.GenerateZodSchema;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@GenerateZodSchema
public record AvailabilityPostRequest(
        DayOfWeek day,
        @JsonFormat(pattern = "HH:mm")
        @Schema(type = "string", format = "time", example = "10:20")
        LocalTime startTime,
        @JsonFormat(pattern = "HH:mm")
        @Schema(type = "string", format = "time", example = "11:00")
        LocalTime endTime,
        List<String> roleTypeNames,
        AvailabilityCode availabilityCode
) {
}
