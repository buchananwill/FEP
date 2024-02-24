package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Data.Generic.Time.CycleSubspan;
import jakarta.validation.constraints.PositiveOrZero;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.time.LocalTime;

/**
 * DTO for {@link CycleSubspan}
 */
@GenerateZodSchema
@JsonIgnoreProperties(ignoreUnknown = true)
public record CycleSubspanDto(Integer id,
                              LocalTime start,
                              LocalTime end,
                              @PositiveOrZero int zeroIndexedCycleDay) implements Serializable {
    public static CycleSubspanDto extract(CycleSubspan cycleSubspan) {
        return new CycleSubspanDto(
                cycleSubspan.getId(),
                cycleSubspan.getStartTime(),
                cycleSubspan.getEndTime(),
                cycleSubspan.getZeroIndexedCycleDay()
        );
    }
}