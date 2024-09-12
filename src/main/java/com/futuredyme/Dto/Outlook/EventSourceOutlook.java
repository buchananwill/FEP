package com.futuredyme.Dto.Outlook;

import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Role;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesEnrollment;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.microsoft.graph.models.Location;
import com.microsoft.graph.models.*;
import com.microsoft.kiota.serialization.KiotaJsonSerialization;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

import static com.futuredyme.Entities.Calendar.DateAndTimeAndZone.EUROPE_LONDON_DEFAULT_TIME_ZONE;

public class EventSourceOutlook<T> {
    private final T sourceData;
    private final List<Event> events;
    private final String id;

    public EventSourceOutlook(T sourceData, List<Event> events, String id) {
        this.sourceData = sourceData;
        this.events = events;
        this.id = id;
    }

    public static EventSourceOutlook<KnowledgeDomainDto> extract(Map.Entry<KnowledgeDomain, List<WorkTaskSeries>> knowledgeDomainListEntry) {
        KnowledgeDomainDto knowledgeDomainDto = knowledgeDomainListEntry.getKey().convertToDto();
        List<Event> workTaskSeriesEventDtos = knowledgeDomainListEntry.getValue().stream()
                .map(EventSourceOutlook::extractWorkTaskSeries)
                .toList();
        return new EventSourceOutlook<>(
                knowledgeDomainDto,
                workTaskSeriesEventDtos,
                knowledgeDomainDto.getId().toString()
        );
    }

    private static Event extractWorkTaskSeries(WorkTaskSeries workTaskSeries) {
        Event event = new Event();
        event.setSubject(workTaskSeries.getSubject());
        List<Attendee> attendees = workTaskSeries.getProviderRoles().stream()
                .map(EventSourceOutlook::createAttendee)
                .collect(Collectors.toCollection(ArrayList::new));
        workTaskSeries.getWorkTaskSeriesEnrollments().stream()
                .map(WorkTaskSeriesEnrollment::getUserRole)
                .map(EventSourceOutlook::createAttendee)
                .forEach(attendees::add);
        event.setAttendees(attendees);
//        ItemBody itemBody = new ItemBody();
//        itemBody.setContentType(BodyType.Text);
//        String attendeesForBody = getAttendeesAsString(new ArrayList<>(attendees));
//        itemBody.setContent(attendeesForBody);
//        event.setBody(itemBody);
        event.setTransactionId(UUID.randomUUID().toString());
        List<Location> locations = EventSourceOutlook.extractLocations(workTaskSeries.getAssetRoles());
        if (locations.size() == 1) {
            event.setLocation(locations.get(0));
        } else if (locations.size() > 1) {
            event.setLocations(locations);
        }
        DateTimeTimeZone start = EventSourceOutlook.mapToDateTimeTimeZone(workTaskSeries.mapStartTimeToCycleBeginningThisWeek());
        event.setStart(start);
        DateTimeTimeZone end = EventSourceOutlook.mapToDateTimeTimeZone(workTaskSeries.mapEndTimeToCycleBeginningThisWeek());
        event.setEnd(end);
        return event;
    }

    private static @NotNull String getAttendeesAsString(List<Attendee> attendees) {
        StringJoiner joiner = new StringJoiner(",");
        for (Attendee attendee : attendees) {
            String s = null;
            try {
                s = KiotaJsonSerialization.serializeAsString(attendee);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            joiner.add(s);
        }
        String attendeesStringified = joiner.toString();
        String attendeesForBody = String.format("[%s]", attendeesStringified);
//        attendeesForBody = attendeesForBody.replace("\"", "\\\"");
        return attendeesForBody;
    }

    private static Attendee createAttendee(Role role) {
        Attendee attendee = new Attendee();
        attendee.setType(AttendeeType.Required);
        EmailAddress emailAddress = new EmailAddress();
        emailAddress.setAddress(role.getEmail());
        emailAddress.setName(role.getParty().getName());
        attendee.setEmailAddress(emailAddress);
        return attendee;
    }

    private static List<Location> extractLocations(List<AssetRole> assetRoles) {
        return assetRoles.stream()
                .filter(AssetRole::isLocation)
                .map(assetRole -> {
                    Location location = new Location();
                    location.setDisplayName(String.format("%s - %s", assetRole.getAsset().getName(), Optional.ofNullable(assetRole.getName()).orElse(assetRole.getType().getName())));
                    location.setLocationType(LocationType.ConferenceRoom);
                    return location;
                }).toList();

    }

    private static DateTimeTimeZone mapToDateTimeTimeZone(LocalDateTime localDateTime) {
        DateTimeTimeZone dateTimeTimeZone = new DateTimeTimeZone();
        dateTimeTimeZone.setDateTime(localDateTime.toString());
        dateTimeTimeZone.setTimeZone(EUROPE_LONDON_DEFAULT_TIME_ZONE);
        return dateTimeTimeZone;
    }

    public T getSourceData() {
        return sourceData;
    }

    public List<Event> getEvents() {
        return events;
    }

    public String getId() {
        return id;
    }
}
