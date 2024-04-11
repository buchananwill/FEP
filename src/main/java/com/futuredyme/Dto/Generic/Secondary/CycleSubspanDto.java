package com.futuredyme.Dto.Generic.Secondary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Time.CycleSubspan;
import jakarta.validation.constraints.PositiveOrZero;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.time.LocalTime;

/**
 * DTO for {@link CycleSubspan}
 */
@GenerateZodSchema
@JsonIgnoreProperties(ignoreUnknown = true)
public record CycleSubspanDto(Long id,
                              LocalTime start,
                              LocalTime end,
                              @PositiveOrZero int zeroIndexedCycleDay) implements Serializable, DtoWrapper<CycleSubspan, CycleSubspanDto, Long> {
    public static CycleSubspanDto extract(CycleSubspan cycleSubspan) {
        return new CycleSubspanDto(
                cycleSubspan.getId(),
                cycleSubspan.getStartTime(),
                cycleSubspan.getEndTime(),
                cycleSubspan.getZeroIndexedCycleDay()
        );
    }

    @Override
    public CycleSubspanDto unWrapDto() {
        return this;
    }

    @Override
    public Long getId() {
        return id();
    }
}