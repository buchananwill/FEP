package com.futuredyme.Dto.Generic.Secondary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Time.CycleSubspan;
import jakarta.validation.constraints.PositiveOrZero;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * DTO for {@link CycleSubspan}
 */
@GenerateZodSchema
@JsonIgnoreProperties(ignoreUnknown = true)
public record CycleSubspanLeanDto(Long id,
                                  LocalTime start,
                                  LocalTime end,
                                  @PositiveOrZero Integer zeroIndexedCycleDay,
                                  Long timeSpanId,
                                  Long parentCycleId,
                                  String description) implements Serializable, LongIdentifiable {
    public static CycleSubspanLeanDto extract(CycleSubspan cycleSubspan) {
        return new CycleSubspanLeanDto(
                cycleSubspan.getId(),
                cycleSubspan.getStartTime(),
                cycleSubspan.getEndTime(),
                cycleSubspan.getZeroIndexedCycleDay(),
                cycleSubspan.getTimeSpan().getId(),
                cycleSubspan.getParentCycle().getId(),
                cycleSubspan.getDescription()
        );
    }


    @Override
    public Long getId() {
        return id();
    }
}