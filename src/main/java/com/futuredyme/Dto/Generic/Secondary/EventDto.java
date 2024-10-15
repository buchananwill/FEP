package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Entities.Calendar.DateAndTimeAndZone;
import com.futuredyme.Entities.Calendar.Event;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Objects;
import java.util.UUID;

import static com.futuredyme.Entities.Calendar.DateAndTimeAndZone.EUROPE_LONDON_DEFAULT_TIME_ZONE;

/**
 * DTO for {@link Event}
 */
public class EventDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 0L;
    private final UUID id;
    private final String title;
    private final String description;
    private final LocalDateTime creationTime;
    private final DateAndTimeAndZoneDto start;
    private final DateAndTimeAndZoneDto end;
    private final UUID calendarId;

    /**
     *
     */
    public EventDto(
            UUID id,
            String title,
            String description,
            LocalDateTime creationTime,
            DateAndTimeAndZoneDto start,
            DateAndTimeAndZoneDto end,
            UUID calendarId
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.creationTime = creationTime;
        this.start = start;
        this.end = end;
        this.calendarId = calendarId;
    }

    public static EventDto extract(WorkTaskSeries workTaskSeries) {
        return new EventDto(
                UUID.randomUUID(),
                workTaskSeries.getWorkTaskType().getNameSpaceIdentifier(),
                workTaskSeries.toString(),
                LocalDateTime.now(),
                new DateAndTimeAndZoneDto(workTaskSeries.mapStartTimeToCycleBeginningThisWeek(), null, ZoneId.of(EUROPE_LONDON_DEFAULT_TIME_ZONE)),
                new DateAndTimeAndZoneDto(workTaskSeries.mapEndTimeToCycleBeginningThisWeek(), null, ZoneId.of(EUROPE_LONDON_DEFAULT_TIME_ZONE)),
                null
        );
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreationTime() {
        return creationTime;
    }

    public DateAndTimeAndZoneDto getStart() {
        return start;
    }

    public DateAndTimeAndZoneDto getEnd() {
        return end;
    }

    public UUID getCalendarId() {
        return calendarId;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (EventDto) obj;
        return Objects.equals(this.id, that.id) &&
                Objects.equals(this.title, that.title) &&
                Objects.equals(this.description, that.description) &&
                Objects.equals(this.creationTime, that.creationTime) &&
                Objects.equals(this.start, that.start) &&
                Objects.equals(this.end, that.end) &&
                Objects.equals(this.calendarId, that.calendarId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, description, creationTime, start, end, calendarId);
    }

    @Override
    public String toString() {
        return "EventDto[" +
                "id=" + id + ", " +
                "title=" + title + ", " +
                "description=" + description + ", " +
                "creationTime=" + creationTime + ", " +
                "start=" + start + ", " +
                "end=" + end + ", " +
                "calendarId=" + calendarId + ']';
    }


    /**
     * DTO for {@link DateAndTimeAndZone}
     */
    public record DateAndTimeAndZoneDto(LocalDateTime dateTime, LocalDate date,
                                        @Schema(type = "string")
                                        ZoneId timeZone) implements Serializable {
    }


}