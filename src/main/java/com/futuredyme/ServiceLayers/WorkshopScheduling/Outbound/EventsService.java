package com.futuredyme.ServiceLayers.WorkshopScheduling.Outbound;

import com.futuredyme.GenericData.Calendar.Event;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.EventDto;
import com.futuredyme.ServiceLayers.Inbound.HibernateQuery;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class EventsService {

    private final SessionFactory sessionFactory;

    public EventsService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public List<EventDto> getAllScheduleEvents() {
        try (Session session = sessionFactory.openSession()) {
            List<Event> allEvents = HibernateQuery.findAllScheduleEvents(session);
            return allEvents.stream().map(EventDto::extract).sorted(Comparator.comparing(EventDto::eventStart)).toList();
        }
    }

    public List<EventDto> getAllEventsByPartyId(Integer partyId) {
        try (Session session = sessionFactory.openSession()) {
            List<Event> eventsByPartyId = HibernateQuery.findScheduleEventsByPartyId(session, partyId);
            return eventsByPartyId.stream().map(EventDto::extract).sorted(Comparator.comparing(EventDto::eventStart)).toList();
        }
    }

}
