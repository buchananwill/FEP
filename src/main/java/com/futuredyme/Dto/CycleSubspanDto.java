package com.futuredyme.Dto;

import com.futuredyme.Dto.Generic.Secondary.TimeSpanDto;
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
    private final TimeSpanDto timeSpan;
    private final Long parentCycleId;
    private final String description;
    private final int zeroIndexedCycleDay;

    public CycleSubspanDto(Long id, TimeSpanDto timeSpan, Long parentCycleId, String description, int zeroIndexedCycleDay) {
        this.id = id;
        this.timeSpan = timeSpan;
        this.parentCycleId = parentCycleId;
        this.description = description;
        this.zeroIndexedCycleDay = zeroIndexedCycleDay;
    }

    @Override
    public CycleSubspanDto unWrapDto() {
        return this;
    }

    public static CycleSubspanDto extract(CycleSubspan cycleSubspan) {
        return new CycleSubspanDto(
                cycleSubspan.getId(),
                cycleSubspan.getTimeSpan().convertToDto(),
                cycleSubspan.getParentCycle().getId(),
                cycleSubspan.getDescription(),
                cycleSubspan.getZeroIndexedCycleDay()
        );
    }

    public Long getId() {
        return id;
    }

    public TimeSpanDto getTimeSpanDto() {
        return timeSpan;
    }

    public Long getParentCycleId() {
        return parentCycleId;
    }

    public String getDescription() {
        return description;
    }

    public int getZeroIndexedCycleDay() {
        return zeroIndexedCycleDay;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CycleSubspanDto entity = (CycleSubspanDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.timeSpan, entity.timeSpan) &&
                Objects.equals(this.parentCycleId, entity.parentCycleId) &&
                Objects.equals(this.description, entity.description) &&
                Objects.equals(this.zeroIndexedCycleDay, entity.zeroIndexedCycleDay);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, timeSpan, parentCycleId, description, zeroIndexedCycleDay);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "timeSpan = " + timeSpan + ", " +
                "parentCycleId = " + parentCycleId + ", " +
                "description = " + description + ", " +
                "zeroIndexedCycleDay = " + zeroIndexedCycleDay + ")";
    }
}