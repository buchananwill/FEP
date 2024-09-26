package com.futuredyme.Dto.Generic.Tertiary;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Time.TimeSpan;
import io.swagger.v3.oas.annotations.media.Schema;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.Objects;

import static com.futuredyme.Dto.AvailabilityPostRequest.HOURS_MINUTES_SECONDS;

/**
 * DTO for {@link TimeSpan}
 */
//@Schema
@GenerateZodSchema
public class TimeSpanDto implements Serializable, TypeDto<TimeSpan, TimeSpanDto> {
    @JsonFormat(pattern = HOURS_MINUTES_SECONDS)
    @Schema(type = "string", format = "time", example = "10:20:00")
    private LocalTime startTimeDivisionInstant;

    @JsonFormat(pattern = HOURS_MINUTES_SECONDS)
    @Schema(type = "string", format = "time", example = "11:00:00")
    private LocalTime endTimeDivisionInstant;
    private Long id;
    private Long startTimeDivisionId;
    private Long endTimeDivisionId;
    private String name;

    public TimeSpanDto(Long id) {
        this.id = id;
    }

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

    public TimeSpanDto() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStartTimeDivisionId() {
        return startTimeDivisionId;
    }

    public void setStartTimeDivisionId(Long startTimeDivisionId) {
        this.startTimeDivisionId = startTimeDivisionId;
    }

    public LocalTime getStartTimeDivisionInstant() {
        return startTimeDivisionInstant;
    }

    public void setStartTimeDivisionInstant(LocalTime startTimeDivisionInstant) {
        this.startTimeDivisionInstant = startTimeDivisionInstant;
    }

    public Long getEndTimeDivisionId() {
        return endTimeDivisionId;
    }

    public void setEndTimeDivisionId(Long endTimeDivisionId) {
        this.endTimeDivisionId = endTimeDivisionId;
    }

    public LocalTime getEndTimeDivisionInstant() {
        return endTimeDivisionInstant;
    }

    public void setEndTimeDivisionInstant(LocalTime endTimeDivisionInstant) {
        this.endTimeDivisionInstant = endTimeDivisionInstant;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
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

    @Override
    public TimeSpanDto unWrapDto() {
        return this;
    }
}