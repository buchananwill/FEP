package com.futuredyme.Data.Domain.WorkshopScheduling;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.QueueTree.PreComputedQueueProcessor;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTask;
import com.futuredyme.Data.Generic.Calendar.Event;
import com.futuredyme.Data.Generic.Party.PartyProxy;
import com.futuredyme.Data.Generic.Roles.Party.ProviderAvailability;
import com.futuredyme.Data.Generic.Roles.Party.ProviderRole;
import com.futuredyme.Data.Generic.Roles.Party.WorkTaskCompetency;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.Data.Domain.EducationScheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Time.CycleSubspanJoin;
import com.futuredyme.ServiceLayers.Hibernate.Find;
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
        PreComputedQueueProcessor<WorkshopProjectBuilder, WorkshopTime, WorkshopBuildMetric> workshopBuidQueueProcessor = new PreComputedQueueProcessor<>(workshopTaskQueueBuilder, workshopBuildMetricExtractor);
        workshopBuidQueueProcessor.setUseDomainProxies(false);
        Auction.AuctionState auctionState = workshopBuidQueueProcessor.processTaskBatchQueue(1, 60_000);
        if (auctionState.equals(Auction.AuctionState.SUCCESS)) {
            List<WorkshopProjectBuilder> workshopTaskBuilderList = workshopTaskQueueBuilder.getWorkshopSeriesBuilderList();
            List<WorkTask> list = workshopTaskBuilderList.stream()
                    .map(WorkshopProjectBuilder::build).toList();
                    list.forEach(session::persist);
            List<Event> events = workshopTaskBuilderList.stream().map(WorkshopProjectBuilder::getScheduleEvents).flatMap(Collection::stream).toList();
            events.forEach(session::persist);



        }
    }



    private void prepareBuild(Session session) {
        List<CycleSubspanJoin> allCycleSubspanJoins = Find.findAllCycleSubspanJoins(session);
        timetableQuery = new TimetableQuery(allCycleSubspanJoins);
        List<WorkTask> allOpenWorkTasks = Find.findAllOpenWorkshopTasks(session);
        Set<WorkTaskType> workTaskTypes = allOpenWorkTasks.stream().map(WorkTask::getWorkTaskType).collect(Collectors.toSet());
        List<WorkTaskCompetency> workTaskCompetencyList = Find.findServiceCompetenciesByServiceProductTypes(session, workTaskTypes).stream().filter(serviceCompetency -> !(serviceCompetency.getProviderRole().getParty() instanceof PartyProxy partyProxy)).toList();
        Set<ProviderRole> providerRoleSet = workTaskCompetencyList.stream().map(WorkTaskCompetency::getProviderRole).collect(Collectors.toSet());
        List<ProviderAvailability> providerAvailabilityList = Find.findProviderAvailabilitiesFromProviderRoleSet(session, providerRoleSet);
        Map<ProviderRole, List<ProviderAvailability>> providerRoleAvailabilityMap = providerAvailabilityList.stream().collect(Collectors.groupingBy(ProviderAvailability::getProviderRole));
        Map<WorkTaskType, List<WorkTaskCompetency>> productTypeListMap = workTaskCompetencyList.stream().collect(Collectors.groupingBy(WorkTaskCompetency::getWorkTaskType));
        WorkshopWorkerPoolManager workshopWorkerPoolManager = new WorkshopWorkerPoolManager(productTypeListMap, providerRoleAvailabilityMap, timetableQuery, startTime);
        List<WorkshopProjectBuilder> workshopTaskBuilderList = allOpenWorkTasks.stream().map(workshopTask -> new WorkshopProjectBuilder(workshopWorkerPoolManager, workshopTask)).toList();


        workshopTaskQueueBuilder = new WorkshopTaskQueueBuilder(startTime, workshopTaskBuilderList, workshopWorkerPoolManager);
        workshopBuildMetricExtractor = new WorkshopBuildMetricExtractor();
    }

}
