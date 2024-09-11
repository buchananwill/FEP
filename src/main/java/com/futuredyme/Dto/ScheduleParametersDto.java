package com.futuredyme.Dto;

import org.javatozod.GenerateZodSchema;

import java.util.List;

@GenerateZodSchema
public record ScheduleParametersDto(
        AutoBuildParametersDto autoBuildParametersDto,
        List<String> costParameters
) {
}
