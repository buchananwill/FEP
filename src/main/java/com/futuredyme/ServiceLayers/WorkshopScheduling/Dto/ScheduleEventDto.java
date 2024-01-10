package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.DomainData.WorkshopScheduling.Entities.ScheduleEvent;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for {@link ScheduleEvent}
 */
public record ScheduleEventDto(
        UUID id,
        String name,
        LocalDateTime eventEnd,

        LocalDateTime eventStart,
        Integer scheduleId,
        Long eventReasonId,
        String eventReasonType
) implements Serializable {
    public static ScheduleEventDto extract(ScheduleEvent scheduleEvent) {
        Long eventReasonId = scheduleEvent.getEventReason().getId();
        String eventReasonType = scheduleEvent.getEventReason().getClass().toString();
        Integer scheduleId = scheduleEvent.getSchedule().getId();
        LocalDateTime eventEnd = scheduleEvent.getEventEnd();
        LocalDateTime eventStart = scheduleEvent.getEventStart();
        String name = scheduleEvent.getName();
        UUID id = scheduleEvent.getId();

        return new ScheduleEventDto(
                id,
                name,
                eventEnd,
                eventStart,
                scheduleId,
                eventReasonId,
                eventReasonType
        );
    }
}