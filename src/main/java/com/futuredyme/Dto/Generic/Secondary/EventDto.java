package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Entities.Calendar.Event;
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
        UUID calendarId,
        Long ownerRoleId
        ) implements Serializable {
    public static EventDto extract(Event event) {
        LocalDateTime eventEnd = event.getEnd();
        LocalDateTime eventStart = event.getStart();
        String name = event.getTitle();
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
                calendarId,
                ownerRoleId
        );
    }
}