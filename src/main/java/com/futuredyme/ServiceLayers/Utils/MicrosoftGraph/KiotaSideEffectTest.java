package com.futuredyme.ServiceLayers.Utils.MicrosoftGraph;

import com.microsoft.graph.core.requests.BaseGraphRequestAdapter;
import com.microsoft.graph.models.*;
import com.microsoft.graph.serviceclient.GraphServiceClient;
import com.microsoft.kiota.authentication.AnonymousAuthenticationProvider;
import com.microsoft.kiota.serialization.KiotaJsonSerialization;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.LinkedList;
import java.util.Optional;

public class KiotaSideEffectTest {

    public static final String END_TIME = "2017-04-15T14:00:00";
    public static final String START_TIME = "2017-04-15T12:00:00";
//    private static final GraphServiceClient graphServiceClient = new GraphServiceClient(new BaseGraphRequestAdapter(new AnonymousAuthenticationProvider()));

    public static void main(String[] args) {
        Event event = createEvent();
        try {
            String string = KiotaJsonSerialization.serializeAsString(event);
            System.out.println(string);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        System.out.println(event);
        System.out.println(Optional.ofNullable(event.getAttendees()).map(list -> !list.isEmpty() ? list.get(0) : null).orElse(null));
        try {
            String string = KiotaJsonSerialization.serializeAsString(event);
            System.out.println(string);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }

    private static Event createEvent() {
        Event event = new Event();
        event.setSubject("Let's go for lunch");

        ItemBody body = getItemBody();
        event.setBody(body);

        DateTimeTimeZone start = getDateTimeTimeZone(START_TIME);
        event.setStart(start);

        DateTimeTimeZone end = getDateTimeTimeZone(END_TIME);
        event.setEnd(end);

        Location location = getLocation();
        event.setLocation(location);

        LinkedList<Attendee> attendees = new LinkedList<>();
        Attendee attendee = getAttendee();
        attendees.add(attendee);
        event.setAttendees(attendees);

        event.setAllowNewTimeProposals(true);
        event.setTransactionId("7E163156-7762-4BEB-A1C6-729EA81755A7");
        return event;
    }

    private static @NotNull ItemBody getItemBody() {
        ItemBody body = new ItemBody();
        body.setContentType(BodyType.Html);
        body.setContent("Does noon work for you?");
        return body;
    }

    private static @NotNull DateTimeTimeZone getDateTimeTimeZone(String time) {
        DateTimeTimeZone end = new DateTimeTimeZone();
        end.setDateTime(time);
        end.setTimeZone("Pacific Standard Time");
        return end;
    }

    private static @NotNull Location getLocation() {
        Location location = new Location();
        location.setDisplayName("Harry's Bar");
        return location;
    }

    private static @NotNull Attendee getAttendee() {
        Attendee attendee = new Attendee();
        EmailAddress emailAddress = new EmailAddress();
        emailAddress.setAddress("samanthab@contoso.com");
        emailAddress.setName("Samantha Booth");
        attendee.setEmailAddress(emailAddress);
        attendee.setType(AttendeeType.Required);
        return attendee;
    }

}
