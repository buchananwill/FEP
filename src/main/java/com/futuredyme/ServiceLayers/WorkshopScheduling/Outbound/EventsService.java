package com.futuredyme.ServiceLayers.WorkshopScheduling.Outbound;

import com.futuredyme.GenericData.Calendar.Calendar;
import com.futuredyme.GenericData.Calendar.Event;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderRole;
import com.futuredyme.ServiceLayers.Inbound.SessionManager;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.EventDto;
import com.futuredyme.ServiceLayers.Inbound.HibernateQuery;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;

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
        Function<Session, List<EventDto>> getEventList = (session -> {
            List<Event> eventsByPartyId = HibernateQuery.findEventsByPartyId(session, partyId);
            return eventsByPartyId.stream().map(EventDto::extract).sorted(Comparator.comparing(EventDto::eventStart)).toList();
        });
        SessionManager<EventDto> sessionManager = new SessionManager<>(sessionFactory);
        return sessionManager.getList(getEventList);
    }

    public EventDto patchEvent(EventDto eventDto) {
        Function<Session, EventDto> patchFunction = (session -> {
            Event scheduleEventById = HibernateQuery.findScheduleEventById(session, eventDto.id());
            LocalDateTime dtoEventEnd = eventDto.eventEnd();
            LocalDateTime dtoEventStart = eventDto.eventStart();
            LocalDateTime eventStart = scheduleEventById.getEventStart();
            LocalDateTime eventEnd = scheduleEventById.getEventEnd();


            if (!eventEnd.equals(dtoEventEnd)) {
                scheduleEventById.setEventEnd(dtoEventEnd);
            }
            if (!eventStart.equals(dtoEventStart)) {
                scheduleEventById.setEventStart(dtoEventStart);
            }

            List<ProviderRole> providerRolesFromIdSet = HibernateQuery.findProviderRolesFromIdSet(session, Set.of(eventDto.ownerRoleId()));
            if (providerRolesFromIdSet.size() != 1) throw new NoSuchElementException();
            ProviderRole providerRole = providerRolesFromIdSet.get(0);
            Calendar defaultCalendar = providerRole.getDefaultCalendar();
            scheduleEventById.setCalendar(defaultCalendar);
            return EventDto.extract(scheduleEventById);
        });
        SessionManager<EventDto> eventDtoSessionManager = new SessionManager<>(sessionFactory);
        return eventDtoSessionManager.get(patchFunction);
    }
}
