package com.futuredyme.ServiceLayers.WorkshopScheduling.Outbound;

import com.futuredyme.GenericData.Calendar.ScheduleEvent;
import com.futuredyme.ServiceLayers.WorkshopScheduling.Dto.ScheduleEventDto;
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

    public List<ScheduleEventDto> getAllScheduleEvents() {
        try (Session session = sessionFactory.openSession()) {
            List<ScheduleEvent> allScheduleEvents = HibernateQuery.findAllScheduleEvents(session);
            return allScheduleEvents.stream().map(ScheduleEventDto::extract).sorted(Comparator.comparing(ScheduleEventDto::eventStart)).toList();
        }
    }

    public List<ScheduleEventDto> getAllEventsByPartyId(Integer partyId) {
        try (Session session = sessionFactory.openSession()) {
            List<ScheduleEvent> scheduleEventsByPartyId = HibernateQuery.findScheduleEventsByPartyId(session, partyId);
            return scheduleEventsByPartyId.stream().map(ScheduleEventDto::extract).sorted(Comparator.comparing(ScheduleEventDto::eventStart)).toList();
        }
    }

}
