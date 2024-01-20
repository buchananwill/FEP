package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspan;
import jakarta.validation.constraints.PositiveOrZero;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * DTO for {@link CycleSubspan}
 */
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