package com.futuredyme.Dto.Generic.Primary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Time.Cycle;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Objects;

/**
 * DTO for {@link Cycle}
 */
@Getter
@GenerateZodSchema
public class CycleDto implements Serializable, DtoWrapper<Cycle, CycleDto, Long> {

    private final Long id;
    private final List<Integer> cycleSubspanGroupSizes;

    @NotNull(message = "Start day must be non-null")
    private final DayOfWeek cycleDayZero;

    @NotNull(message = "Cycle length in weeks cannot be null")
    @Min(value = 1, message = "Cycle length must be at least 1 week")
    private final Integer cycleLengthInWeeks;
    private final Short nominalCycleSubspanLengthInMinutes;

    public CycleDto(Long id, DayOfWeek cycleDayZero,
                    Integer cycleLengthInWeeks, List<Integer> cycleSubspanGroupSizes,
                    Short nominalCycleSubspanLengthInMinutes) {
        this.id = id;
        this.cycleDayZero = cycleDayZero;
        this.cycleLengthInWeeks = cycleLengthInWeeks;
        this.cycleSubspanGroupSizes = cycleSubspanGroupSizes;
        this.nominalCycleSubspanLengthInMinutes = nominalCycleSubspanLengthInMinutes;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, cycleDayZero, cycleLengthInWeeks);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CycleDto entity = (CycleDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.cycleDayZero, entity.cycleDayZero);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "cycleDayZero = " + cycleDayZero + ")";
    }

    @Override
    public CycleDto unWrapDto() {
        return this;
    }

}