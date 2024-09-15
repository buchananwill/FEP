package com.futuredyme.Dto.Generic.Primary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Time.Cycle;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Objects;

/**
 * DTO for {@link Cycle}
 */
@GenerateZodSchema
public class CycleDto implements Serializable, DtoWrapper<Cycle, CycleDto, Long> {

    private final Long id;
    private final Integer cycleLengthInDays;
    private final Integer maxGroupSize;
    private final List<Integer> cycleSubspanGroupSizes;

    @NotNull(message = "Start day must be non-null")
    private final DayOfWeek cycleDayZero;

    @NotNull(message = "Cycle length in weeks cannot be null")
    @Min(value = 1, message = "Cycle length must be at least 1 week")
    private final Integer cycleLengthInWeeks;

    public CycleDto(Long id, Integer cycleLengthInDays, DayOfWeek cycleDayZero,
                    Integer maxGroupSize,
                    Integer cycleLengthInWeeks, List<Integer> cycleSubspanGroupSizes) {
        this.id = id;
        this.cycleLengthInDays = cycleLengthInDays;
        this.cycleDayZero = cycleDayZero;

        this.maxGroupSize = maxGroupSize;
        this.cycleLengthInWeeks = cycleLengthInWeeks;
        this.cycleSubspanGroupSizes = cycleSubspanGroupSizes;
    }

    public List<Integer> getCycleSubspanGroupSizes() {
        return cycleSubspanGroupSizes;
    }

    public Long getId() {
        return id;
    }

    public int getCycleLengthInDays() {
        return cycleLengthInDays;
    }

    public DayOfWeek getCycleDayZero() {
        return cycleDayZero;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, cycleLengthInDays, cycleDayZero);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CycleDto entity = (CycleDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.cycleLengthInDays, entity.cycleLengthInDays) &&
                Objects.equals(this.cycleDayZero, entity.cycleDayZero);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "cycleLengthInDays = " + cycleLengthInDays + ", " +
                "cycleDayZero = " + cycleDayZero + ")";
    }

    @Override
    public CycleDto unWrapDto() {
        return this;
    }

    public Integer getMaxGroupSize() {
        return maxGroupSize;
    }

    public Integer getCycleLengthInWeeks() {
        return cycleLengthInWeeks;
    }
}