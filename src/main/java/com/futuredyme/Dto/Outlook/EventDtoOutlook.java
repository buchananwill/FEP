package com.futuredyme.Dto.Outlook;

import com.futuredyme.Dto.Generic.Secondary.EventDto;

import java.time.LocalDateTime;
import java.util.UUID;

public class EventDtoOutlook extends EventDto {

    private final Location location;
    private final String body;

    public EventDtoOutlook(
            UUID id,
            String title,
            String description,
            LocalDateTime creationTime,
            DateAndTimeAndZoneDto start,
            DateAndTimeAndZoneDto end,
            UUID calendarId,
            Location location,
            String body
    ) {
        super(id, title, description, creationTime, start, end, calendarId);
        this.location = location;
        this.body = body;
    }

    public Location getLocation() {
        return location;
    }

    public String getBody() {
        return body;
    }
}
