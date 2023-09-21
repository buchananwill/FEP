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
import com.futuredyme.Data.HungarianAuction.Process.AbstractAuctionHouse;
import com.futuredyme.Data.HungarianAuction.Process.AllocationAuction;
import com.futuredyme.Data.HungarianAuction.Process.AuctionHouse;
import com.futuredyme.Data.HungarianAuction.Process.BreadthFirstAuctionHouse;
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
import java.util.stream.Collectors;

public class SchoolBuilderDynamic implements SchoolBuilderInterface {
    public static final int SO_DOKU_CONDITION = 1;
    private static final int SMALL_TOKEN_SIZE = 1;
    private static final int ZERO_TOKEN_SIZE = 0;
    private final CycleFactoryBuilder cycleFactoryBuilder;
    private final CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly;
    private final CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly;
    private final CycleBoxBuilder cycleBoxBuilder;
    private final AuctionHouse<CycleFactory> auctionHouse = new BreadthFirstAuctionHouse<>();
    private Queue<TessellationBox<CycleFactory>> allocationBoxQueue;

    public SchoolBuilderDynamic(CycleBoxBuilder cycleBoxBuilder, CycleFactoryBuilder cycleFactoryBuilder) {
        this.cycleFactoryBuilder = cycleFactoryBuilder;
        this.cycleFactoryRegistryReadOnly = cycleFactoryBuilder.getCycleFactoryRegistry();
        this.cycleBoxBuilder = cycleBoxBuilder;
        this.cycleBoxRegistryReadOnly = cycleBoxBuilder.getCycleBoxReadQueries();
    }

    /**
     * 1. Build boxes for all the students, forms, intersecting subjects and year group subjects.
     * 2. Initialise all the cycle factories. <br/>
     * RULES FOR ALLOCATION: <br/>
     * 1. It's faster to fail and backtrack than to try to forecast failure.<br/>
     * 2. Always include at least enough days to allocate a lesson time to every allocation entrant.<br/>
     * 3. Include days in tiers of the remaining availability of lesson times. Stop including tiers when days >= number of entrants.<br/>
     * 4. The default mode of allocation is to use proxies, limiting allocations to one per domain per auction.<br/>
     * 5. If auctions contain only a single entrant, or if the remaining periods are clustered on too few days, proxies are not used.
     */
    @Override
    public void buildYearGroup(List<Student> studentsToAllocate, YearGroup yearGroup, List<Set<Course>> electiveChoices, int formGroupSize) {
        TimerLogger timerLogger = new TimerLogger();
        timerLogger.log("Beginning year group allocation: " + yearGroup.toString());

        List<MultiLayerCycleBox<Student>> formGroupBoxes = cycleBoxBuilder.createFormGroupCycleBoxes(yearGroup, studentsToAllocate, formGroupSize);
        timerLogger.log("Make the form boxes first.");

        MultiLayerCycleBox<Student> yearGroupCycleBox = generateYearGroupBox(yearGroup);
        formGroupBoxes.forEach(yearGroupCycleBox::alignBox);
        timerLogger.log("Make the Highest Level Box Next.");

        // Generate intersecting boxes. Inserts into hierarchy between form and year.
        generateIntersectingBoxes(formGroupBoxes, yearGroup);
        timerLogger.log("Generate partially intersecting cycles and boxes.");

        // Initialise the lowest level factories next.
        initFormGroupCycleFactories(yearGroup, formGroupBoxes);
        timerLogger.log("Initialise the lowest level factories next.");

        // Initialise the intersecting factories if needed.
        initIntersectingFactories(yearGroup);
        timerLogger.log("Initialise the intersecting factories next.");

        // Initialise the yearGroup cycles.
        initYearGroupFactories(yearGroup, electiveChoices);
        timerLogger.log("Initialise the yearGroup cycle factories last.");

        // EnQueue the yearGroup cycles.
        this.allocationBoxQueue = new LinkedList<>();
        allocationBoxQueue.add(cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup));

        // EnQueue the intersecting cycles.
        allocationBoxQueue.addAll(cycleBoxRegistryReadOnly.getIntersectingBoxes(yearGroup));
        // Enqueue the independent cycles.
        timerLogger.log("Build the factory hierarchy queue");

