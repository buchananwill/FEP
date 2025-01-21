package com.futuredyme.Dto;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.EntityViews.time.CycleSubspansWithIndexAndDayOrdinal;
import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.time.LocalTime;

/**
 * DTO for {@link com.futuredyme.EntityViews.time.CycleSubspansWithIndexAndDayOrdinal}
 */
public record CycleSubspansWithIndexAndDayOrdinalDto(Long id, Long cycleId, Integer zeroIndexedCycleDay,
                                                     LocalTime startTime, LocalTime endTime,
                                                     @Size(max = 255) String name, Short cycleDayZero,
                                                     Long dayOrdinal, Long cycleSubspanIndex) implements Serializable, DtoWrapper<CycleSubspansWithIndexAndDayOrdinal, CycleSubspansWithIndexAndDayOrdinalDto, Long> {
    @Override
    public Long getId() {
        return id;
    }
}