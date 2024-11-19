package com.futuredyme.Dto;



import java.util.List;


public record ScheduleParametersDto(
        AutoBuildParametersDto autoBuildParametersDto,
        List<String> costParameters
) {
}
