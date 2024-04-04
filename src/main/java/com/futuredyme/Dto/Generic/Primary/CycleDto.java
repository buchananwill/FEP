package com.futuredyme.Dto.Generic.Primary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Dto.Generic.Secondary.CycleSubspanDto;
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