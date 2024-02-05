package com.futuredyme.DomainData.WorkshopScheduling.Logical;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.QueueTree.PreComputedQueueProcessor;
import com.futuredyme.Generic.Data.WorkScheduling.Tasks.WorkTask;
import com.futuredyme.Generic.Data.Calendar.Event;
import com.futuredyme.Generic.Data.Party.PartyProxy;
import com.futuredyme.Generic.Data.Roles.ProviderAvailability;
import com.futuredyme.Generic.Data.Roles.ProviderRole;
import com.futuredyme.Generic.Data.Roles.ServiceCompetency;
import com.futuredyme.Generic.Data.ServiceScheduling.WorkTaskSeries;
import com.futuredyme.Generic.Data.ServiceScheduling.WorkProjectSeries;
import com.futuredyme.Generic.Data.WorkScheduling.Tasks.WorkTaskType;
import com.futuredyme.Generic.Timetables.Functions.TimetableQuery;
import com.futuredyme.Generic.Data.Models.CycleSubspanJoin;
import com.futuredyme.ServiceLayers.Database.Hibernate.HibernateFind;
import jakarta.annotation.PostConstruct;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Profile("build-schedules")
public class ScheduleWorkshopFromDatabase {
    private final SessionFactory sessionFactory;

    private TimetableQuery timetableQuery;

    LocalDateTime startTime = LocalDateTime.now().minusDays(LocalDateTime.now().getDayOfWeek().getValue()-1).minusHours(LocalDateTime.now().getHour()).minusMinutes(LocalDateTime.now().getMinute());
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
            List<WorkProjectSeries> list = workshopSeriesBuilderList.stream()
                    .map(WorkshopSeriesBuilder::build).toList();
                    list.forEach(session::persist);
            List<Event> events = workshopSeriesBuilderList.stream().map(WorkshopSeriesBuilder::getScheduleEvents).flatMap(Collection::stream).toList();
            events.forEach(session::persist);
            Set<WorkTaskSeries> workTaskSeries = list.stream().map(WorkProjectSeries::getServiceProducts).flatMap(Set::stream).collect(Collectors.toSet());
            workTaskSeries.forEach(session::persist);

        }
    }



    private void prepareBuild(Session session) {
        List<CycleSubspanJoin> allCycleSubspanJoins = HibernateFind.findAllCycleSubspanJoins(session);
        timetableQuery = new TimetableQuery(allCycleSubspanJoins);
        List<WorkTask> allOpenWorkTasks = HibernateFind.findAllOpenWorkshopTasks(session);
        Set<WorkTaskType> workTaskTypes = allOpenWorkTasks.stream().map(WorkTask::getWorkTaskType).collect(Collectors.toSet());
        List<ServiceCompetency> serviceCompetencyList = HibernateFind.findServiceCompetenciesByServiceProductTypes(session, workTaskTypes).stream().filter(serviceCompetency -> !(serviceCompetency.getProviderRole().getParty() instanceof PartyProxy partyProxy)).toList();
        Set<ProviderRole> providerRoleSet = serviceCompetencyList.stream().map(ServiceCompetency::getProviderRole).collect(Collectors.toSet());
        List<ProviderAvailability> providerAvailabilityList = HibernateFind.findProviderAvailabilitiesFromProviderRoleSet(session, providerRoleSet);
        Map<ProviderRole, List<ProviderAvailability>> providerRoleAvailabilityMap = providerAvailabilityList.stream().collect(Collectors.groupingBy(ProviderAvailability::getProviderRole));
        Map<WorkTaskType, List<ServiceCompetency>> productTypeListMap = serviceCompetencyList.stream().collect(Collectors.groupingBy(ServiceCompetency::getServiceProductType));
        WorkshopWorkerPoolManager workshopWorkerPoolManager = new WorkshopWorkerPoolManager(productTypeListMap, providerRoleAvailabilityMap, timetableQuery, startTime);
        List<WorkshopSeriesBuilder> workshopSeriesBuilderList = allOpenWorkTasks.stream().map(workshopTask -> new WorkshopSeriesBuilder(workshopWorkerPoolManager, workshopTask)).toList();


        workshopTaskQueueBuilder = new WorkshopTaskQueueBuilder(startTime, workshopSeriesBuilderList, workshopWorkerPoolManager);
        workshopBuildMetricExtractor = new WorkshopBuildMetricExtractor();
    }

}
