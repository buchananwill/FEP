package com.futuredyme.DomainData.WorkshopScheduling.Logical;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.QueueTree.PreComputedQueueProcessor;
import com.futuredyme.GenericData.Calendar.EventBoundary;
import com.futuredyme.GenericData.Calendar.EventOverlap;
import com.futuredyme.GenericData.Calendar.ScheduleEvent;
import com.futuredyme.GenericData.ServiceScheduling.*;
import com.futuredyme.DomainData.WorkshopScheduling.Entities.WorkshopTask;
import com.futuredyme.GenericData.PhysicalEntities.Party.PartyProxy;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderAvailability;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderRole;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ServiceCompetency;
import com.futuredyme.GenericData.Timetables.Functions.TimetableQuery;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspanJoin;
import com.futuredyme.GenericData.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.ServiceLayers.Inbound.HibernateQuery;
import jakarta.annotation.PostConstruct;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Profile("build-schedules")
public class ScheduleWorkshopFromDatabase {
    private final SessionFactory sessionFactory;

    private TimetableQuery timetableQuery;

    LocalDateTime startTime = LocalDateTime.of(2024, 1, 8, 0, 0);
    private WorkshopTaskQueueBuilder workshopTaskQueueBuilder;
    private WorkshopBuildMetricExtractor workshopBuildMetricExtractor;
    public ScheduleWorkshopFromDatabase(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @PostConstruct
    public void run() {
        Transaction tx = null;
        Session session = sessionFactory.openSession();
        try {
            tx = session.beginTransaction();
            prepareBuild(session);
            doBuild(session);
            session.flush();
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            System.out.println(e);
            throw new RuntimeException(e);
        } finally {
            session.close();
        }
    }

    private void doBuild(Session session) {
        PreComputedQueueProcessor<WorkshopSeriesBuilder, WorkshopTime, WorkshopBuildMetric> workshopBuidQueueProcessor = new PreComputedQueueProcessor<>(workshopTaskQueueBuilder, workshopBuildMetricExtractor);
        workshopBuidQueueProcessor.setUseDomainProxies(false);
        Auction.AuctionState auctionState = workshopBuidQueueProcessor.processTaskBatchQueue(1, 60_000);
        if (auctionState.equals(Auction.AuctionState.SUCCESS)) {
            List<WorkshopSeriesBuilder> workshopSeriesBuilderList = workshopTaskQueueBuilder.getWorkshopSeriesBuilderList();
            List<ServiceProductSeries> list = workshopSeriesBuilderList.stream()
                    .map(WorkshopSeriesBuilder::build).toList();
                    list.forEach(session::persist);
            List<ScheduleEvent> scheduleEvents = workshopSeriesBuilderList.stream().map(WorkshopSeriesBuilder::getScheduleEvents).flatMap(Collection::stream).toList();
            scheduleEvents.forEach(session::persist);
            Set<ServiceProduct> serviceProducts = list.stream().map(ServiceProductSeries::getServiceProducts).flatMap(Set::stream).collect(Collectors.toSet());
            serviceProducts.forEach(session::persist);
//            Set<EventOverlap> eventOverlaps = computeOverlaps(scheduleEvents);
//            eventOverlaps.forEach(session::persist);
        }
    }

    private Set<EventOverlap> computeOverlaps(List<ScheduleEvent> scheduleEvents) {
        Comparator<EventBoundary> eventBoundaryComparator = (boundary1, boundary2) -> {
            // Equality case
            if (boundary1.equals(boundary2)) return 0;

            boolean boundary1isStart = boundary1.isStart();
            boolean boundary2isStart = boundary2.isStart();

            // Same event case
            if (boundary1.getScheduleEvent().equals(boundary2.getScheduleEvent())) {
                return boundary1isStart ? - 1 : 1;
            }

            LocalDateTime instant1 = boundary1.getInstant();
            LocalDateTime instant2 = boundary2.getInstant();

            // General case of earlier boundary comes first.
            if (!instant1.equals(instant2)) {
                return instant1.compareTo(instant2);
            }

            // Tie break with the event that was created first if they exactly overlap.
            if (boundary1isStart==boundary2isStart) {
                return boundary1.getScheduleEvent().getCreationTime().compareTo(boundary2.getScheduleEvent().getCreationTime());
            }

            // Otherwise return the boundary which is an end, so events can exactly abut.
            return boundary2isStart ? -1 : 1;
        };
        List<EventBoundary> eventBoundaryList = new ArrayList<>();
        scheduleEvents.stream().map(ScheduleEvent::getEventBoundaries).forEach(eventBoundaryList::addAll);
        eventBoundaryList.sort(eventBoundaryComparator);
        Set<ScheduleEvent> activeEvents = new HashSet<>();
        Set<EventOverlap> overlaps = new HashSet<>();

        for (EventBoundary eventBoundary : eventBoundaryList) {
            if (!eventBoundary.isStart())
                activeEvents.remove(eventBoundary.getScheduleEvent());
            if (activeEvents.size() > 1) {
                ScheduleEvent overlappingEvent = eventBoundary.getScheduleEvent();
                for (ScheduleEvent activeEvent : activeEvents) {
                    overlaps.add(new EventOverlap(activeEvent, overlappingEvent));
                }
            }
            activeEvents.add(eventBoundary.getScheduleEvent());
        }
        return overlaps;
    }

    private void prepareBuild(Session session) {
        List<CycleSubspanJoin> allCycleSubspanJoins = HibernateQuery.findAllCycleSubspanJoins(session);
        timetableQuery = new TimetableQuery(allCycleSubspanJoins);
        List<WorkshopTask> allOpenWorkshopTasks = HibernateQuery.findAllOpenWorkshopTasks(session);
        Set<ServiceProductType> serviceProductTypes = allOpenWorkshopTasks.stream().map(WorkshopTask::getServiceProductSeriesSchema).map(ServiceProductSeriesSchema::getServiceProductType).collect(Collectors.toSet());
        List<ServiceCompetency> serviceCompetencyList = HibernateQuery.findServiceCompetenciesByServiceProductTypes(session, serviceProductTypes).stream().filter(serviceCompetency -> !(serviceCompetency.getProviderRole().getParty() instanceof PartyProxy partyProxy)).toList();
        Set<ProviderRole> providerRoleSet = serviceCompetencyList.stream().map(ServiceCompetency::getProviderRole).collect(Collectors.toSet());
        List<ProviderAvailability> providerAvailabilityList = session.createSelectionQuery("from ProviderAvailability pa " +
                        "where pa.providerRole in :providerRole", ProviderAvailability.class)
                .setParameter("providerRole", providerRoleSet)
                .getResultList();
        Map<ProviderRole, List<ProviderAvailability>> providerRoleAvailabilityMap = providerAvailabilityList.stream().collect(Collectors.groupingBy(ProviderAvailability::getProviderPartyRole));
        Map<ServiceProductType, List<ServiceCompetency>> productTypeListMap = serviceCompetencyList.stream().collect(Collectors.groupingBy(ServiceCompetency::getServiceProductType));
        WorkshopWorkerPoolManager workshopWorkerPoolManager = new WorkshopWorkerPoolManager(productTypeListMap, providerRoleAvailabilityMap, timetableQuery, startTime);
        List<WorkshopSeriesBuilder> workshopSeriesBuilderList = allOpenWorkshopTasks.stream().map(workshopTask -> new WorkshopSeriesBuilder(workshopWorkerPoolManager, workshopTask)).toList();


        workshopTaskQueueBuilder = new WorkshopTaskQueueBuilder(startTime, workshopSeriesBuilderList, workshopWorkerPoolManager);
        workshopBuildMetricExtractor = new WorkshopBuildMetricExtractor();
    }

}
