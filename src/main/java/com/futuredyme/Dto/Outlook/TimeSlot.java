package com.futuredyme.Dto.Outlook;

import com.futuredyme.Dto.Generic.Secondary.EventDto;

public record TimeSlot(
        EventDto.DateAndTimeAndZoneDto start,
        EventDto.DateAndTimeAndZoneDto end
) {
}
