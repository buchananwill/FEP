package com.futuredyme.Data.EducationScheduling.School.Builders;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.*;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactoryRegistryReadOnly;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycleRegistry;
import com.futuredyme.Data.EducationScheduling.School.SchoolBuilderInterface;
import com.futuredyme.Data.HungarianAuction.Elements.TaskSource;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerDomain;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerPool;
import com.futuredyme.Data.HungarianAuction.Process.AbstractAuctionHouse;
import com.futuredyme.Data.HungarianAuction.Process.AllocationAuction;
import com.futuredyme.Data.HungarianAuction.Process.AuctionHouse;
import com.futuredyme.Data.HungarianAuction.Process.BreadthFirstAuctionHouse;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Development.TimerLogger;
import com.futuredyme.Sandbox.YearGroup;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

public class SchoolBuilderTree implements SchoolBuilderInterface {
    private static final int ZERO_TOKEN_SIZE = 0;
    private static final int LONG_ALLOCATION_LIMIT = 8;
    private final LessonCycleRegistry lessonCycleRegistry;
    private final CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly;
    private final CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly;
    private final AuctionHouse<CycleFactory> auctionHouse = new BreadthFirstAuctionHouse<>();
    private Queue<AbstractCycleBox<? extends Person>> allocationBoxQueue;
    private int totalAuctionCounter = 0;

    public SchoolBuilderTree(CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly, CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly, LessonCycleRegistry lessonCycleRegistry) {
        this.cycleBoxRegistryReadOnly = cycleBoxRegistryReadOnly;
        this.cycleFactoryRegistryReadOnly = cycleFactoryRegistryReadOnly;
        this.lessonCycleRegistry = lessonCycleRegistry;
    }

    /**
     * RULES FOR ALLOCATION: <br/>
     * 1. It's faster to fail and backtrack than to try to forecast failure.<br/>
     * 2. Always include at least enough days to allocate a lesson time to every allocation entrant.<br/>
     * 3. Include days in tiers of the remaining availability of lesson times. Stop including tiers when days >= number of entrants.<br/>
     * 4. The default mode of allocation is to use proxies, limiting allocations to one per domain per auction.<br/>
     * 5. If auctions contain only a single entrant, or if the remaining periods are clustered on too few days, proxies are not used.
     */
    @Override
    public void allocateYearGroup(List<Student> studentsToAllocate, YearGroup yearGroup) {

        TimerLogger timerLogger = new TimerLogger();

        // EnQueue the yearGroup cycles.
        this.allocationBoxQueue = new LinkedList<>();
        allocationBoxQueue.add(cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup));

        // EnQueue the intersecting cycles.
        allocationBoxQueue.addAll(cycleBoxRegistryReadOnly.getIntersectingBoxes(yearGroup));
        // Enqueue the independent cycles.
        timerLogger.log("Build the factory hierarchy queue");

        while (!allocationBoxQueue.isEmpty()) {
            AbstractCycleBox<? extends Person> tessellationBox = allocationBoxQueue.poll();
//            boolean boxTreeResult = allocateLargeLessonsThisBox(tessellationBox);
            boolean boxTreeResult = allocateLessonsThisBox(tessellationBox);
            if (!boxTreeResult)
                throw new IllegalStateException("And you need error handling for when you reach a box with no viable allocations.");
            auctionHouse.ringFenceCompletedAuctions();
        }
        timerLogger.log("Allocation of Year Group and Intersecting Cycles");

        List<MultiLayerCycleBox<Student>> formGroupBoxesToAllocate = cycleBoxRegistryReadOnly.getFormGroupBoxes(yearGroup);

        allocationBoxQueue.addAll(formGroupBoxesToAllocate);

        while (!allocationBoxQueue.isEmpty()) {
            AbstractCycleBox<? extends Person> tessellationBox = allocationBoxQueue.poll();
//            allocateLargeLessonsThisBox(tessellationBox);
            if (!allocateLessonsThisBox(tessellationBox)) throw new IllegalStateException("Stuck!");
            auctionHouse.ringFenceCompletedAuctions();
        }
        timerLogger.log("Allocation of form group cycles.");


//        timerLogger.printLog();

