package com.futuredyme.Dto.Generic.Tertiary;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Time.TimeSpan;
import lombok.Getter;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.Objects;

import static com.futuredyme.Dto.AvailabilityPostRequest.HOURS_MINUTES_SECONDS;

/**
 * DTO for {@link TimeSpan}
 * Flattened structure joins TimeDivision table.
 */
@Getter
public class TimeSpanDto implements Serializable, TypeDto<TimeSpan, TimeSpanDto> {
    @JsonFormat(pattern = HOURS_MINUTES_SECONDS)
    private final LocalTime startTimeDivisionInstant;

    @JsonFormat(pattern = HOURS_MINUTES_SECONDS)
    private final LocalTime endTimeDivisionInstant;
    private final Long id;
    private final Long startTimeDivisionId;
    private final Long endTimeDivisionId;
    private final String name;

    public TimeSpanDto(
            Long id,
            Long startTimeDivisionId,
            LocalTime startTimeDivisionInstant,
            Long endTimeDivisionId,
            LocalTime endTimeDivisionInstant,
            String name
    ) {
        this.id = id;
        this.startTimeDivisionId = startTimeDivisionId;
        this.startTimeDivisionInstant = startTimeDivisionInstant;
        this.endTimeDivisionId = endTimeDivisionId;
        this.endTimeDivisionInstant = endTimeDivisionInstant;
        this.name = name;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, startTimeDivisionId, startTimeDivisionInstant, endTimeDivisionId, endTimeDivisionInstant, name);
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
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "startTimeDivisionId = " + startTimeDivisionId + ", " +
                "startTimeDivisionInstant = " + startTimeDivisionInstant + ", " +
                "endTimeDivisionId = " + endTimeDivisionId + ", " +
                "endTimeDivisionInstant = " + endTimeDivisionInstant + ", " +
                "name = " + name + ")";
    }

}