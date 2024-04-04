package com.futuredyme.ServiceLayers.Dto.Generic.Primary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Data.Generic.Time.Cycle;
import com.futuredyme.ServiceLayers.Dto.Generic.Secondary.CycleSubspanDto;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.util.List;

/**
 * DTO for {@link Cycle}
 */
@GenerateZodSchema
@JsonIgnoreProperties(ignoreUnknown = true)
public record CycleDto(Long id,
                       List<CycleSubspanDto> cycleSubspans,
                       int cycleLengthInDays,
                       DayOfWeek cycleDayZero
) implements Serializable {
}