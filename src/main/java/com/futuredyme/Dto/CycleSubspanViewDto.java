package com.futuredyme.Dto;

import com.futuredyme.EntityViews.time.CycleSubspanView;

import java.io.Serializable;
import java.time.LocalTime;

/**
 * DTO for {@link CycleSubspanView}
 */
public record CycleSubspanViewDto(
        Long id,
        LocalTime startTime,
        LocalTime endTime,
        String name,
        Integer zeroIndexedCycleDay
) implements Serializable {
}