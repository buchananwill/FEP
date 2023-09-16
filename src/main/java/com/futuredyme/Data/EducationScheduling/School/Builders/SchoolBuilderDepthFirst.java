//
//
//package com.futuredyme.Data.EducationScheduling.School.Builders;
//
//import com.futuredyme.Data.Education.Course;
//import com.futuredyme.Data.EducationScheduling.Boxes.*;
//import com.futuredyme.Data.EducationScheduling.Carousel.CarouselFactory;
//import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
//import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactoryBuilder;
//import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactoryRegistryReadOnly;
//import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
//import com.futuredyme.Data.EducationScheduling.School.*;
//import com.futuredyme.Data.HungarianAuction.Elements.*;
//import com.futuredyme.Data.HungarianAuction.Elements.TaskPool;
//import com.futuredyme.Data.HungarianAuction.Process.NoQueueAuctionHouse;
//import com.futuredyme.Data.People.Person;
//import com.futuredyme.Data.People.Student;
//import com.futuredyme.Data.Scheduling.LessonTime;
//import com.futuredyme.Data.Scheduling.TimetablePeriod;
//import com.futuredyme.Data.Tessellation.AlertLevel;
//import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;
//import com.futuredyme.Development.TimerLogger;
//import com.futuredyme.Sandbox.YearGroup;
//import org.jetbrains.annotations.NotNull;
//
//import java.util.*;
//import java.util.stream.Collectors;
//
//public class SchoolBuilderDepthFirst implements RaisePriorityAllocation<CycleFactory>, SchoolBuilderInterface {
//    private final CycleFactoryBuilder cycleFactoryBuilder;
//    private final CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly;
//    private final CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly;
//    private final CycleBoxBuilder cycleBoxBuilder;
//    private final NoQueueAuctionHouse<CycleFactory> noQueueAuctionHouse = new NoQueueAuctionHouse<>();
//
//    public SchoolBuilderDepthFirst(CycleBoxBuilder cycleBoxBuilder, CycleFactoryBuilder cycleFactoryBuilder) {
//        this.cycleFactoryBuilder = cycleFactoryBuilder;
//        this.cycleFactoryRegistryReadOnly = cycleFactoryBuilder.getCycleFactoryRegistry();
//        this.cycleBoxBuilder = cycleBoxBuilder;
//        this.cycleBoxRegistryReadOnly = cycleBoxBuilder.getCycleBoxReadQueries();
//
//        cycleBoxBuilder.setRaisePriorityAllocation(this);
//    }
//
//    /**
//     * 1. Takes a collection of students, a YearGroup and their electives.
//     * 2. Assigns each student a new SingleLayerCycleBox.
//     * 3. Creates the required number of FormGroupBoxes
//     * 4. Carries out YearGroup level allocation.
//     * 5. Carries out FormGroup level allocation.
//     */
//    @Override
//    public void buildYearGroup(List<Student> studentsToAllocate, YearGroup yearGroup, List<Set<Course>> electiveChoices, int formGroupSize) {
//        TimerLogger timerLogger = new TimerLogger();
//        timerLogger.log("Beginning year group allocation: " + yearGroup.toString());
//
//        timerLogger.log("Make the form boxes first.");
//        List<MultiLayerCycleBox<Student>> formGroupBoxes = cycleBoxBuilder.createFormGroupCycleBoxes(yearGroup, studentsToAllocate, formGroupSize);
//
//
//        timerLogger.log("Make the Highest Level Box Next.");
//        MultiLayerCycleBox<Student> yearGroupCycleBox = generateYearGroupBox(yearGroup);
//        formGroupBoxes.forEach(yearGroupCycleBox::alignBox);
//        timerLogger.log("Done");
//
//        // Generate intersecting boxes. Inserts into hierarchy between form and year.
//        timerLogger.log("Generate partially intersecting cycles and boxes.");
//        generateIntersectingBoxes(formGroupBoxes, yearGroup);
//        timerLogger.log("Done");
//
//        // Initialise the lowest level factories next.
//        timerLogger.log("Initialise the lowest level factories next.");
//        initFormGroupCycleFactories(yearGroup, formGroupBoxes);
//        timerLogger.log("Done");
//
//        // Initialise the intersecting factories if needed.
//        initIntersectingFactories(yearGroup);
//
//        // Initialise the yearGroup cycles.
//        timerLogger.log("Generate the yearGroup cycle factories.");
//        initYearGroupFactories(yearGroup, electiveChoices);
//        timerLogger.log("Done");
//
//        // EnQueue the yearGroup cycles.
//        timerLogger.log("Build the factory hierarchy queue");
//        List<List<CycleFactory>> allocationHierarchy = new ArrayList<>();
//        allocationHierarchy.addAll(sortYearGroupFactories(yearGroup));
//
//        // EnQueue the intersecting cycles.
//        allocationHierarchy.addAll(sortIntersectingFactories(yearGroup));
//        // Enqueue the independent cycles.
//        allocationHierarchy.addAll(runFormGroupCycleAllocation(formGroupBoxes));
//        timerLogger.log("Done");
//
//        StringBuilder stringBuilder = new StringBuilder();
//
//        allocationHierarchy.forEach(list -> stringBuilder.append("Next factory list: \n ").append(list).append("\n ---- \n"));
//
//        timerLogger.log(stringBuilder.toString());
//
//        timerLogger.log("Commence allocation");
//        allocationLoop(yearGroup, allocationHierarchy);
//
//        timerLogger.log("Done");
//
//        timerLogger.printLog();
//
//        System.out.flush();
//
//        buildCompletedCycles(yearGroup);
//
//        studentsToAllocate.forEach(this::enrollStudent);
//    }
//
//    private void allocationLoop(YearGroup yearGroup, List<List<CycleFactory>> allocationHierarchy) {
//        for (int allocationPointer = 0; allocationPointer < allocationHierarchy.size(); allocationPointer++) {
//            List<CycleFactory> nextList = allocationHierarchy.get(allocationPointer);
//            if (nextList.isEmpty()) continue;
//            Set<WorkerDomain<Worker<CycleFactory>>> workerDomains = null;
//            TessellationBox<Worker<CycleFactory>> tBox = null;
//            int taskSize = 0;
//            int factoryIndex = 0;
//            while (workerDomains ==null) {
//                CycleFactory cycleFactory = nextList.get(factoryIndex);
//                TessellationBox<Worker<CycleFactory>> boxConstrainingCycle = cycleFactory.getBoxConstrainingCycle();
//                if (boxConstrainingCycle!=null) {
//                    workerDomains = boxConstrainingCycle.getDomains();
//                    tBox = boxConstrainingCycle;
//                    taskSize = cycleFactory.getMaxUnallocatedTokenSize();
//                }
//                factoryIndex++;
//                if (factoryIndex >= nextList.size()) break;
//            }
//            if (workerDomains ==null) continue;
//
//
//            Set<CycleFactory> sourcesWithTasks = new HashSet<>(nextList);
//            while (!sourcesWithTasks.isEmpty()) {
//                Set<Worker<CycleFactory>> unMappedUnitsFullHierarchy = tBox.getUnMappedWorkersFullHierarchy();
//                Set<WorkerGrouping<Worker<CycleFactory>>> workerGroupings = tBox.getWorkerGroupings(taskSize);
//                workerGroupings.removeIf(workerSubDomain -> !unMappedUnitsFullHierarchy.containsAll(workerSubDomain.getWorkerUnits()));
//                Set<CycleFactory> removalSet = new HashSet<>();
//                for (CycleFactory factory :
//                        sourcesWithTasks) {
//                    if (!factory.hasTokensOfSize(taskSize)) removalSet.add(factory);
//                }
//                sourcesWithTasks.removeAll(removalSet);
//                if (sourcesWithTasks.isEmpty()) break;
//                List<TaskOffering<CycleFactory>> list = sourcesWithTasks.stream().map(CycleFactory::getTask).toList();
//                TaskBatch<CycleFactory> cycleFactoryTaskBatch = new TaskBatch<>(list);
//                WorkerPool<CycleFactory> cycleFactoryWorkerPool = new WorkerPool<>(unMappedUnitsFullHierarchy);
//                cycleFactoryWorkerPool.addValidWorkerGroupings(workerGroupings.stream().map(sD -> (LessonTime) sD).map(sD -> (WorkerGrouping<CycleFactory>) sD).collect(Collectors.toSet()));
//                Map<CycleFactory, AlertLevel<CycleFactory>> alertLevels = ((AbstractCycleBox<? extends Person>) tBox).getAlertLevels();
//
//                calculateAlertThresholdsForSingletonGroupings(alertLevels, unMappedUnitsFullHierarchy);
//
//                Set<ProtectedWorkers<CycleFactory>> protectedWorkers = computeProtectedWorkers(sourcesWithTasks.size(), alertLevels, taskSize);
//
//                Set<Worker<CycleFactory>> collect = nextList.stream().map(CycleFactory::getUnusedDomains).flatMap(Set::stream).map(WorkerDomain::workersInThisDomain).flatMap(Set::stream).collect(Collectors.toSet());
//                collect.retainAll(unMappedUnitsFullHierarchy);
//                if (collect.size() < nextList.size()) throw new IllegalStateException ("Too few domains remaining for the number of incomplete cycles: " + nextList);
//
//                noQueueAuctionHouse.holdAuction(cycleFactoryWorkerPool, cycleFactoryTaskBatch, protectedWorkers);
//                ((AbstractCycleBox<?>) tBox).notifyFullStack();
//
//            }
//
//
//        }
//
//
//    }
//
//    private Set<ProtectedWorkers<CycleFactory>> computeProtectedWorkers(int numberOfAllocationEntrants, Map<CycleFactory, AlertLevel<CycleFactory>> alertLevels, int taskSize) {
//        Map<WorkerDomain<Worker<CycleFactory>>, Set<TaskSource<CycleFactory>>> domainCycleFactorySetMap = new HashMap<>();
//        Map<WorkerDomain<Worker<CycleFactory>>, Set<WorkerGrouping<CycleFactory>>> domainWorkerMap = new HashMap<>();
//
//
//        int taskBandwidthThisAllocation = numberOfAllocationEntrants * taskSize;
//        alertLevels.values().forEach(factoryAlertLevel -> {
//            int threshold = factoryAlertLevel.checkThreshold(taskBandwidthThisAllocation);
//            if (threshold >= 0) {
//                Map<WorkerDomain<Worker<CycleFactory>>, Set<Worker<CycleFactory>>> protectedWorkers = factoryAlertLevel.getProtectedDomainsMap(threshold);
//                for (WorkerDomain<Worker<CycleFactory>> key:protectedWorkers.keySet()
//                     ) {
//                    domainCycleFactorySetMap.computeIfAbsent(key, k -> new HashSet<>()).add(factoryAlertLevel.getAlertOwner());
//                    domainWorkerMap.computeIfAbsent(key, k-> new HashSet<>()).addAll(protectedWorkers.get(key).stream().map(cycleFactoryWorker -> (WorkerGrouping<CycleFactory>) new LessonTime((TimetablePeriod) cycleFactoryWorker)).collect(Collectors.toSet()));
//                }
//            }
//        });
//        return domainCycleFactorySetMap.keySet().stream().map(key -> new ProtectedWorkers<>(domainWorkerMap.get(key), domainCycleFactorySetMap.get(key))).collect(Collectors.toSet());
//    }
//
//    private void calculateAlertThresholdsForSingletonGroupings(Map<CycleFactory, AlertLevel<CycleFactory>> alertLevels, Set<Worker<CycleFactory>> availableWorkers) {
//        for (Map.Entry<CycleFactory, AlertLevel<CycleFactory>> alertLevelEntry : alertLevels.entrySet()
//        ) {
//            AlertLevel<CycleFactory> alertLevel = alertLevelEntry.getValue();
//            Comparator<WorkerDomain<Worker<CycleFactory>>> domainResourceComparator = alertLevel.getDomainResourceComparator(availableWorkers);
//            ArrayList<WorkerDomain<Worker<CycleFactory>>> workerDomainArrayList = new ArrayList<>(alertLevel.getUnusedDomains());
//            workerDomainArrayList.sort(domainResourceComparator);
//
//            Set<Worker<CycleFactory>> cumulativeWorkers = new HashSet<>();
//            for (int domainNumber = 0; domainNumber < workerDomainArrayList.size(); domainNumber++) {
//                Set<Worker<CycleFactory>> workersAtThisThreshold = new HashSet<>(cumulativeWorkers);
//                Set<Worker<CycleFactory>> workerGrouping = workerDomainArrayList.get(domainNumber).workersInThisDomain();
//                workerGrouping.retainAll(availableWorkers);
//                workersAtThisThreshold.addAll(workerGrouping);
//                cumulativeWorkers.addAll(workerGrouping);
//                int thresholdLevel = alertLevel.getDomainSurplus() - domainNumber;
//                if (alertLevel.getDomainSurplus() - domainNumber <= 0)
//                    alertLevel.setThreshold(workersAtThisThreshold, thresholdLevel);
//            }
//        }
//    }
//
//    private void buildCompletedCycles(YearGroup yearGroup) {
//
//        MultiLayerCycleBox<Student> yearGroupBox = cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup);
//        List<? extends CycleFactory> yearGroupFactories = cycleFactoryRegistryReadOnly.getFactoriesForBox(yearGroupBox);
//
//        if (yearGroupBox != null && !yearGroupFactories.isEmpty()) {
//            yearGroupFactories.stream().map(CycleFactory::build).forEach(yearGroupBox::add);
//        }
//
//        List<MultiLayerCycleBox<Student>> intersectingBoxList = cycleBoxRegistryReadOnly.getIntersectingBoxes(yearGroup);
//        buildFactoryList(intersectingBoxList);
//
//        List<MultiLayerCycleBox<Student>> formGroupBoxes = cycleBoxRegistryReadOnly.getFormGroupBoxes(yearGroup);
//        buildFactoryList(formGroupBoxes);
//
//    }
//
//    private void buildFactoryList(List<MultiLayerCycleBox<Student>> multiLayerBoxList) {
//        if (!multiLayerBoxList.isEmpty()) {
//            for (MultiLayerCycleBox<Student> intersectingBox: multiLayerBoxList
//                 ) {
//            List<? extends CycleFactory> intersectingFactories = cycleFactoryRegistryReadOnly.getFactoriesForBox(intersectingBox);
//
//            if (intersectingFactories.isEmpty()) continue;
//            intersectingFactories.stream().map(CycleFactory::build).forEach(intersectingBox::add);
//            }
//        }
//    }
//
//    private List<List<CycleFactory>> sortYearGroupFactories(YearGroup yearGroup) {
//        MultiLayerCycleBox<Student> yearGroupCycleBox = cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup);
//        List<CycleFactory> yearGroupFactories = cycleFactoryRegistryReadOnly.getFactoriesForBox(yearGroupCycleBox).stream().map(singleCycleFactory -> (CycleFactory) singleCycleFactory).toList();
//        return buildAllocationHierarchy(yearGroupFactories);
//    }
//
//    private void initIntersectingFactories(YearGroup yearGroup) {
//        List<MultiLayerCycleBox<Student>> intersectingCycleBoxList = cycleBoxRegistryReadOnly.getIntersectingBoxes(yearGroup);
//        if (intersectingCycleBoxList.isEmpty()) return;
//        cycleFactoryBuilder.createIntersectingFactories(yearGroup, intersectingCycleBoxList);
//    }
//
//    /**
//     * <p style="font-size: 14px">
//     * Currently works in a linear fashion, allocating the highest level cycles first.
//     * This is running into issues when there are cycles further down the hierarchy that need a high number of domains.
//     * <p>
//     * <ul>
//     *     <li>
//     *      The CycleBox itself needs a mechanism to alert the allocation process when domain scarcity arises.
//     *     </li>
//     *     <li>
//     *      The allocation process needs to become reactive and only use the linear path as a default.
//     *      </li>
//     * </ul>
//     */
//
//
//
//    @NotNull
//    private MultiLayerCycleBox<Student> generateYearGroupBox(YearGroup yearGroup) {
//        MultiLayerCycleBox<Student> yearGroupBox = cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup);
//        if (yearGroupBox == null) {
//            yearGroupBox = cycleBoxBuilder.createYearGroupBox(yearGroup);
//        }
//        return yearGroupBox;
//    }
//
//    private void initYearGroupFactories(YearGroup yearGroup, List<Set<Course>> electiveChoices) {
//        MultiLayerCycleBox<Student> yearGroupCycleBox = cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup);
//        cycleFactoryBuilder.inputFixedCycles(yearGroup, yearGroupCycleBox);
//        List<CycleFactory> yearGroupFactories = new ArrayList<>(cycleFactoryBuilder.initObligatoryFactories(yearGroup, yearGroupCycleBox, AllocationType.YEAR_GROUP));
//        if (!electiveChoices.isEmpty()) {
//            List<CarouselFactory> carouselCycleList = cycleFactoryBuilder.initCarouselFactories(yearGroup, electiveChoices);
//        }
//
//
//    }
//
//    private List<List<CycleFactory>> buildAllocationHierarchy(List<CycleFactory> cycleFactoryList) {
//        List<List<CycleFactory>> allocationQueue = new ArrayList<>();
//        Map<Integer, Set<CycleFactory>> taskSizeGroupingMap = new HashMap<>();
//
//        Set<Integer> setOfTaskSizes = cycleFactoryList.stream()
//                .map(CycleFactory::getUnfulfilledTokens)
//                .flatMap(List::stream).map(EntryToken::size)
//                .collect(Collectors.toSet());
//
//        setOfTaskSizes.forEach(taskSize -> {
//            Set<CycleFactory> cycleFactorySet = cycleFactoryList.stream()
//                    .filter(cycleFactory -> cycleFactory.hasTokensOfSize(taskSize))
//                    .collect(Collectors.toSet());
//            taskSizeGroupingMap.put(taskSize, cycleFactorySet);
//        });
//
//
//        setOfTaskSizes.stream().sorted((size1, size2) -> size2 - size1).forEach(taskSize -> {
//            Map<Integer, List<CycleFactory>> taskNumberHierarchyMap = taskSizeGroupingMap.get(taskSize).stream().collect(Collectors.groupingBy(cycleFactory -> cycleFactory.countTokensOfSize(taskSize)));
//            taskNumberHierarchyMap.keySet().stream().sorted((integer1, integer2) -> integer2 - integer1).forEach(taskNumberCount ->
//                    allocationQueue.add(taskNumberHierarchyMap.get(taskNumberCount))
//            );
//        });
//
//        return allocationQueue;
//
////        @NotNull TaskPool<CycleFactory> cycleFactoryTaskPool = Utils.getNextTaskPool(taskSourceList);
////
////        while (cycleFactoryTaskPool.hasNextTaskBatch()) {
////            // Create the Year Group task pool.
////            WorkerPool<CycleFactory> workerPool = Utils.getCycleFactoryWorkerPool(cycleBox, cycleFactoryTaskPool);
////
////            // Year Group Cycles Generated Via Allocation Auction
////
////            // TODO Need to check yellow alerts and inject protected WorkerGroupings.
////            Set<ProtectedWorkers<CycleFactory>> protectedResources = cycleBox.getProtectedResources();
//////            taskAuctionHouse.openAuctionSeries(workerPool, cycleFactoryTaskPool, protectedResources);
//////
//////            this.callAuctions();
////
////
////            cycleBox.notifyFullStack();
////            cycleFactoryTaskPool = Utils.getNextTaskPool(taskSourceList);
//
//
//    }
//
//    /** Returns null if there are no tasks to be allocated from the argument list (which may itself be null).
//     * */
//
//
//    private void generateIntersectingBoxes(List<MultiLayerCycleBox<Student>> formGroupBoxes, YearGroup yearGroup) {
//        int numberOfIntersectingBoxes = cycleFactoryBuilder.computeNumberOfIntersectingBoxes(yearGroup, formGroupBoxes);
//        List<MultiLayerCycleBox<Student>> intersectingCycleBoxList = cycleBoxBuilder.createIntersectingCyclesBoxes(yearGroup, numberOfIntersectingBoxes);
//    }
//
//    private List<List<CycleFactory>> sortIntersectingFactories(YearGroup yearGroup) {
//        List<MultiLayerCycleBox<Student>> intersectingBoxes = cycleBoxRegistryReadOnly.getIntersectingBoxes(yearGroup);
//        if (intersectingBoxes.isEmpty()) return new ArrayList<>();
//
//        List<List<CycleFactory>> intersectingQueue = new ArrayList<>();
//
//        for (MultiLayerCycleBox<Student> intersectingBox: intersectingBoxes
//             ) {
//            List<CycleFactory> intersectingFactories = cycleFactoryRegistryReadOnly.getFactoriesForBox(intersectingBox).stream().map(singleCycleFactory -> (CycleFactory) singleCycleFactory).toList();
//            if (intersectingFactories.isEmpty()) continue;
//            intersectingQueue.addAll(buildAllocationHierarchy(intersectingFactories));
//        }
//        return intersectingQueue;
//    }
//
//    private void initFormGroupCycleFactories(YearGroup yearGroup, List<MultiLayerCycleBox<Student>> formGroupBoxes) {
//        for (MultiLayerCycleBox<Student> formGroupBox : formGroupBoxes) {
//            // Init the independent factories.
//            cycleFactoryBuilder.initObligatoryFactories(yearGroup, formGroupBox, AllocationType.INDEPENDENT);
//
//        }
//
//    }
//
//    private List<List<CycleFactory>> runFormGroupCycleAllocation(List<MultiLayerCycleBox<Student>> formGroupBoxes) {
//        List<List<CycleFactory>> formFactoryQueue = new ArrayList<>();
//
//        // Create the Form Group Factory Lists.
//        for (MultiLayerCycleBox<Student> formGroupBox : formGroupBoxes) {
//            List<CycleFactory> formGroupCycleList = cycleFactoryRegistryReadOnly.getFactoriesForBox(formGroupBox).stream().map(cycleFactory -> (CycleFactory) cycleFactory).toList();
//            formFactoryQueue.addAll(buildAllocationHierarchy(formGroupCycleList));
//        }
//
//        return formFactoryQueue;
//
//    }
//
//    @Override
//    public void priorityAllocation(Set<CycleFactory> priorityFactories, Set<WorkerGrouping<CycleFactory>> specifiedWorkerGroupings, ResourceMonitor<CycleFactory> requestSource) {
//        List<TaskSource<CycleFactory>> taskSourceList = priorityFactories.stream().toList().stream()
//                .map(cycleFactory -> (TaskSource<CycleFactory>) cycleFactory)
//                .toList();
//
//        @NotNull TaskPool<CycleFactory> priorityTaskPool = Utils.getNextTaskPool(taskSourceList);
//
//        while (priorityTaskPool.hasNextTaskBatch()) {
//            // Create the Year Group task pool.
//            WorkerPool<CycleFactory> cycleFactoryWorkerPool = new WorkerPool<>(specifiedWorkerGroupings.stream().map(WorkerGrouping::getWorkerUnits).flatMap(Set::stream).collect(Collectors.toSet()));
//            cycleFactoryWorkerPool.addValidWorkerGroupings(specifiedWorkerGroupings);
//
//            // Year Group Cycles Generated Via Allocation Auction
////
////            taskAuctionHouse.openAuctionSeries(cycleFactoryWorkerPool, priorityTaskPool, null);
////
////            this.callAuctions();
//            TaskBatch<CycleFactory> taskBatch = priorityTaskPool.getNextTaskBatch();
//
//            noQueueAuctionHouse.holdAuction(cycleFactoryWorkerPool, taskBatch, null);
//
//            requestSource.notifyFullStack();
//        }
//    }
//
//    private void enrollStudent(Student student) {
//        SingleLayerCycleBox<Student> studentSingleLayerCycleBox = cycleBoxRegistryReadOnly.getStudentBox(student);
//        if (studentSingleLayerCycleBox == null)
//            throw new IllegalStateException("Could not find SingleLayerCycleBox for " + student + " in " + cycleBoxRegistryReadOnly);
//        studentSingleLayerCycleBox.getContentsIncludingParents().stream().map(tessellates -> (LessonCycle) tessellates).forEach(lessonCycle -> enrollStudentInCycle(lessonCycle, student));
//    }
//
//    private void enrollStudentInCycle(LessonCycle lessonCycle, Student student) {
//        if (!lessonCycle.getCourse().getCurriculum().academicSubject().equals(CarouselFactory.CAROUSEL)) {
//            lessonCycle.enrollStudent(student);
//        } else {
//            Set<Course> electives = student.getElectives();
//            List<LessonCycle> cyclesFromCarousel = cycleFactoryBuilder.getCyclesFromCarousel(student.getCurrentYearGroup(), electives);
//            cyclesFromCarousel.forEach(lessonCycleFromCarousel -> {
//                if (!lessonCycleFromCarousel.hasStudent(student)) lessonCycleFromCarousel.enrollStudent(student);
//            });
//            SingleLayerCycleBox<Student> studentSingleLayerCycleBox = cycleBoxRegistryReadOnly.getStudentBox(student);
//            if (studentSingleLayerCycleBox == null)
//                throw new IllegalStateException("Could not find SingleLayerCycleBox for " + student + " in " + cycleBoxRegistryReadOnly);
//            cyclesFromCarousel.forEach(studentSingleLayerCycleBox::add);
//        }
//    }
//
//    @Override
//    public Map<? extends Person, SingleLayerCycleBox<? extends Person>> getPersonBoxesMap() {
//        return cycleBoxRegistryReadOnly.getPersonBoxesMap();
//    }
//    private Map<Integer, List<CycleFactory>> getTaskSizeHierarchy(List<CycleFactory> cycleFactoryList) {
//        return cycleFactoryList.stream().collect(Collectors.groupingBy(CycleFactory::getMaxUnallocatedTokenSize));
//    }
//}
