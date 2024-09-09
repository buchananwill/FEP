package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Entities.Calendar.DateAndTimeAndZone;
import com.futuredyme.Entities.Calendar.Event;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

import static com.futuredyme.Entities.Calendar.DateAndTimeAndZone.EUROPE_LONDON_DEFAULT_TIME_ZONE;

/**
 * DTO for {@link Event}
 */
public record EventDto(
        UUID id,
        String title,
        String description,
        LocalDateTime creationTime,
        DateAndTimeAndZoneDto start,
        DateAndTimeAndZoneDto end,
        UUID calendarId
) implements Serializable {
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

    /**
     * DTO for {@link DateAndTimeAndZone}
     */
    public record DateAndTimeAndZoneDto(LocalDateTime dateTime, LocalDate date,
                                        ZoneId timeZone) implements Serializable {
    }


}