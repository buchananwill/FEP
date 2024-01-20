package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.GenericData.Timetables.Models.Cycle;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.CycleSubspanDto;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;

/**
 * DTO for {@link Cycle}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CycleDto(Integer id,
                       List<CycleSubspanDto> cycleSubspans,
                       int cycleLengthInDays,
                       DayOfWeek cycleDayZero
) implements Serializable {
}