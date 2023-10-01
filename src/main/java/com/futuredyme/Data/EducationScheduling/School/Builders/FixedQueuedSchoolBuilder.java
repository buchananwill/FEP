package com.futuredyme.Data.EducationScheduling.School.Builders;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.*;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactoryRegistryReadOnly;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycleRegistry;
import com.futuredyme.Data.EducationScheduling.School.TaskQueueBuilder;
import com.futuredyme.Data.HungarianAuction.Elements.*;
import com.futuredyme.Data.HungarianAuction.Process.*;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Sandbox.YearGroup;
import org.jetbrains.annotations.NotNull;

import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class FixedQueuedSchoolBuilder {
    private static final int ZERO_TOKEN_SIZE = 0;
    private static final int LONG_ALLOCATION_LIMIT = 8;
    private final LessonCycleRegistry lessonCycleRegistry;
    private final CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly;
    private final CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly;
    private final AuctionHouse<CycleFactory> auctionHouse = new FixedQueueAuctionHouse<>();
    private final Deque<TaskBatch<CycleFactory>> forwardsQueue;
    private final Deque<TaskBatch<CycleFactory>> backwardsQueue = new ArrayDeque<>();
    private final Map<TaskBatch<CycleFactory>, MultiLayerCycleBox<Student>> batchToBoxMap;
    private final AtomicInteger totalAuctionCounter = new AtomicInteger();
    private boolean useDomainProxies = true;


    public FixedQueuedSchoolBuilder(CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly, CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly, LessonCycleRegistry lessonCycleRegistry, TaskQueueBuilder taskQueueBuilder) {
        this.cycleBoxRegistryReadOnly = cycleBoxRegistryReadOnly;
        this.cycleFactoryRegistryReadOnly = cycleFactoryRegistryReadOnly;
        this.lessonCycleRegistry = lessonCycleRegistry;
        this.forwardsQueue = taskQueueBuilder.getTaskBatchForwardsDeque();
        this.batchToBoxMap = taskQueueBuilder.getBatchToBoxMap();

    }

    /**
     * RULES FOR ALLOCATION: <br/>
     * 1. It's faster to fail and backtrack than to try to forecast failure.<br/>
     * 2. Always include at least enough days to allocate a lesson time to every allocation entrant.<br/>
     * 3. Include days in tiers of the remaining availability of lesson times. Stop including tiers when days >= number of entrants.<br/>
     * 4. The default mode of allocation is to use proxies, limiting allocations to one per domain per auction.<br/>
     * 5. If auctions contain only a single entrant, or if the remaining periods are clustered on too few days, proxies are not used.
     */

    public AllocationAuction.AuctionState processTaskBatchQueue() {
        boolean processForwards = true;
        int startingQueueSize = forwardsQueue.size();
        int currentRootNode = 0;
        while (!forwardsQueue.isEmpty()) {
            if (forwardsQueue.size() + backwardsQueue.size() != startingQueueSize)
                throw new IllegalStateException("Batch disappeared!");
            totalAuctionCounter.incrementAndGet();
            if (processForwards) {
                TaskBatch<CycleFactory> nextBatch = forwardsQueue.poll();
                processForwards = allocateNextBatch(nextBatch);
                if (processForwards) {
                    backwardsQueue.push(nextBatch);
                } else {
                    forwardsQueue.push(nextBatch);
                }
                batchToBoxMap.get(nextBatch).notifyFullStack();
            } else {
                if (backwardsQueue.isEmpty()) {
                    if (!useDomainProxies) {
                        return AllocationAuction.AuctionState.TREE_FAILURE;
                    } else {
                        useDomainProxies = false;
                        processForwards = true;
                        continue;
                    }
                }
                TaskBatch<CycleFactory> previousBatch = backwardsQueue.poll();
                AllocationAuction.AuctionState auctionState = auctionHouse.branchFromLastSuccessfulAuction();
                if (auctionState== AllocationAuction.AuctionState.SUCCESS) {
                    backwardsQueue.push(previousBatch);
                    processForwards = true;
                    if (currentRootNode != backwardsQueue.size()) {
                        String progress = currentRootNode < backwardsQueue.size() ? "Forwards... :-) " : "Backwards... :-(";
                        currentRootNode = backwardsQueue.size();
                        System.out.println("Current root node of search: " + currentRootNode + " " + progress);
                    }
                }
                else {
                    forwardsQueue.push(previousBatch);
                }
                batchToBoxMap.get(previousBatch).notifyFullStack();
            }
        }

        return AllocationAuction.AuctionState.SUCCESS;
    }



    private boolean allocateNextBatch(TaskBatch<CycleFactory> nextBatch) {

        MultiLayerCycleBox<Student> studentMultiLayerCycleBox = batchToBoxMap.get(nextBatch);

        // 2. Workers
        WorkerPool<CycleFactory> cycleFactoryWorkerPool = getPoolOfAvailableWorkers(studentMultiLayerCycleBox);

        // Holding the auction.
        AllocationAuction.AuctionState auctionState = this.auctionHouse.taskBatchAuction(cycleFactoryWorkerPool, nextBatch, useDomainProxies);


        // Here is where we handle a auction that failed.
        if (auctionState != AllocationAuction.AuctionState.SUCCESS) {
            return false;
        }

        studentMultiLayerCycleBox.notifyFullStack();

        return true;
    }

    private WorkerPool<CycleFactory> getPoolOfAvailableWorkers(TessellationBox<CycleFactory> tessellationBox) {
        return getCycleFactoryWorkerPool(tessellationBox);
    }

    @NotNull
    WorkerPool<CycleFactory> getCycleFactoryWorkerPool(TessellationBox<CycleFactory> tessellationBox) {
        Set<Worker<CycleFactory>> unMappedWorkersFullHierarchy = tessellationBox.getUnMappedWorkersFullHierarchy();
        Set<WorkerDomain<CycleFactory>> tessellationBoxDomains = tessellationBox.getDomains();
        WorkerPool<CycleFactory> cycleFactoryWorkerPool = new WorkerPool<>(unMappedWorkersFullHierarchy);
        cycleFactoryWorkerPool.setDomains(tessellationBoxDomains);
        if (this.totalAuctionCounter.get()==1 && cycleFactoryWorkerPool.countAvailableWorkers()==0)
            throw new IllegalStateException("Why no workers?");
        return cycleFactoryWorkerPool;
    }




    public void buildCompletedCycles(YearGroup yearGroup) {

        MultiLayerCycleBox<Student> yearGroupBox = cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup);
        List<? extends CycleFactory> yearGroupFactories = cycleFactoryRegistryReadOnly.getFactories(yearGroupBox);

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
                List<? extends CycleFactory> intersectingFactories = cycleFactoryRegistryReadOnly.getFactories(intersectingBox);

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

    
    public Map<? extends Person, SingleLayerCycleBox<? extends Person>> getPersonBoxesMap() {
        return cycleBoxRegistryReadOnly.getPersonBoxesMap();
    }
}