        while (!allocationBoxQueue.isEmpty()) {
            TessellationBox<CycleFactory> tessellationBox = allocationBoxQueue.poll();
            boolean boxTreeResult = allocateLargeLessonsThisBox(tessellationBox);
            boxTreeResult = allocateSmallLessonsThisBox(tessellationBox) && boxTreeResult;
            if (!boxTreeResult)
                throw new IllegalStateException("And you need error handling for when you reach a box with no viable allocations.");
            auctionHouse.ringFenceCompletedAuctions();
        }
        timerLogger.log("Allocation of Year Group and Intersecting Cycles");

        List<MultiLayerCycleBox<Student>> formGroupBoxesToAllocate = cycleBoxRegistryReadOnly.getFormGroupBoxes(yearGroup);

        allocationBoxQueue.addAll(formGroupBoxesToAllocate);

        while (!allocationBoxQueue.isEmpty()) {
            TessellationBox<CycleFactory> tessellationBox = allocationBoxQueue.poll();
            allocateLargeLessonsThisBox(tessellationBox);
            if (!allocateSmallLessonsThisBox(tessellationBox)) throw new IllegalStateException("Stuck!");
            auctionHouse.ringFenceCompletedAuctions();
        }
        timerLogger.log("Allocation of form group cycles.");


        timerLogger.printLog();

        buildCompletedCycles(yearGroup);

