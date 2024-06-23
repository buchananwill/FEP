package com.futuredyme.ServiceLayers.V1.Services;

import com.futuredyme.EducationScheduling.Boxes.BoxTools.CycleBoxTessellator;
import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.WorkProjectSeriesFactory;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.CycleTessellatable;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.CycleWorkerGrouping;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.EducationScheduling.Cache.TimetableQuery;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesUnit;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Algorithms.Tessellation.TessellationSolver;
import com.futuredyme.ServiceLayers.Hibernate.Find;
import jakarta.annotation.PostConstruct;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.EducationScheduling.DataAnalysis.Benchmark.ARBITRARY_JUDD_CONTACT_TIME_LIMIT;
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
                    CAROUSEL_WORK_TASK_TYPE,
                    GENERAL
            );

            List<CycleSubspanJoin> cycleSubspanJoins = Find.findAllCycleSubspanJoins(session);

            TimetableQuery timetableQuery = new TimetableQuery(cycleSubspanJoins);

            List<WorkProjectSeries> workProjectSeriessByScheduleId = Find.findServiceProductCyclesByScheduleId(session, scheduleId);

            Map<KnowledgeDomain, List<WorkProjectSeries>> cyclesGroupedByKnowledgeDomain = workProjectSeriessByScheduleId.stream().collect(Collectors.groupingBy(serviceProductSeries -> serviceProductSeries.getServiceProductCycleSchema().getKnowledgeDomain()));

            Set<Long> serviceProductTypeIdSet = workProjectSeriessByScheduleId.stream()
                    .map(WorkProjectSeries::getServiceProductCycleSchema)
                    .map(WorkProjectSeriesSchema::getWorkTaskType)
                    .map(WorkTaskType::getId)
                    .collect(Collectors.toSet());

            List<WorkTaskType> workTaskTypesByIdSet = Find.findServiceProductTypesByIdSet(session, serviceProductTypeIdSet);

            Set<Long> knowledgeDomainIdSet = workTaskTypesByIdSet.stream().map(WorkTaskType::getKnowledgeDomain).map(KnowledgeDomain::getId).collect(Collectors.toSet());

            // No government and politics teachers for some reason??
            List<ProviderRole> servicePersonProvidersByKnowledgeDomainIdSet = Find.findPersonProvidersByKnowledgeDomainIdSet(session, knowledgeDomainIdSet);

            Map<KnowledgeDomain, List<ProviderRole>> collect = servicePersonProvidersByKnowledgeDomainIdSet.stream().collect(Collectors.groupingBy(ProviderRole::getKnowledgeDomain));

            // Copy over the code from the benchmark concurrency, but use deep copy instead of shallow copy for the cycles.

            List<TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping>> masterTeacherBoxList = new ArrayList<>();

            for (KnowledgeDomain key : cyclesGroupedByKnowledgeDomain.keySet()) {
                System.out.println("Key= " + key);
                if (nonAssignedSubjects.contains(key.getName())) continue;
                List<ProviderRole> providerRoles = collect.get(key);
                if (providerRoles ==null || providerRoles.isEmpty()) continue;

                Deque<ProviderRole> providerRoleDeque = new ArrayDeque<>(providerRoles);

                List<WorkProjectSeries> nextSubjectSet = cyclesGroupedByKnowledgeDomain.get(key);

                if (nextSubjectSet == null || nextSubjectSet.isEmpty()) continue;

                Set<WorkTaskTypeBandwidthToken> tokenSet = new HashSet<>();

                List<WorkProjectSeries> cyclesList = new ArrayList<>(nextSubjectSet);
                List<WorkProjectSeries> workProjectSeriesList = nextSubjectSet.stream()
                        .filter(lessonCycle -> lessonCycle.getWorkTaskTypeBandwidthToken().getValue() > 0)
                        .toList();
                for (WorkProjectSeries workProjectSeries : workProjectSeriesList
                ) {
                    WorkTaskTypeBandwidthToken workTaskTypeBandwidthToken = workProjectSeries.getWorkTaskTypeBandwidthToken();
                    if (!tokenSet.contains(workTaskTypeBandwidthToken)) {
                        float requiredTeachersNumber = workTaskTypeBandwidthToken.getValue();
                        for (int teacher = 1; teacher < requiredTeachersNumber; teacher++) {
                            cyclesList.add(workProjectSeries.deepCopyThisCycle());
                        }
                        tokenSet.add(workTaskTypeBandwidthToken);
                    }
                }
                System.out.println("Number of periods in " + cyclesList.size() + " " + key + " cycles: " + cyclesList.stream().mapToInt(WorkProjectSeries::getSize).sum());
                List<CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping>> nextUntessellatedList = new ArrayList<>();
                        cyclesList.stream()
                        .map(CycleTessellatable::new)
                        .forEach(nextUntessellatedList::add);
                TessellationSolver<WorkProjectSeriesFactory, CycleWorkerGrouping> myFirstTessellator = new CycleBoxTessellator(timetableQuery);
                System.out.println("Beginning Tessellation");
                if (myFirstTessellator.solve(nextUntessellatedList, ARBITRARY_JUDD_CONTACT_TIME_LIMIT)) {
                    Set<TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping>> boxTessellatorSet = myFirstTessellator.getTessellatedItems();
                    int numBoxes = boxTessellatorSet.size();
                    if (boxTessellatorSet.isEmpty()) continue;
                    System.out.println("Number of boxes created: " + numBoxes);
                    Set<NoOverlapDomainBox> subjectCycleBoxSet = boxTessellatorSet
                            .stream()
                            .map(timetablePeriodTessellationBox -> (NoOverlapDomainBox) timetablePeriodTessellationBox)
                            .collect(Collectors.toSet());

                    int numOfPeriods = subjectCycleBoxSet.stream().map(NoOverlapDomainBox::getContents).mapToInt(set -> set.stream().mapToInt(CanTessellate::getSize).sum()).sum();
                    System.out.println("Number of periods in the box set: " + numOfPeriods);
                    System.out.println("Ratio periods per box: " + (numOfPeriods / numBoxes));
                    System.out.println(" ");
                    masterTeacherBoxList.addAll(boxTessellatorSet);
                    ArrayDeque<TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping>> tessellationBoxes = new ArrayDeque<>();
                    tessellationBoxes.addAll(boxTessellatorSet);
                    List<TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping>> tessellationBoxArrayList = new ArrayList<>(tessellationBoxes);
                    List<WorkTaskSeriesUnit> clearanceList = new ArrayList<>();
                    for (int i = 0; i < providerRoleDeque.size(); i++) {
                        if (i >= tessellationBoxArrayList.size()) break;
                        TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryTessellationBox = tessellationBoxArrayList.get(i);
                        if (cycleFactoryTessellationBox == null) continue;
                        if (cycleFactoryTessellationBox.getContents().isEmpty()) continue;
                        cycleFactoryTessellationBox
                                .getContents()
                                .stream()
                                .map(cycleFactoryCanTessellate -> (CycleTessellatable) cycleFactoryCanTessellate)
                                .map(CycleTessellatable::getServiceProductSeries)
                                .forEach(serviceProductSeries -> serviceProductSeries.getWorkTaskSeriesSetView().forEach(serviceProduct -> {
                                    clearanceList.addAll(serviceProduct.clearDeliveries());
                                }));
                    }
                    clearanceList.forEach(session::remove);
                    session.flush();
                    while (!providerRoleDeque.isEmpty() && !tessellationBoxes.isEmpty()) {
                        ProviderRole poll = providerRoleDeque.poll();
                        TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryTessellationBox = tessellationBoxes.poll();
                        if (cycleFactoryTessellationBox == null) continue;
                        if (cycleFactoryTessellationBox.getContents().isEmpty()) continue;
                        cycleFactoryTessellationBox
                                .getContents()
                                .stream()
                                .map(cycleFactoryCanTessellate -> (WorkProjectSeries) cycleFactoryCanTessellate)
                                .forEach(serviceProductSeries -> serviceProductSeries.getWorkTaskSeriesSetView().forEach(workTaskSeries -> {
                                    workTaskSeries.setProviderRole(poll);
                                }));
                    }
                }


            }
//            for (TessellationBox<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryTessellationBox : masterTeacherBoxList) {
//                Set<CanTessellate<CycleFactory, CycleFactoryWorkerGrouping>> set = cycleFactoryTessellationBox.getContents();
//                for (CanTessellate<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryCanTessellate : set) {
//                    if (cycleFactoryCanTessellate instanceof ServiceProductCycle serviceProductSeries)
//                        session.persist(serviceProductSeries);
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
