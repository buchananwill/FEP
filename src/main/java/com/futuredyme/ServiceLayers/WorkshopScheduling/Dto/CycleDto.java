package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Data.Generic.Time.Cycle;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.util.List;

/**
 * DTO for {@link Cycle}
 */
@GenerateZodSchema
@JsonIgnoreProperties(ignoreUnknown = true)
public record CycleDto(Integer id,
                       List<CycleSubspanDto> cycleSubspans,
                       int cycleLengthInDays,
                       DayOfWeek cycleDayZero
) implements Serializable {
}