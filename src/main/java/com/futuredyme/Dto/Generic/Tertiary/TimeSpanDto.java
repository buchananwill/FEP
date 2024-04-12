package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Time.TimeSpan;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.Objects;

/**
 * DTO for {@link TimeSpan}
 */
@GenerateZodSchema
public class TimeSpanDto implements Serializable, TypeDto<TimeSpan, TimeSpanDto> {
    private final Long id;
    private final Long startTimeDivisionId;
    private final LocalTime startTimeDivisionInstant;
    private final Long endTimeDivisionId;
    private final LocalTime endTimeDivisionInstant;
    private final String name;

    public TimeSpanDto(Long id, Long startTimeDivisionId, LocalTime startTimeDivisionInstant, Long endTimeDivisionId, LocalTime endTimeDivisionInstant, String name) {
        this.id = id;
        this.startTimeDivisionId = startTimeDivisionId;
        this.startTimeDivisionInstant = startTimeDivisionInstant;
        this.endTimeDivisionId = endTimeDivisionId;
        this.endTimeDivisionInstant = endTimeDivisionInstant;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public Long getStartTimeDivisionId() {
        return startTimeDivisionId;
    }

    public LocalTime getStartTimeDivisionInstant() {
        return startTimeDivisionInstant;
    }

    public Long getEndTimeDivisionId() {
        return endTimeDivisionId;
    }

    public LocalTime getEndTimeDivisionInstant() {
        return endTimeDivisionInstant;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TimeSpanDto entity = (TimeSpanDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.startTimeDivisionId, entity.startTimeDivisionId) &&
                Objects.equals(this.startTimeDivisionInstant, entity.startTimeDivisionInstant) &&
                Objects.equals(this.endTimeDivisionId, entity.endTimeDivisionId) &&
                Objects.equals(this.endTimeDivisionInstant, entity.endTimeDivisionInstant) &&
                Objects.equals(this.name, entity.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, startTimeDivisionId, startTimeDivisionInstant, endTimeDivisionId, endTimeDivisionInstant, name);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "startTimeDivisionId = " + startTimeDivisionId + ", " +
                "startTimeDivisionInstant = " + startTimeDivisionInstant + ", " +
                "endTimeDivisionId = " + endTimeDivisionId + ", " +
                "endTimeDivisionInstant = " + endTimeDivisionInstant + ", " +
                "name = " + name + ")";
    }

    @Override
    public TimeSpanDto unWrapDto() {
        return this;
    }
}