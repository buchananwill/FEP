package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxTessellatorV2;
import com.futuredyme.Data.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryWorkerGrouping;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.KnowledgeDomainBandwidthToken;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanJoin;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductDelivery;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Data.Tessellation.TessellationSolver;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Inbound.HibernateQuery;
import jakarta.annotation.PostConstruct;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Data.EducationScheduling.DataAnalysis.Benchmark.ARBITRARY_JUDD_CONTACT_TIME_LIMIT;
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

            List<ServiceProductCycle> serviceProductCyclesByScheduleId = HibernateQuery.findServiceProductCyclesByScheduleId(session, scheduleId);

            Map<KnowledgeDomain, List<ServiceProductCycle>> cyclesGroupedByKnowledgeDomain = serviceProductCyclesByScheduleId.stream().collect(Collectors.groupingBy(serviceProductCycle -> serviceProductCycle.getServiceProductCycleSchema().getKnowledgeDomain()));

            Set<Integer> serviceProductTypeIdSet = serviceProductCyclesByScheduleId.stream().map(ServiceProductCycle::getServiceProductCycleSchema).map(ServiceProductCycleSchema::getServiceProductType).map(ServiceProductType::getId).collect(Collectors.toSet());

            List<ServiceProductType> serviceProductTypesByIdSet = HibernateQuery.findServiceProductTypesByIdSet(session, serviceProductTypeIdSet);

            Set<Integer> knowledgeDomainIdSet = serviceProductTypesByIdSet.stream().map(ServiceProductType::getKnowledgeDomain).map(KnowledgeDomain::getId).collect(Collectors.toSet());

            // No government and politics teachers for some reason??
            List<ProviderPartyRole> servicePersonProvidersByKnowledgeDomainIdSet = HibernateQuery.findServicePersonProvidersByKnowledgeDomainIdSet(session, knowledgeDomainIdSet);

            Map<KnowledgeDomain, List<ProviderPartyRole>> collect = servicePersonProvidersByKnowledgeDomainIdSet.stream().collect(Collectors.groupingBy(ProviderPartyRole::getKnowledgeDomain));

            // Copy over the code from the benchmark concurrency, but use deep copy instead of shallow copy for the cycles.

            List<TessellationBox<CycleFactory, CycleFactoryWorkerGrouping>> masterTeacherBoxList = new ArrayList<>();

            for (KnowledgeDomain key : cyclesGroupedByKnowledgeDomain.keySet()) {
                System.out.println("Key= " + key);
                if (nonAssignedSubjects.contains(key.getName())) continue;
                List<ProviderPartyRole> providerPartyRoles = collect.get(key);
                if (providerPartyRoles ==null || providerPartyRoles.isEmpty()) continue;

                Deque<ProviderPartyRole> providerPartyRoleDeque = new ArrayDeque<>(providerPartyRoles);

                List<ServiceProductCycle> nextSubjectSet = cyclesGroupedByKnowledgeDomain.get(key);

                if (nextSubjectSet == null || nextSubjectSet.isEmpty()) continue;

                Set<KnowledgeDomainBandwidthToken> tokenSet = new HashSet<>();

                List<ServiceProductCycle> cyclesList = new ArrayList<>(nextSubjectSet);
                List<ServiceProductCycle> serviceProductCycles = nextSubjectSet.stream()
                        .filter(lessonCycle -> lessonCycle.getKnowledgeDomainBandwidthToken().getValue() > 0)
                        .toList();
                for (ServiceProductCycle serviceProductCycle : serviceProductCycles
                ) {
                    KnowledgeDomainBandwidthToken knowledgeDomainBandwidthToken = serviceProductCycle.getKnowledgeDomainBandwidthToken();
                    if (!tokenSet.contains(knowledgeDomainBandwidthToken)) {
                        float requiredTeachersNumber = knowledgeDomainBandwidthToken.getValue();
                        for (int teacher = 1; teacher < requiredTeachersNumber; teacher++) {
                            cyclesList.add(serviceProductCycle.deepCopyThisCycle());
                        }
                        tokenSet.add(knowledgeDomainBandwidthToken);
                    }
                }
                System.out.println("Number of periods in " + cyclesList.size() + " " + key + " cycles: " + cyclesList.stream().mapToInt(ServiceProductCycle::getSize).sum());
                List<CanTessellate<CycleFactory, CycleFactoryWorkerGrouping>> nextUntessellatedList = new ArrayList<>(cyclesList);
                TessellationSolver<CycleFactory, CycleFactoryWorkerGrouping> myFirstTessellator = new CycleBoxTessellatorV2(key, timetableQuery);
                System.out.println("Beginning Tessellation");
                if (myFirstTessellator.solve(nextUntessellatedList, ARBITRARY_JUDD_CONTACT_TIME_LIMIT)) {
                    Set<TessellationBox<CycleFactory, CycleFactoryWorkerGrouping>> boxTessellatorSet = myFirstTessellator.getTessellatedItems();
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
                    ArrayDeque<TessellationBox<CycleFactory, CycleFactoryWorkerGrouping>> tessellationBoxes = new ArrayDeque<>();
                    tessellationBoxes.addAll(boxTessellatorSet);
                    List<TessellationBox<CycleFactory, CycleFactoryWorkerGrouping>> tessellationBoxArrayList = new ArrayList<>(tessellationBoxes);
                    List<ServiceProductDelivery> clearanceList = new ArrayList<>();
                    for (int i = 0; i < providerPartyRoleDeque.size(); i++) {
                        if (i >= tessellationBoxArrayList.size()) break;
                        TessellationBox<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryTessellationBox = tessellationBoxArrayList.get(i);
                        if (cycleFactoryTessellationBox == null) continue;
                        if (cycleFactoryTessellationBox.getContents().isEmpty()) continue;
                        cycleFactoryTessellationBox
                                .getContents()
                                .stream()
                                .map(cycleFactoryCanTessellate -> (ServiceProductCycle) cycleFactoryCanTessellate)
                                .forEach(serviceProductCycle -> serviceProductCycle.getServiceProducts().forEach(serviceProduct -> {
                                    clearanceList.addAll(serviceProduct.clearDeliveries());
                                }));
                    }
                    clearanceList.forEach(session::remove);
                    session.flush();
                    while (!providerPartyRoleDeque.isEmpty() && !tessellationBoxes.isEmpty()) {
                        ProviderPartyRole poll = providerPartyRoleDeque.poll();
                        TessellationBox<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryTessellationBox = tessellationBoxes.poll();
                        if (cycleFactoryTessellationBox == null) continue;
                        if (cycleFactoryTessellationBox.getContents().isEmpty()) continue;
                        cycleFactoryTessellationBox
                                .getContents()
                                .stream()
                                .map(cycleFactoryCanTessellate -> (ServiceProductCycle) cycleFactoryCanTessellate)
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
