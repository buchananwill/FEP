package com.futuredyme.Data.EducationScheduling.School.Builders;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.*;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactoryBuilder;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactoryRegistryReadOnly;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.EducationScheduling.School.*;
import com.futuredyme.Data.HungarianAuction.Elements.*;
import com.futuredyme.Data.HungarianAuction.Elements.RedundantSeeming.TaskPool;
import com.futuredyme.Data.HungarianAuction.Process.AuctionHouse;
import com.futuredyme.Data.HungarianAuction.Process.DomainLimitedAuctionHouse;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.AlertLevel;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;
import com.futuredyme.Development.TimerLogger;
import com.futuredyme.Sandbox.YearGroup;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class SchoolBuilderBreadthFirst implements RaisePriorityAllocation<CycleFactory>, SchoolBuilderInterface {
    private final CycleFactoryBuilder cycleFactoryBuilder;
    private final CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly;
    private final CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly;
    private final CycleBoxBuilder cycleBoxBuilder;
    private final AuctionHouse<CycleFactory> auctionHouse = new DomainLimitedAuctionHouse<>();
    private List<TessellationBox<CycleFactory>> currentAllocationHierarchy;

    public SchoolBuilderBreadthFirst(CycleBoxBuilder cycleBoxBuilder, CycleFactoryBuilder cycleFactoryBuilder) {
        this.cycleFactoryBuilder = cycleFactoryBuilder;
        this.cycleFactoryRegistryReadOnly = cycleFactoryBuilder.getCycleFactoryRegistry();
        this.cycleBoxBuilder = cycleBoxBuilder;
        this.cycleBoxRegistryReadOnly = cycleBoxBuilder.getCycleBoxReadQueries();

        cycleBoxBuilder.setRaisePriorityAllocation(this);
    }

    /**
     * 1. Build boxes for all the students, forms, intersecting subjects and year group subjects.
     * 2. Initialise all the cycle factories. <br/>
     * RULES FOR ALLOCATION: <br/>
     * 3. Alert system needs to check both day-height and day breadth availability. <br/>
     * 4. Check from the period perspective - are any periods only able to host a single remaining subject?<br/>
     * 5. Check from the subject perspective - are there any subjects that cannot complete a viable allocation without a specific remaining period?<br/>
     * 6. If none of those conditions are triggered, try to allocate as many subjects at once as possible, at whatever box level is allocating.<br/>
     * 7. Always include at least enough days to allocate a lesson time to every allocation entrant.<br/>
     * 8. Include days in tiers of the remaining availability of lesson times. Stop including tiers when days >= number of entrants.<br/>
     * 9. Each day can only allocate to a single subject in each round. Each subject considers all the available lesson times, and the cost for that day is the lowest cost available on that day to that subject.<br/>
     */
    @Override
    public void buildYearGroup(List<Student> studentsToAllocate, YearGroup yearGroup, List<Set<Course>> electiveChoices, int formGroupSize) {
        TimerLogger timerLogger = new TimerLogger();
        timerLogger.log("Beginning year group allocation: " + yearGroup.toString());

        timerLogger.log("Make the form boxes first.");
        List<MultiLayerCycleBox<Student>> formGroupBoxes = cycleBoxBuilder.createFormGroupCycleBoxes(yearGroup, studentsToAllocate, formGroupSize);


        timerLogger.log("Make the Highest Level Box Next.");
        MultiLayerCycleBox<Student> yearGroupCycleBox = generateYearGroupBox(yearGroup);
        formGroupBoxes.forEach(yearGroupCycleBox::alignBox);
        timerLogger.log("Done");

        // Generate intersecting boxes. Inserts into hierarchy between form and year.
        timerLogger.log("Generate partially intersecting cycles and boxes.");
        generateIntersectingBoxes(formGroupBoxes, yearGroup);
        timerLogger.log("Done");

        // Initialise the lowest level factories next.
        timerLogger.log("Initialise the lowest level factories next.");
        initFormGroupCycleFactories(yearGroup, formGroupBoxes);
        timerLogger.log("Done");

        // Initialise the intersecting factories if needed.
        initIntersectingFactories(yearGroup);

        // Initialise the yearGroup cycles.
        timerLogger.log("Generate the yearGroup cycle factories.");
        initYearGroupFactories(yearGroup, electiveChoices);
        timerLogger.log("Done");

        // EnQueue the yearGroup cycles.
        timerLogger.log("Build the factory hierarchy queue");
        this.currentAllocationHierarchy = new ArrayList<>();
        currentAllocationHierarchy.add(cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup));

        // EnQueue the intersecting cycles.
        currentAllocationHierarchy.addAll(cycleBoxRegistryReadOnly.getIntersectingBoxes(yearGroup));
        // Enqueue the independent cycles.
        currentAllocationHierarchy.addAll(cycleBoxRegistryReadOnly.getFormGroupBoxes(yearGroup));
        timerLogger.log("Done");

        StringBuilder stringBuilder = new StringBuilder();

        currentAllocationHierarchy.forEach(list -> stringBuilder.append("Next factory list: \n ").append(list).append("\n ---- \n"));

        timerLogger.log(stringBuilder.toString());

        timerLogger.log("Commence allocation");
        currentAllocationHierarchy.forEach(this::engageAllocationTree);


        timerLogger.log("Done");

        timerLogger.printLog();

        System.out.flush();

//        buildCompletedCycles(yearGroup);

//        studentsToAllocate.forEach(this::enrollStudent);
    }

    private void engageAllocationTree(TessellationBox<CycleFactory> tessellationBox) {
        List<? extends CycleFactory> factoriesForBox = cycleFactoryRegistryReadOnly.getFactoriesForBox(tessellationBox);

        while (true) {
            int currentTokenSize = factoriesForBox.stream().map(CycleFactory::getMaxUnallocatedTokenSize).max(Comparator.naturalOrder()).orElse(0);
            if (currentTokenSize==0) return;

            List<? extends CycleFactory> cycleFactories = factoriesForBox.stream().filter(cycleFactory -> cycleFactory.hasTokensOfSize(currentTokenSize)).toList();
            Set<TaskSource<CycleFactory>> taskSources = cycleFactories.stream().map(cycleFactory -> (TaskSource<CycleFactory>) cycleFactory).collect(Collectors.toSet());

            Set<Worker<CycleFactory>> unMappedWorkersFullHierarchy = tessellationBox.getUnMappedWorkersFullHierarchy();
            Set<WorkerDomain<CycleFactory>> tessellationBoxDomains = tessellationBox.getDomains();

            WorkerPool<CycleFactory> cycleFactoryWorkerPool = new WorkerPool<>(unMappedWorkersFullHierarchy);
            cycleFactoryWorkerPool.setDomains(tessellationBoxDomains);
            Map<CycleFactory, AlertLevel<CycleFactory>> alertLevels = ((AbstractCycleBox<Person>) tessellationBox).getAlertLevels();
            Set<Worker<CycleFactory>> unMappedWorkersFullHierarchy1 = new HashSet<>(tessellationBox.getUnMappedWorkersFullHierarchy());
            calculateAlertThresholdsForSingletonGroupings(alertLevels, unMappedWorkersFullHierarchy1);
            Set<ProtectedWorkers<CycleFactory>> protectedWorkers = computeProtectedWorkers(taskSources.size(), alertLevels, currentTokenSize);
            auctionHouse.holdAuction(cycleFactoryWorkerPool, taskSources, protectedWorkers, currentTokenSize);

            ((AbstractCycleBox<Person>) tessellationBox).notifyFullStack();

        }



    }

    private Set<ProtectedWorkers<CycleFactory>> computeProtectedWorkers(int numberOfAllocationEntrants, Map<CycleFactory, AlertLevel<CycleFactory>> alertLevels, int taskSize) {
        Map<WorkerDomain<CycleFactory>, Set<TaskSource<CycleFactory>>> domainCycleFactorySetMap = new HashMap<>();
        Map<WorkerDomain<CycleFactory>, Set<WorkerGrouping<CycleFactory>>> domainWorkerMap = new HashMap<>();


        int taskBandwidthThisAllocation = numberOfAllocationEntrants * taskSize;
        alertLevels.values().forEach(factoryAlertLevel -> {
            int threshold = factoryAlertLevel.checkThreshold(taskBandwidthThisAllocation);
            if (threshold >= 0) {
                Map<WorkerDomain<CycleFactory>, Set<Worker<CycleFactory>>> protectedWorkers = factoryAlertLevel.getProtectedDomainsMap(threshold);
                for (WorkerDomain<CycleFactory> key:protectedWorkers.keySet()
                     ) {
                    domainCycleFactorySetMap.computeIfAbsent(key, k -> new HashSet<>()).add(factoryAlertLevel.getAlertOwner());
                    domainWorkerMap.computeIfAbsent(key, k-> new HashSet<>()).addAll(protectedWorkers.get(key).stream().map(cycleFactoryWorker -> (WorkerGrouping<CycleFactory>) new LessonTime((TimetablePeriod) cycleFactoryWorker)).collect(Collectors.toSet()));
                }
            }
        });
        return domainCycleFactorySetMap.keySet().stream().map(key -> new ProtectedWorkers<>(domainWorkerMap.get(key), domainCycleFactorySetMap.get(key))).collect(Collectors.toSet());
    }

    private void calculateAlertThresholdsForSingletonGroupings(Map<CycleFactory, AlertLevel<CycleFactory>> alertLevels, Set<Worker<CycleFactory>> availableWorkers) {
        for (Map.Entry<CycleFactory, AlertLevel<CycleFactory>> alertLevelEntry : alertLevels.entrySet()
        ) {
            AlertLevel<CycleFactory> alertLevel = alertLevelEntry.getValue();
            Comparator<WorkerDomain<CycleFactory>> domainResourceComparator = alertLevel.getDomainResourceComparator(availableWorkers);
            ArrayList<WorkerDomain<CycleFactory>> workerDomainArrayList = new ArrayList<>(alertLevel.getUnusedDomains());
            workerDomainArrayList.sort(domainResourceComparator);

            Set<Worker<CycleFactory>> cumulativeWorkers = new HashSet<>();
            for (int domainNumber = 0; domainNumber < workerDomainArrayList.size(); domainNumber++) {
                Set<Worker<CycleFactory>> workersAtThisThreshold = new HashSet<>(cumulativeWorkers);
                Set<Worker<CycleFactory>> workers = new HashSet<>(workerDomainArrayList.get(domainNumber).workersInThisDomain());
                workers.retainAll(availableWorkers);
                workersAtThisThreshold.addAll(workers);
                cumulativeWorkers.addAll(workers);
                int thresholdLevel = alertLevel.getDomainSurplus() - domainNumber;
                if (alertLevel.getDomainSurplus() - domainNumber <= 0)
                    alertLevel.setThreshold(workersAtThisThreshold, thresholdLevel);
            }
        }
    }

    private void checkDomainsForUniqueEmployers() {
        Map<WorkerDomain<CycleFactory>, Set<CycleFactory>> domainsInThisHierarchy = new HashMap<>();
        if (currentAllocationHierarchy==null || currentAllocationHierarchy.isEmpty()) return;
        Set<Integer> remainingTaskSizes = new HashSet<>();

        for (TessellationBox<CycleFactory> tBox : currentAllocationHierarchy) {
            tBox.getDomains().forEach(cycleFactoryWorkerDomain ->
                    domainsInThisHierarchy.computeIfAbsent(
                            cycleFactoryWorkerDomain,
                            k -> new HashSet<>())
            );
            List<? extends CycleFactory> factoriesForBox = cycleFactoryRegistryReadOnly.getFactoriesForBox(tBox);
            if (factoriesForBox==null || factoriesForBox.isEmpty()) continue;
            for (CycleFactory factory:factoriesForBox
                 ) {
                factory.getUnusedDomains()
                        .forEach(cycleFactoryWorkerDomain -> domainsInThisHierarchy.computeIfAbsent(
                                        cycleFactoryWorkerDomain,
                                        k-> new HashSet<>()
                                )
                                .add(factory));
                remainingTaskSizes.addAll(factory.getUnfulfilledTokens().stream().map(EntryToken::size).toList());
            }
        }

        if (remainingTaskSizes.size() > 1) return;

        TessellationBox<CycleFactory> tessellationBox = currentAllocationHierarchy.get(0);
        Set<Worker<CycleFactory>> unMappedWorkersFullHierarchy = tessellationBox.getUnMappedWorkersFullHierarchy();

        for (Map.Entry<WorkerDomain<CycleFactory>, Set<CycleFactory>> domainWithFactoriesSet:
             domainsInThisHierarchy.entrySet()) {
            // Begin by setting up the sets of data we're checking.
            WorkerDomain<CycleFactory> domain = domainWithFactoriesSet.getKey();
            Set<CycleFactory> cycleFactorySet = domainWithFactoriesSet.getValue();
            Set<WorkerGrouping<CycleFactory>> workerGroupings = new HashSet<>(domain.getAllSubDomains());

            // Make sure we've filter unavailable groupings,
            workerGroupings.removeIf(cycleFactoryWorkerGrouping -> !unMappedWorkersFullHierarchy.containsAll(cycleFactoryWorkerGrouping.getWorkerUnits()));

            // And irrelevant groupings.
            workerGroupings.removeIf(cycleFactoryWorkerGrouping -> !remainingTaskSizes.contains(cycleFactoryWorkerGrouping.getSize()));

            // Within this domain, form a map for each grouping to assess how many factories could still employ that grouping.
            Map<WorkerGrouping<CycleFactory>, Set<CycleFactory>> mapWorkerGroupingsToFactories = workerGroupings.stream().collect(Collectors.toMap(
                    Function.identity(),
                    workerGrouping -> cycleFactorySet.stream().filter(cycleFactory -> cycleFactory.workerGroupingIsFeasible(workerGrouping)).collect(Collectors.toSet())
            ));

            // Then check for any groupings only able to be employed by a single factory.
            boolean modified;
            do {
                modified = false;
                for (WorkerGrouping<CycleFactory> workerGrouping : workerGroupings
                ) {
                    Set<CycleFactory> cycleFactoriesForThisGrouping = mapWorkerGroupingsToFactories.get(workerGrouping);
                    if (cycleFactoriesForThisGrouping.size() == 1) {
                        CycleFactory singletonFactory = cycleFactoriesForThisGrouping.stream().toList().get(0);
                        singleSoDokuAllocation(singletonFactory, workerGrouping);

                        // Then remove the factory from all the other workers in the in this domain, and the master set for this domain.
                        mapWorkerGroupingsToFactories.values().forEach(set -> set.remove(singletonFactory));
                        cycleFactorySet.remove(singletonFactory);
                        modified = true;
                    }

                }
                // Need to repeat the loop if we made any modifications, in case the modification results in a new Su Doku allocation appearing in a set that had been previously checked.
            } while (modified);

            // Finally, check the number of factories that are still able to allocate to this domain, and if we have reached parity, run an allocation for the group.

        }

    }

    private void singleSoDokuAllocation(CycleFactory singletonFactory, WorkerGrouping<CycleFactory> singletonWorkerGrouping) {
        TaskBatch<CycleFactory> cycleFactoryTaskBatch = new TaskBatch<>(singletonFactory.getTaskOfSize(singletonWorkerGrouping.getSize()));

        WorkerPool<CycleFactory> cycleFactoryWorkerPool = new WorkerPool<>(singletonWorkerGrouping.getWorkerUnits());
        cycleFactoryWorkerPool.addValidWorkerGroupings(Set.of(singletonWorkerGrouping));

        auctionHouse.holdAuction(cycleFactoryWorkerPool, cycleFactoryTaskBatch, null);
    }

    private void buildCompletedCycles(YearGroup yearGroup) {

        MultiLayerCycleBox<Student> yearGroupBox = cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup);
        List<? extends CycleFactory> yearGroupFactories = cycleFactoryRegistryReadOnly.getFactoriesForBox(yearGroupBox);

        if (yearGroupBox != null && !yearGroupFactories.isEmpty()) {
            yearGroupFactories.stream().map(CycleFactory::build).forEach(yearGroupBox::add);
        }

        List<MultiLayerCycleBox<Student>> intersectingBoxList = cycleBoxRegistryReadOnly.getIntersectingBoxes(yearGroup);
        buildFactoryList(intersectingBoxList);

        List<MultiLayerCycleBox<Student>> formGroupBoxes = cycleBoxRegistryReadOnly.getFormGroupBoxes(yearGroup);
        buildFactoryList(formGroupBoxes);

    }

    private void buildFactoryList(List<MultiLayerCycleBox<Student>> multiLayerBoxList) {
        if (!multiLayerBoxList.isEmpty()) {
            for (MultiLayerCycleBox<Student> intersectingBox: multiLayerBoxList
                 ) {
            List<? extends CycleFactory> intersectingFactories = cycleFactoryRegistryReadOnly.getFactoriesForBox(intersectingBox);

            if (intersectingFactories.isEmpty()) continue;
            intersectingFactories.stream().map(CycleFactory::build).forEach(intersectingBox::add);
            }
        }
    }

    private List<CycleFactory> retrieveYearGroupFactories(YearGroup yearGroup) {
        MultiLayerCycleBox<Student> yearGroupCycleBox = cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup);
        return cycleFactoryRegistryReadOnly.getFactoriesForBox(yearGroupCycleBox).stream().map(singleCycleFactory -> (CycleFactory) singleCycleFactory).toList();
    }

    private void initIntersectingFactories(YearGroup yearGroup) {
        List<MultiLayerCycleBox<Student>> intersectingCycleBoxList = cycleBoxRegistryReadOnly.getIntersectingBoxes(yearGroup);
        if (intersectingCycleBoxList.isEmpty()) return;
        cycleFactoryBuilder.createIntersectingFactories(yearGroup, intersectingCycleBoxList);
    }

    /**
     * <p style="font-size: 14px">
     * Currently works in a linear fashion, allocating the highest level cycles first.
     * This is running into issues when there are cycles further down the hierarchy that need a high number of domains.
     * <p>
     * <ul>
     *     <li>
     *      The CycleBox itself needs a mechanism to alert the allocation process when domain scarcity arises.
     *     </li>
     *     <li>
     *      The allocation process needs to become reactive and only use the linear path as a default.
     *      </li>
     * </ul>
     */



    @NotNull
    private MultiLayerCycleBox<Student> generateYearGroupBox(YearGroup yearGroup) {
        MultiLayerCycleBox<Student> yearGroupBox = cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup);
        if (yearGroupBox == null) {
            yearGroupBox = cycleBoxBuilder.createYearGroupBox(yearGroup);
        }
        return yearGroupBox;
    }

    private void initYearGroupFactories(YearGroup yearGroup, List<Set<Course>> electiveChoices) {
        MultiLayerCycleBox<Student> yearGroupCycleBox = cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup);
        cycleFactoryBuilder.inputFixedCycles(yearGroup, yearGroupCycleBox);
        List<CycleFactory> yearGroupFactories = new ArrayList<>(cycleFactoryBuilder.initObligatoryFactories(yearGroup, yearGroupCycleBox, AllocationType.YEAR_GROUP));
        if (!electiveChoices.isEmpty()) {
            List<CarouselFactory> carouselCycleList = cycleFactoryBuilder.initCarouselFactories(yearGroup, electiveChoices);
        }


    }

    private List<List<CycleFactory>> buildAllocationHierarchy(List<CycleFactory> cycleFactoryList) {
        List<List<CycleFactory>> allocationQueue = new ArrayList<>();
        Map<Integer, Set<CycleFactory>> taskSizeGroupingMap = new HashMap<>();

        Set<Integer> setOfTaskSizes = cycleFactoryList.stream()
                .map(CycleFactory::getUnfulfilledTokens)
                .flatMap(List::stream).map(EntryToken::size)
                .collect(Collectors.toSet());

        setOfTaskSizes.forEach(taskSize -> {
            Set<CycleFactory> cycleFactorySet = cycleFactoryList.stream()
                    .filter(cycleFactory -> cycleFactory.hasTokensOfSize(taskSize))
                    .collect(Collectors.toSet());
            taskSizeGroupingMap.put(taskSize, cycleFactorySet);
        });


        setOfTaskSizes.stream().sorted((size1, size2) -> size2 - size1).forEach(taskSize -> {
            Map<Integer, List<CycleFactory>> taskNumberHierarchyMap = taskSizeGroupingMap.get(taskSize).stream().collect(Collectors.groupingBy(cycleFactory -> cycleFactory.countTokensOfSize(taskSize)));
            taskNumberHierarchyMap.keySet().stream().sorted((integer1, integer2) -> integer2 - integer1).forEach(taskNumberCount ->
                    allocationQueue.add(taskNumberHierarchyMap.get(taskNumberCount))
            );
        });

        return allocationQueue;

//        @NotNull TaskPool<CycleFactory> cycleFactoryTaskPool = Utils.getNextTaskPool(taskSourceList);
//
//        while (cycleFactoryTaskPool.hasNextTaskBatch()) {
//            // Create the Year Group task pool.
//            WorkerPool<CycleFactory> workerPool = Utils.getCycleFactoryWorkerPool(cycleBox, cycleFactoryTaskPool);
//
//            // Year Group Cycles Generated Via Allocation Auction
//
//            // TODO Need to check yellow alerts and inject protected WorkerGroupings.
//            Set<ProtectedWorkers<CycleFactory>> protectedResources = cycleBox.getProtectedResources();
////            taskAuctionHouse.openAuctionSeries(workerPool, cycleFactoryTaskPool, protectedResources);
////
////            this.callAuctions();
//
//
//            cycleBox.notifyFullStack();
//            cycleFactoryTaskPool = Utils.getNextTaskPool(taskSourceList);


    }

    /** Returns null if there are no tasks to be allocated from the argument list (which may itself be null).
     * */


    private void generateIntersectingBoxes(List<MultiLayerCycleBox<Student>> formGroupBoxes, YearGroup yearGroup) {
        int numberOfIntersectingBoxes = cycleFactoryBuilder.computeNumberOfIntersectingBoxes(yearGroup, formGroupBoxes);
        List<MultiLayerCycleBox<Student>> intersectingCycleBoxList = cycleBoxBuilder.createIntersectingCyclesBoxes(yearGroup, numberOfIntersectingBoxes);
    }

    private List<List<CycleFactory>> retrieveIntersectingFactories(YearGroup yearGroup) {
        List<MultiLayerCycleBox<Student>> intersectingBoxes = cycleBoxRegistryReadOnly.getIntersectingBoxes(yearGroup);
        if (intersectingBoxes.isEmpty()) return new ArrayList<>();

        List<List<CycleFactory>> intersectingQueue = new ArrayList<>();

        for (MultiLayerCycleBox<Student> intersectingBox: intersectingBoxes
             ) {
            List<CycleFactory> intersectingFactories = cycleFactoryRegistryReadOnly.getFactoriesForBox(intersectingBox).stream()
                    .map(singleCycleFactory -> (CycleFactory) singleCycleFactory)
                    .toList();
            if (intersectingFactories.isEmpty()) continue;
            intersectingQueue.addAll(buildAllocationHierarchy(intersectingFactories));
        }
        return intersectingQueue;
    }

    private void initFormGroupCycleFactories(YearGroup yearGroup, List<MultiLayerCycleBox<Student>> formGroupBoxes) {
        for (MultiLayerCycleBox<Student> formGroupBox : formGroupBoxes) {
            // Init the independent factories.
            cycleFactoryBuilder.initObligatoryFactories(yearGroup, formGroupBox, AllocationType.INDEPENDENT);

        }

    }

    private List<List<CycleFactory>> retrieveFormGroupFactories(YearGroup yearGroup) {
        List<List<CycleFactory>> formFactoryQueue = new ArrayList<>();
        List<MultiLayerCycleBox<Student>> formGroupBoxes = cycleBoxRegistryReadOnly.getFormGroupBoxes(yearGroup);

        // Create the Form Group Factory Lists.
        for (MultiLayerCycleBox<Student> formGroupBox : formGroupBoxes) {
            List<CycleFactory> formGroupCycleList = cycleFactoryRegistryReadOnly.getFactoriesForBox(formGroupBox).stream().map(cycleFactory -> (CycleFactory) cycleFactory).toList();
            formFactoryQueue.add(formGroupCycleList);
        }

        return formFactoryQueue;

    }

    @Override
    public void priorityAllocation(Set<CycleFactory> priorityFactories, Set<WorkerGrouping<CycleFactory>> specifiedWorkerGroupings, ResourceMonitor<CycleFactory> requestSource) {
        List<TaskSource<CycleFactory>> taskSourceList = priorityFactories.stream().toList().stream()
                .map(cycleFactory -> (TaskSource<CycleFactory>) cycleFactory)
                .toList();

        @NotNull TaskPool<CycleFactory> priorityTaskPool = Utils.getNextTaskPool(taskSourceList);

        while (priorityTaskPool.hasNextTaskBatch()) {
            // Create the Year Group task pool.
            WorkerPool<CycleFactory> cycleFactoryWorkerPool = new WorkerPool<>(specifiedWorkerGroupings.stream().map(WorkerGrouping::getWorkerUnits).flatMap(Set::stream).collect(Collectors.toSet()));
            cycleFactoryWorkerPool.addValidWorkerGroupings(specifiedWorkerGroupings);

            // Year Group Cycles Generated Via Allocation Auction
//
//            taskAuctionHouse.openAuctionSeries(cycleFactoryWorkerPool, priorityTaskPool, null);
//
//            this.callAuctions();
            TaskBatch<CycleFactory> taskBatch = priorityTaskPool.getNextTaskBatch();

            auctionHouse.holdAuction(cycleFactoryWorkerPool, taskBatch, null);

            requestSource.notifyFullStack();
        }
    }

    private void enrollStudent(Student student) {
        SingleLayerCycleBox<Student> studentSingleLayerCycleBox = cycleBoxRegistryReadOnly.getStudentBox(student);
        if (studentSingleLayerCycleBox == null)
            throw new IllegalStateException("Could not find SingleLayerCycleBox for " + student + " in " + cycleBoxRegistryReadOnly);
        studentSingleLayerCycleBox.getContentsIncludingParents().stream().map(tessellates -> (LessonCycle) tessellates).forEach(lessonCycle -> enrollStudentInCycle(lessonCycle, student));
    }

    private void enrollStudentInCycle(LessonCycle lessonCycle, Student student) {
        if (!lessonCycle.getCourse().getCurriculum().academicSubject().equals(CarouselFactory.CAROUSEL)) {
            lessonCycle.enrollStudent(student);
        } else {
            Set<Course> electives = student.getElectives();
            List<LessonCycle> cyclesFromCarousel = cycleFactoryBuilder.getCyclesFromCarousel(student.getCurrentYearGroup(), electives);
            cyclesFromCarousel.forEach(lessonCycleFromCarousel -> {
                if (!lessonCycleFromCarousel.hasStudent(student)) lessonCycleFromCarousel.enrollStudent(student);
            });
            SingleLayerCycleBox<Student> studentSingleLayerCycleBox = cycleBoxRegistryReadOnly.getStudentBox(student);
            if (studentSingleLayerCycleBox == null)
                throw new IllegalStateException("Could not find SingleLayerCycleBox for " + student + " in " + cycleBoxRegistryReadOnly);
            cyclesFromCarousel.forEach(studentSingleLayerCycleBox::add);
        }
    }

    @Override
    public Map<? extends Person, SingleLayerCycleBox<? extends Person>> getPersonBoxesMap() {
        return cycleBoxRegistryReadOnly.getPersonBoxesMap();
    }
    private Map<Integer, List<CycleFactory>> getTaskSizeHierarchy(List<CycleFactory> cycleFactoryList) {
        return cycleFactoryList.stream().collect(Collectors.groupingBy(CycleFactory::getMaxUnallocatedTokenSize));
    }
}