        buildCompletedCycles(yearGroup);

        studentsToAllocate.forEach(this::enrollStudent);
    }

    private boolean allocateLessonsThisBox(AbstractCycleBox<? extends Person> tessellationBox) {
        LocalTime start = LocalTime.now();

        List<? extends CycleFactory> factoriesForBox = cycleFactoryRegistryReadOnly.getFactoriesForBox(tessellationBox);

        boolean growTree = true;
        boolean extendBranch = true;
        boolean findAlternativeBranch = false;
        boolean resultOfTree = false;

        // Is bottom heavy the best default setting, indeed the only reliable way to allocate?
        AbstractAuctionHouse.AuctionOrientation auctionOrientation = AbstractAuctionHouse.AuctionOrientation.BOTTOM_HEAVY;


        while (growTree) {
            LocalTime current = LocalTime.now();
            // TODO Start a new thread if a search is taking a long time?
            if (Duration.between(start, current).getSeconds() > LONG_ALLOCATION_LIMIT)
                throw new IllegalStateException("Long allocation.");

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
                        .filter(cycleFactory -> cycleFactory.hasTokensOfSize(currentTokenSize))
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
        return getCycleFactoryWorkerPool(tessellationBox);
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

    @NotNull
    WorkerPool<CycleFactory> getCycleFactoryWorkerPool(TessellationBox<CycleFactory> tessellationBox) {
        Set<Worker<CycleFactory>> unMappedWorkersFullHierarchy = tessellationBox.getUnMappedWorkersFullHierarchy();
        Set<WorkerDomain<CycleFactory>> tessellationBoxDomains = tessellationBox.getDomains();
        WorkerPool<CycleFactory> cycleFactoryWorkerPool = new WorkerPool<>(unMappedWorkersFullHierarchy);
        cycleFactoryWorkerPool.setDomains(tessellationBoxDomains);
        if (this.totalAuctionCounter==1 && cycleFactoryWorkerPool.countAvailableWorkers()==0)
            throw new IllegalStateException("Why no workers?");
        return cycleFactoryWorkerPool;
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

    private void enrollStudent(Student student) {
        SingleLayerCycleBox<Student> studentSingleLayerCycleBox = cycleBoxRegistryReadOnly.getStudentBox(student);
        if (studentSingleLayerCycleBox == null)
            throw new IllegalStateException("Could not find SingleLayerCycleBox for " + student + " in " + cycleBoxRegistryReadOnly);
        Map<Boolean, List<LessonCycle>> isCarouselCycleMap = studentSingleLayerCycleBox.getContentsIncludingParents().stream().map(tessellates -> (LessonCycle) tessellates).collect(Collectors.groupingBy(lessonCycle -> lessonCycle.getCourse().getCurriculum().academicSubject().equals(CarouselFactory.CAROUSEL)));
        isCarouselCycleMap.get(false).forEach(lessonCycle -> lessonCycleRegistry.enrollStudentInCycle(student, lessonCycle));
        enrollStudentInCarouselCycles(isCarouselCycleMap.get(true), student);
    }

    // TODO Move this data call to the registry, not the builder.
    private void enrollStudentInCarouselCycles(List<LessonCycle> lessonCycleList, Student student) {
        if (lessonCycleList == null || lessonCycleList.isEmpty())
            return;
        Set<Course> electives = student.getElectives();
        List<LessonCycle> cyclesFromCarousel = cycleFactoryRegistryReadOnly.getCyclesFromCarousel(student.getCurrentYearGroup(), electives);
        cyclesFromCarousel.forEach(lessonCycleFromCarousel -> {
            if (!lessonCycleFromCarousel.hasStudent(student))
                lessonCycleRegistry.enrollStudentInCycle(student, lessonCycleFromCarousel);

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
}

