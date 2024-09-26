package com.futuredyme.Dto.Generic.Primary;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Time.TimeDivision;
import io.swagger.v3.oas.annotations.media.Schema;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.Objects;

import static com.futuredyme.Dto.AvailabilityPostRequest.HOURS_MINUTES_SECONDS;

/**
 * DTO for {@link TimeDivision}
 */
@GenerateZodSchema
public class TimeDivisionDto implements Serializable, DtoWrapper<TimeDivision, TimeDivisionDto, Long> {
    private final Long id;
    @JsonFormat(pattern = HOURS_MINUTES_SECONDS)
    @Schema(type = "string", format = "time", example = "10:20:00")
    private final LocalTime instant;

    public TimeDivisionDto(Long id, LocalTime instant) {
        this.id = id;
        this.instant = instant;
    }

    public Long getId() {
        return id;
    }

    public LocalTime getInstant() {
        return instant;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TimeDivisionDto entity = (TimeDivisionDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.instant, entity.instant);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, instant);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "instant = " + instant + ")";
    }

    @Override
    public TimeDivisionDto unWrapDto() {
        return this;
    }
}