        studentsToAllocate.forEach(this::enrollStudent);
    }

    // TODO Merge this with the successful tree-based method below.
    private boolean allocateLargeLessonsThisBox(TessellationBox<CycleFactory> tessellationBox) {
        List<? extends CycleFactory> factoriesForBox = cycleFactoryRegistryReadOnly.getFactoriesForBox(tessellationBox);

        while (true) {
            int currentTokenSize = factoriesForBox.stream().map(CycleFactory::getMaxUnallocatedTokenSize).max(Comparator.naturalOrder()).orElse(0);
            if (currentTokenSize <= SMALL_TOKEN_SIZE) return true;

            List<CycleFactory> list = new ArrayList<>();
            for (CycleFactory factory : factoriesForBox) {
                if (factory.hasTokensOfSize(currentTokenSize)) {
                    list.add(factory);
                }
            }
            Set<TaskSource<CycleFactory>> taskSources = ((List<? extends CycleFactory>) list).stream().map(cycleFactory -> (TaskSource<CycleFactory>) cycleFactory).collect(Collectors.toSet());

            WorkerPool<CycleFactory> cycleFactoryWorkerPool = getPoolOfAvailableWorkers(tessellationBox);


            auctionHouse.openAuction(cycleFactoryWorkerPool, taskSources, currentTokenSize);

            ((AbstractCycleBox<Person>) tessellationBox).notifyFullStack();

        }
    }

    private boolean allocateSmallLessonsThisBox(TessellationBox<CycleFactory> tessellationBox) {

        List<? extends CycleFactory> factoriesForBox = cycleFactoryRegistryReadOnly.getFactoriesForBox(tessellationBox);

        boolean growTree = true;
        boolean extendBranch = true;
        boolean findAlternativeBranch = false;
        boolean resultOfTree = false;

        // Is bottom heavy the best default setting, indeed the only reliable way to allocate?
        AbstractAuctionHouse.AuctionOrientation auctionOrientation = AbstractAuctionHouse.AuctionOrientation.BOTTOM_HEAVY;


        while (growTree) {


            AuctionHouse<CycleFactory> auctionHouseThisLoop = this.auctionHouse;

            while (extendBranch) {
                int currentTokenSize = factoriesForBox.stream().map(CycleFactory::getMaxUnallocatedTokenSize).max(Comparator.naturalOrder()).orElse(0);
                if (currentTokenSize == ZERO_TOKEN_SIZE) {
                    resultOfTree = true;
                    growTree = false;
                    break;
                }
                ;

                // Acquiring data to set up a new auction.
                int maxTokensHeld = factoriesForBox.stream()
                        .map(CycleFactory::getUnfulfilledTokens)
                        .map(List::size)
                        .max(Comparator.naturalOrder())
                        .orElse(-1);
                if (maxTokensHeld < 0)
                    throw new IllegalStateException("Where are the tokens???");

                // 1. Tasks
                List<? extends CycleFactory> cycleFactories = filterFactories(factoriesForBox, currentTokenSize, auctionOrientation, maxTokensHeld);
                Set<TaskSource<CycleFactory>> taskSources = cycleFactories.stream().map(cycleFactory -> (TaskSource<CycleFactory>) cycleFactory).collect(Collectors.toSet());

                // 2. Workers
                WorkerPool<CycleFactory> cycleFactoryWorkerPool = getPoolOfAvailableWorkers(tessellationBox);

                // Holding the auction.
                AllocationAuction.AuctionState auctionState = auctionHouseThisLoop.openAuction(cycleFactoryWorkerPool, taskSources, currentTokenSize);


                // Here is where we handle a auction that failed.
                if (auctionState != AllocationAuction.AuctionState.SUCCESS) {
                    extendBranch = false;
                    auctionHouseThisLoop.rebateTokensForFailedAuction();
                    findAlternativeBranch = true;
                }


                //

                ((AbstractCycleBox<Person>) tessellationBox).notifyFullStack();

            }


            while (findAlternativeBranch) {

                AllocationAuction.AuctionState auctionState = auctionHouseThisLoop.branchFromLastSuccessfulAuction();
                switch (auctionState) {
                    case SUCCESS -> {
                        findAlternativeBranch = false;
                        extendBranch = true;
                    }
                    case FAILURE -> auctionHouseThisLoop.rebateTokensForFailedAuction();

                    case TREE_FAILURE -> {
                        findAlternativeBranch = false;
                        growTree = false;
                    }
                    default -> {
                        throw new IllegalArgumentException("Why returning incomplete state?");
                    }
                }
                ((AbstractCycleBox<Person>) tessellationBox).notifyFullStack();
            }
        }

        return resultOfTree;

    }

    private WorkerPool<CycleFactory> getPoolOfAvailableWorkers(TessellationBox<CycleFactory> tessellationBox) {
        Set<Worker<CycleFactory>> unMappedWorkersFullHierarchy = tessellationBox.getUnMappedWorkersFullHierarchy();
        Set<WorkerDomain<CycleFactory>> tessellationBoxDomains = tessellationBox.getDomains();
        WorkerPool<CycleFactory> cycleFactoryWorkerPool = new WorkerPool<>(unMappedWorkersFullHierarchy);
        cycleFactoryWorkerPool.setDomains(tessellationBoxDomains);
        return cycleFactoryWorkerPool;
    }

    @NotNull
    private static List<? extends CycleFactory> filterFactories(List<? extends CycleFactory> factoriesForBox, int currentTokenSize, AbstractAuctionHouse.AuctionOrientation orientation, int maxTokensHeld) {
        List<? extends CycleFactory> factoryList = new ArrayList<>(factoriesForBox.stream().filter(cycleFactory -> cycleFactory.hasTokensOfSize(currentTokenSize)).toList());
        if (orientation == AbstractAuctionHouse.AuctionOrientation.BOTTOM_HEAVY) {
            factoryList.removeIf(cycleFactory ->
                    !(cycleFactory.getUnfulfilledTokens().size()==maxTokensHeld)
            );
        }
        return factoryList;
    }

    private Set<ProtectedWorkers<CycleFactory>> computeProtectedWorkers(int numberOfAllocationEntrants, Map<CycleFactory, AlertLevel<CycleFactory>> alertLevels, int taskSize) {
        Map<WorkerDomain<CycleFactory>, Set<TaskSource<CycleFactory>>> domainCycleFactorySetMap = new HashMap<>();
        Map<WorkerDomain<CycleFactory>, Set<WorkerGrouping<CycleFactory>>> domainWorkerMap = new HashMap<>();


        int taskBandwidthThisAllocation = numberOfAllocationEntrants * taskSize;
        alertLevels.values().forEach(factoryAlertLevel -> {
            int threshold = factoryAlertLevel.checkThreshold(taskBandwidthThisAllocation);
            if (threshold > 0) {
                Map<WorkerDomain<CycleFactory>, Set<Worker<CycleFactory>>> protectedWorkers = factoryAlertLevel.getProtectedDomainsMap(threshold);
                for (WorkerDomain<CycleFactory> key : protectedWorkers.keySet()
                ) {
                    domainCycleFactorySetMap.computeIfAbsent(key, k -> new HashSet<>()).add(factoryAlertLevel.getAlertOwner());
                    domainWorkerMap.computeIfAbsent(key, k -> new HashSet<>()).addAll(protectedWorkers.get(key).stream().map(cycleFactoryWorker -> (WorkerGrouping<CycleFactory>) new LessonTime((TimetablePeriod) cycleFactoryWorker)).collect(Collectors.toSet()));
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
                if (thresholdLevel < 0)
                    alertLevel.setThreshold(workersAtThisThreshold, thresholdLevel);
            }
        }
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
            for (MultiLayerCycleBox<Student> intersectingBox : multiLayerBoxList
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
    }

    private void generateIntersectingBoxes(List<MultiLayerCycleBox<Student>> formGroupBoxes, YearGroup yearGroup) {
        int numberOfIntersectingBoxes = cycleFactoryBuilder.computeNumberOfIntersectingBoxes(yearGroup, formGroupBoxes);
        List<MultiLayerCycleBox<Student>> intersectingCycleBoxList = cycleBoxBuilder.createIntersectingCyclesBoxes(yearGroup, numberOfIntersectingBoxes);
    }

    private List<List<CycleFactory>> retrieveIntersectingFactories(YearGroup yearGroup) {
        List<MultiLayerCycleBox<Student>> intersectingBoxes = cycleBoxRegistryReadOnly.getIntersectingBoxes(yearGroup);
        if (intersectingBoxes.isEmpty()) return new ArrayList<>();

        List<List<CycleFactory>> intersectingQueue = new ArrayList<>();

        for (MultiLayerCycleBox<Student> intersectingBox : intersectingBoxes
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

    private void enrollStudent(Student student) {
        SingleLayerCycleBox<Student> studentSingleLayerCycleBox = cycleBoxRegistryReadOnly.getStudentBox(student);
        if (studentSingleLayerCycleBox == null)
            throw new IllegalStateException("Could not find SingleLayerCycleBox for " + student + " in " + cycleBoxRegistryReadOnly);
        Map<Boolean, List<LessonCycle>> isCarouselCycleMap = studentSingleLayerCycleBox.getContentsIncludingParents().stream().map(tessellates -> (LessonCycle) tessellates).collect(Collectors.groupingBy(lessonCycle -> lessonCycle.getCourse().getCurriculum().academicSubject().equals(CarouselFactory.CAROUSEL)));
        isCarouselCycleMap.get(false).forEach(lessonCycle -> cycleFactoryBuilder.enrollStudent(lessonCycle, student));
        enrollStudentInCarouselCycles(isCarouselCycleMap.get(true), student);
    }

    private void enrollStudentInCarouselCycles(List<LessonCycle> lessonCycleList, Student student) {
        if (lessonCycleList == null || lessonCycleList.isEmpty())
            return;
        Set<Course> electives = student.getElectives();
        List<LessonCycle> cyclesFromCarousel = cycleFactoryBuilder.getCyclesFromCarousel(student.getCurrentYearGroup(), electives);
        cyclesFromCarousel.forEach(lessonCycleFromCarousel -> {
            if (!lessonCycleFromCarousel.hasStudent(student))
                cycleFactoryBuilder.enrollStudent(lessonCycleFromCarousel, student);

        });
        SingleLayerCycleBox<Student> studentSingleLayerCycleBox = cycleBoxRegistryReadOnly.getStudentBox(student);
        if (studentSingleLayerCycleBox == null)
            throw new IllegalStateException("Could not find SingleLayerCycleBox for " + student + " in " + cycleBoxRegistryReadOnly);

        cyclesFromCarousel.forEach(studentSingleLayerCycleBox::add);
    }

    @Override
    public Map<? extends Person, SingleLayerCycleBox<? extends Person>> getPersonBoxesMap() {
        return cycleBoxRegistryReadOnly.getPersonBoxesMap();
    }

    private Map<Integer, List<CycleFactory>> getTaskSizeHierarchy(List<CycleFactory> cycleFactoryList) {
        return cycleFactoryList.stream().collect(Collectors.groupingBy(CycleFactory::getMaxUnallocatedTokenSize));
    }
}

