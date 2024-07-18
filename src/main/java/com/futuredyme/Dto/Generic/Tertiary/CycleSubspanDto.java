package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Time.CycleSubspan;
import jakarta.validation.constraints.NotNull;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link CycleSubspan}
 */
@GenerateZodSchema
public class CycleSubspanDto implements Serializable, DtoWrapper<CycleSubspan, CycleSubspanDto, Long> {
    private final Long id;
    @NotNull
    private final TimeSpanDto timeSpanDto;
    private final Long parentCycleId;
    private final String name;
    private final Integer zeroIndexedCycleDay;
    private final Integer dayOrdinal;

    public CycleSubspanDto(Long id, TimeSpanDto timeSpan, Long parentCycleId, String name, Integer zeroIndexedCycleDay, Integer dayOrdinal) {
        this.id = id;
        this.timeSpanDto = timeSpan;
        this.parentCycleId = parentCycleId;
        this.name = name;
        this.zeroIndexedCycleDay = zeroIndexedCycleDay;
        this.dayOrdinal = dayOrdinal;
    }

    public static CycleSubspanDto extract(CycleSubspan cycleSubspan) {
        return new CycleSubspanDto(
                cycleSubspan.getId(),
                cycleSubspan.getTimeSpan().convertToDto(),
                cycleSubspan.getParentCycle().getId(),
                cycleSubspan.getName(),
                cycleSubspan.getZeroIndexedCycleDay(),
                getDayOrdinal(cycleSubspan)
        );
    }

    private static Integer getDayOrdinal(CycleSubspan cycleSubspan) {
        return cycleSubspan.getParentCycle().getDayOrdinal(cycleSubspan);
    }

    public Integer getDayOrdinal() {
        return dayOrdinal;
    }

    @Override
    public CycleSubspanDto unWrapDto() {
        return this;
    }

    public Long getId() {
        return id;
    }

    public TimeSpanDto getTimeSpanDto() {
        return timeSpanDto;
    }

    public Long getParentCycleId() {
        return parentCycleId;
    }

    public String getName() {
        return name;
    }

    public Integer getZeroIndexedCycleDay() {
        return zeroIndexedCycleDay;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, timeSpanDto, parentCycleId, name, zeroIndexedCycleDay);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CycleSubspanDto entity = (CycleSubspanDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.timeSpanDto, entity.timeSpanDto) &&
                Objects.equals(this.parentCycleId, entity.parentCycleId) &&
                Objects.equals(this.name, entity.name) &&
                Objects.equals(this.zeroIndexedCycleDay, entity.zeroIndexedCycleDay);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "timeSpan = " + timeSpanDto + ", " +
                "parentCycleId = " + parentCycleId + ", " +
                "description = " + name + ", " +
                "zeroIndexedCycleDay = " + zeroIndexedCycleDay + ")";
    }

}