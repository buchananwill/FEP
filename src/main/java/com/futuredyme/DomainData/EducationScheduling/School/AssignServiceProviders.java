package com.futuredyme.DomainData.EducationScheduling.School;

import com.futuredyme.DomainData.EducationScheduling.Boxes.CycleBoxTessellator;
import com.futuredyme.DomainData.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import com.futuredyme.DomainData.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.DomainData.EducationScheduling.Cycle.CycleTessellatable;
import com.futuredyme.DomainData.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.DomainData.EducationScheduling.Cycle.KnowledgeDomainBandwidthToken;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.GenericData.Scheduling.Functions.TimetableQuery;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspanJoin;
import com.futuredyme.GenericData.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductDelivery;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.GenericData.Services.ServiceProductType;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Algorithms.Tessellation.TessellationSolver;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound.HibernateQuery;
import jakarta.annotation.PostConstruct;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.DomainData.EducationScheduling.DataAnalysis.Benchmark.ARBITRARY_JUDD_CONTACT_TIME_LIMIT;
import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.*;
import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.GENERAL;

@Component
@Profile("assign")
public class AssignServiceProviders {

    private final SessionFactory sessionFactory;

    public AssignServiceProviders(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public void replaceProxiesWithPersons(Integer scheduleId) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();

            Set<String> nonAssignedSubjects = Set.of(GAMES,
                    FORM_PERIOD,
                    LEARNING_DEVELOPMENT,
                    REGISTRATION,
                    CAROUSEL_SERVICE_PRODUCT_TYPE,
                    GENERAL
            );

            List<CycleSubspanJoin> cycleSubspanJoins = HibernateQuery.findAllCycleSubspanJoins(session);

            TimetableQuery timetableQuery = new TimetableQuery(cycleSubspanJoins);

            List<ServiceProductSeries> serviceProductCyclesByScheduleId = HibernateQuery.findServiceProductCyclesByScheduleId(session, scheduleId);

            Map<KnowledgeDomain, List<ServiceProductSeries>> cyclesGroupedByKnowledgeDomain = serviceProductCyclesByScheduleId.stream().collect(Collectors.groupingBy(serviceProductCycle -> serviceProductCycle.getServiceProductCycleSchema().getKnowledgeDomain()));

            Set<Integer> serviceProductTypeIdSet = serviceProductCyclesByScheduleId.stream().map(ServiceProductSeries::getServiceProductCycleSchema).map(ServiceProductSeriesSchema::getServiceProductType).map(ServiceProductType::getId).collect(Collectors.toSet());

            List<ServiceProductType> serviceProductTypesByIdSet = HibernateQuery.findServiceProductTypesByIdSet(session, serviceProductTypeIdSet);

            Set<Integer> knowledgeDomainIdSet = serviceProductTypesByIdSet.stream().map(ServiceProductType::getKnowledgeDomain).map(KnowledgeDomain::getId).collect(Collectors.toSet());

            // No government and politics teachers for some reason??
            List<ProviderPartyRole> servicePersonProvidersByKnowledgeDomainIdSet = HibernateQuery.findServicePersonProvidersByKnowledgeDomainIdSet(session, knowledgeDomainIdSet);

            Map<KnowledgeDomain, List<ProviderPartyRole>> collect = servicePersonProvidersByKnowledgeDomainIdSet.stream().collect(Collectors.groupingBy(ProviderPartyRole::getKnowledgeDomain));

            // Copy over the code from the benchmark concurrency, but use deep copy instead of shallow copy for the cycles.

            List<TessellationBox<CycleFactory, CycleWorkerGrouping>> masterTeacherBoxList = new ArrayList<>();

            for (KnowledgeDomain key : cyclesGroupedByKnowledgeDomain.keySet()) {
                System.out.println("Key= " + key);
                if (nonAssignedSubjects.contains(key.getName())) continue;
                List<ProviderPartyRole> providerPartyRoles = collect.get(key);
                if (providerPartyRoles ==null || providerPartyRoles.isEmpty()) continue;

                Deque<ProviderPartyRole> providerPartyRoleDeque = new ArrayDeque<>(providerPartyRoles);

                List<ServiceProductSeries> nextSubjectSet = cyclesGroupedByKnowledgeDomain.get(key);

                if (nextSubjectSet == null || nextSubjectSet.isEmpty()) continue;

                Set<KnowledgeDomainBandwidthToken> tokenSet = new HashSet<>();

                List<ServiceProductSeries> cyclesList = new ArrayList<>(nextSubjectSet);
                List<ServiceProductSeries> serviceProductSeriesList = nextSubjectSet.stream()
                        .filter(lessonCycle -> lessonCycle.getKnowledgeDomainBandwidthToken().getValue() > 0)
                        .toList();
                for (ServiceProductSeries serviceProductSeries : serviceProductSeriesList
                ) {
                    KnowledgeDomainBandwidthToken knowledgeDomainBandwidthToken = serviceProductSeries.getKnowledgeDomainBandwidthToken();
                    if (!tokenSet.contains(knowledgeDomainBandwidthToken)) {
                        float requiredTeachersNumber = knowledgeDomainBandwidthToken.getValue();
                        for (int teacher = 1; teacher < requiredTeachersNumber; teacher++) {
                            cyclesList.add(serviceProductSeries.deepCopyThisCycle());
                        }
                        tokenSet.add(knowledgeDomainBandwidthToken);
                    }
                }
                System.out.println("Number of periods in " + cyclesList.size() + " " + key + " cycles: " + cyclesList.stream().mapToInt(ServiceProductSeries::getSize).sum());
                List<CanTessellate<CycleFactory, CycleWorkerGrouping>> nextUntessellatedList = new ArrayList<>();
                        cyclesList.stream()
                        .map(serviceProductSeries -> new CycleTessellatable(serviceProductSeries))
                        .forEach(nextUntessellatedList::add);
                TessellationSolver<CycleFactory, CycleWorkerGrouping> myFirstTessellator = new CycleBoxTessellator(timetableQuery);
                System.out.println("Beginning Tessellation");
                if (myFirstTessellator.solve(nextUntessellatedList, ARBITRARY_JUDD_CONTACT_TIME_LIMIT)) {
                    Set<TessellationBox<CycleFactory, CycleWorkerGrouping>> boxTessellatorSet = myFirstTessellator.getTessellatedItems();
                    int numBoxes = boxTessellatorSet.size();
                    if (boxTessellatorSet.isEmpty()) continue;
                    System.out.println("Number of boxes created: " + numBoxes);
                    Set<MultiLayerCycleBox> subjectCycleBoxSet = boxTessellatorSet
                            .stream()
                            .map(timetablePeriodTessellationBox -> (MultiLayerCycleBox) timetablePeriodTessellationBox)
                            .collect(Collectors.toSet());

                    int numOfPeriods = subjectCycleBoxSet.stream().map(MultiLayerCycleBox::getContents).mapToInt(set -> set.stream().mapToInt(CanTessellate::getSize).sum()).sum();
                    System.out.println("Number of periods in the box set: " + numOfPeriods);
                    System.out.println("Ratio periods per box: " + (numOfPeriods / numBoxes));
                    System.out.println(" ");
                    masterTeacherBoxList.addAll(boxTessellatorSet);
                    ArrayDeque<TessellationBox<CycleFactory, CycleWorkerGrouping>> tessellationBoxes = new ArrayDeque<>();
                    tessellationBoxes.addAll(boxTessellatorSet);
                    List<TessellationBox<CycleFactory, CycleWorkerGrouping>> tessellationBoxArrayList = new ArrayList<>(tessellationBoxes);
                    List<ServiceProductDelivery> clearanceList = new ArrayList<>();
                    for (int i = 0; i < providerPartyRoleDeque.size(); i++) {
                        if (i >= tessellationBoxArrayList.size()) break;
                        TessellationBox<CycleFactory, CycleWorkerGrouping> cycleFactoryTessellationBox = tessellationBoxArrayList.get(i);
                        if (cycleFactoryTessellationBox == null) continue;
                        if (cycleFactoryTessellationBox.getContents().isEmpty()) continue;
                        cycleFactoryTessellationBox
                                .getContents()
                                .stream()
                                .map(cycleFactoryCanTessellate -> (CycleTessellatable) cycleFactoryCanTessellate)
                                .map(CycleTessellatable::getServiceProductSeries)
                                .forEach(serviceProductCycle -> serviceProductCycle.getServiceProducts().forEach(serviceProduct -> {
                                    clearanceList.addAll(serviceProduct.clearDeliveries());
                                }));
                    }
                    clearanceList.forEach(session::remove);
                    session.flush();
                    while (!providerPartyRoleDeque.isEmpty() && !tessellationBoxes.isEmpty()) {
                        ProviderPartyRole poll = providerPartyRoleDeque.poll();
                        TessellationBox<CycleFactory, CycleWorkerGrouping> cycleFactoryTessellationBox = tessellationBoxes.poll();
                        if (cycleFactoryTessellationBox == null) continue;
                        if (cycleFactoryTessellationBox.getContents().isEmpty()) continue;
                        cycleFactoryTessellationBox
                                .getContents()
                                .stream()
                                .map(cycleFactoryCanTessellate -> (ServiceProductSeries) cycleFactoryCanTessellate)
                                .forEach(serviceProductCycle -> serviceProductCycle.getServiceProducts().forEach(serviceProduct -> {
                                    serviceProduct.setProviderPartyRole(poll);
                                }));
                    }
                }


            }
//            for (TessellationBox<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryTessellationBox : masterTeacherBoxList) {
//                Set<CanTessellate<CycleFactory, CycleFactoryWorkerGrouping>> set = cycleFactoryTessellationBox.getContents();
//                for (CanTessellate<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryCanTessellate : set) {
//                    if (cycleFactoryCanTessellate instanceof ServiceProductCycle serviceProductCycle)
//                        session.persist(serviceProductCycle);
//                }
//            }
            session.flush();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
        }
    }

    @PostConstruct
    public void run() {
        replaceProxiesWithPersons(1);
    }

}
