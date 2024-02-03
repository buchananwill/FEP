package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.Generic.Data.Calendar.Event;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for {@link Event}
 */
public record EventDto(
        UUID id,
        String name,
        String description,
        LocalDateTime eventEnd,

        LocalDateTime eventStart,
        Integer scheduleId,
        Long eventReasonId,
        String eventReasonType,

        Float normalizedEventOutcome,
        UUID calendarId,
        Integer ownerRoleId
        ) implements Serializable {
    public static EventDto extract(Event event) {
        Long eventReasonId = event.getEventReason().getId();
        String eventReasonType = event.getEventReason().getClass().toString();
        Float normalisedOutcomeMeasure = event.getEventReason().getNormalisedOutcomeMeasure();
        Integer scheduleId = event.getSchedule().getId();
        LocalDateTime eventEnd = event.getEventEnd();
        LocalDateTime eventStart = event.getEventStart();
        String name = event.getName();
        String eventDescription = event.getDescription();
        UUID id = event.getId();
        UUID calendarId = event.getCalendar().getId();
        Integer ownerRoleId = event.getCalendar().getOwnerRole().getId();


        return new EventDto(
                id,
                name,
                eventDescription,
                eventEnd,
                eventStart,
                scheduleId,
                eventReasonId,
                eventReasonType,
                normalisedOutcomeMeasure,
                calendarId,
                ownerRoleId
        );
    }
}