package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.Data.Generic.Calendar.Event;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for {@link Event}
 */
@GenerateZodSchema
public record EventDto(
        UUID id,
        String name,
        String description,
        LocalDateTime eventEnd,

        LocalDateTime eventStart,
        Long scheduleId,
        Long eventReasonId,
        String eventReasonType,

        Float normalizedEventOutcome,
        UUID calendarId,
        Long ownerRoleId
        ) implements Serializable {
    public static EventDto extract(Event event) {
        Long eventReasonId = event.getEventReason().getId();
        String eventReasonType = event.getEventReason().getClass().toString();
        Float normalisedOutcomeMeasure = event.getEventReason().getNormalisedOutcomeMeasure();
        Long scheduleId = event.getSchedule().getId();
        LocalDateTime eventEnd = event.getEventEnd();
        LocalDateTime eventStart = event.getEventStart();
        String name = event.getName();
        String eventDescription = event.getDescription();
        UUID id = event.getId();
        UUID calendarId = event.getCalendar().getId();
        Long ownerRoleId = event.getCalendar().getOwnerRole().getId();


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