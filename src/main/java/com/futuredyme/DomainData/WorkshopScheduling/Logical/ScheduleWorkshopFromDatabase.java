package com.futuredyme.DomainData.WorkshopScheduling.Logical;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.QueueTree.PreComputedQueueProcessor;
import com.futuredyme.DomainData.WorkshopScheduling.Entities.WorkTask;
import com.futuredyme.GenericData.Calendar.Event;
import com.futuredyme.GenericData.PhysicalEntities.Party.PartyProxy;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderAvailability;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderRole;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ServiceCompetency;
import com.futuredyme.GenericData.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProduct;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.GenericData.Timetables.Functions.TimetableQuery;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspanJoin;
import com.futuredyme.ServiceLayers.Inbound.HibernateQuery;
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
            List<ServiceProductSeries> list = workshopSeriesBuilderList.stream()
                    .map(WorkshopSeriesBuilder::build).toList();
                    list.forEach(session::persist);
            List<Event> events = workshopSeriesBuilderList.stream().map(WorkshopSeriesBuilder::getScheduleEvents).flatMap(Collection::stream).toList();
            events.forEach(session::persist);
            Set<ServiceProduct> serviceProducts = list.stream().map(ServiceProductSeries::getServiceProducts).flatMap(Set::stream).collect(Collectors.toSet());
            serviceProducts.forEach(session::persist);

        }
    }



    private void prepareBuild(Session session) {
        List<CycleSubspanJoin> allCycleSubspanJoins = HibernateQuery.findAllCycleSubspanJoins(session);
        timetableQuery = new TimetableQuery(allCycleSubspanJoins);
        List<WorkTask> allOpenWorkTasks = HibernateQuery.findAllOpenWorkshopTasks(session);
        Set<ServiceProductType> serviceProductTypes = allOpenWorkTasks.stream().map(WorkTask::getServiceProductSeriesSchema).map(ServiceProductSeriesSchema::getServiceProductType).collect(Collectors.toSet());
        List<ServiceCompetency> serviceCompetencyList = HibernateQuery.findServiceCompetenciesByServiceProductTypes(session, serviceProductTypes).stream().filter(serviceCompetency -> !(serviceCompetency.getProviderRole().getParty() instanceof PartyProxy partyProxy)).toList();
        Set<ProviderRole> providerRoleSet = serviceCompetencyList.stream().map(ServiceCompetency::getProviderRole).collect(Collectors.toSet());
        List<ProviderAvailability> providerAvailabilityList = HibernateQuery.findProviderAvailabilitiesFromProviderRoleSet(session, providerRoleSet);
        Map<ProviderRole, List<ProviderAvailability>> providerRoleAvailabilityMap = providerAvailabilityList.stream().collect(Collectors.groupingBy(ProviderAvailability::getProviderRole));
        Map<ServiceProductType, List<ServiceCompetency>> productTypeListMap = serviceCompetencyList.stream().collect(Collectors.groupingBy(ServiceCompetency::getServiceProductType));
        WorkshopWorkerPoolManager workshopWorkerPoolManager = new WorkshopWorkerPoolManager(productTypeListMap, providerRoleAvailabilityMap, timetableQuery, startTime);
        List<WorkshopSeriesBuilder> workshopSeriesBuilderList = allOpenWorkTasks.stream().map(workshopTask -> new WorkshopSeriesBuilder(workshopWorkerPoolManager, workshopTask)).toList();


        workshopTaskQueueBuilder = new WorkshopTaskQueueBuilder(startTime, workshopSeriesBuilderList, workshopWorkerPoolManager);
        workshopBuildMetricExtractor = new WorkshopBuildMetricExtractor();
    }

}
