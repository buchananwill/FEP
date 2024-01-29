package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.GenericData.Calendar.ScheduleEvent;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for {@link ScheduleEvent}
 */
public record ScheduleEventDto(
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
    public static ScheduleEventDto extract(ScheduleEvent scheduleEvent) {
        Long eventReasonId = scheduleEvent.getEventReason().getId();
        String eventReasonType = scheduleEvent.getEventReason().getClass().toString();
        Float normalisedOutcomeMeasure = scheduleEvent.getEventReason().getNormalisedOutcomeMeasure();
        Integer scheduleId = scheduleEvent.getSchedule().getId();
        LocalDateTime eventEnd = scheduleEvent.getEventEnd();
        LocalDateTime eventStart = scheduleEvent.getEventStart();
        String name = scheduleEvent.getName();
        String eventDescription = scheduleEvent.getDescription();
        UUID id = scheduleEvent.getId();
        UUID calendarId = scheduleEvent.getCalendar().getId();
        Integer ownerRoleId = scheduleEvent.getCalendar().getOwnerRole().getId();


        return new ScheduleEventDto(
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