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
import com.futuredyme.Data.HungarianAuction.Process.NoQueueAuctionHouse;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Development.TimerLogger;
import com.futuredyme.Sandbox.YearGroup;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

public class SchoolBuilderOne implements RaisePriorityAllocation<CycleFactory>, SchoolBuilderInterface {
    private final CycleFactoryBuilder cycleFactoryBuilder;
    private final CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly;
    private final CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly;
    private final Map<Course, LessonCycle> yearGroupCourseCycleMap = new HashMap<>();
    private final CycleBoxBuilder cycleBoxBuilder;
//    private final TaskAuctionHouse<CycleFactory> taskAuctionHouse = new TaskAuctionHouse<>();
    private final NoQueueAuctionHouse<CycleFactory> noQueueAuctionHouse = new NoQueueAuctionHouse<>();

    public SchoolBuilderOne(CycleBoxBuilder cycleBoxBuilder, CycleFactoryBuilder cycleFactoryBuilder) {
        this.cycleFactoryBuilder = cycleFactoryBuilder;
        this.cycleFactoryRegistryReadOnly = cycleFactoryBuilder.getCycleFactoryRegistry();
        this.cycleBoxBuilder = cycleBoxBuilder;
        this.cycleBoxRegistryReadOnly = cycleBoxBuilder.getCycleBoxReadQueries();

        cycleBoxBuilder.setRaisePriorityAllocation(this);
    }

    /**
     * 1. Takes a collection of students, a YearGroup and their electives.
     * 2. Assigns each student a new SingleLayerCycleBox.
     * 3. Creates the required number of FormGroupBoxes
     * 4. Carries out YearGroup level allocation.
     * 5. Carries out FormGroup level allocation.
     */
    public void buildYearGroup(List<Student> studentsToAllocate, YearGroup yearGroup, List<Set<Course>> electiveChoices, int formGroupSize) {

        List<MultiLayerCycleBox<Student>> formGroupBoxes = cycleBoxBuilder.createFormGroupCycleBoxes(yearGroup, studentsToAllocate, formGroupSize);

        allocateYearGroup(yearGroup, formGroupBoxes, electiveChoices);

        studentsToAllocate.forEach(this::enrollStudent);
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
     *     </li>
     *     <li>
     *      The auction series concept does not work.
     *     </li>
     *     <li>
     *      Auctions need to be generated at the point of use from the remaining resources.
     *     </li>
     *     <li>
     *      CycleBox needs to be able to request an auction of specific Units to a specific set of CanTessellates
     *     </li>
     * </ul>
     */
    private void allocateYearGroup(YearGroup yearGroup, List<MultiLayerCycleBox<Student>> formGroupBoxes, List<Set<Course>> electiveChoices) {
        TimerLogger timerLogger = new TimerLogger();
        timerLogger.log("Beginning year group allocation: " + yearGroup.toString());

        timerLogger.log("Make the Highest Level Box First.");
        MultiLayerCycleBox<Student> yearGroupCycleBox = generateYearGroupBox(yearGroup);
        formGroupBoxes.forEach(yearGroupCycleBox::alignBox);
        timerLogger.log("Done");

        // Generate intersecting factories and boxes. Overrides the year group to form group hierarchy connection when in use.
        timerLogger.log("Generate partially intersecting cycles and boxes.");
        generateIntersectingBoxes(formGroupBoxes, yearGroup);
        timerLogger.log("Done");

        // Initialise the lowest level factories next.
        timerLogger.log("Initialise the lowest level factories next.");
        initFormGroupCycleFactories(yearGroup, formGroupBoxes);
        timerLogger.log("Done");

        // Allocate the yearGroup cycles.
        timerLogger.log(" Generate the yearGroup cycles.");
        runYearGroupAllocation(yearGroup, electiveChoices);
        timerLogger.log("Done");

        // Allocate the intersecting cycles.
        timerLogger.log("Generate the intersecting cycles.");
        runIntersectingCycleAllocation(yearGroup);
        timerLogger.log("Done");

        timerLogger.log("Generate the independent cycles.");
        // Generate the independent cycles.
        runFormGroupCycleAllocation(formGroupBoxes);
        timerLogger.log("Done");

        timerLogger.printLog();
    }


    @NotNull
    private MultiLayerCycleBox<Student> generateYearGroupBox(YearGroup yearGroup) {
        MultiLayerCycleBox<Student> yearGroupBox = cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup);
        if (yearGroupBox == null) {
            yearGroupBox = cycleBoxBuilder.createYearGroupBox(yearGroup);
        }
        return yearGroupBox;
    }

    private void runYearGroupAllocation(YearGroup yearGroup, List<Set<Course>> electiveChoices) {
        MultiLayerCycleBox<Student> yearGroupCycleBox = generateYearGroupBox(yearGroup);
        cycleFactoryBuilder.inputFixedCycles(yearGroup, yearGroupCycleBox);
        List<CycleFactory> representativeFactoryList = new ArrayList<>(cycleFactoryBuilder.initObligatoryFactories(yearGroup, yearGroupCycleBox, AllocationType.YEAR_GROUP));
        if (!electiveChoices.isEmpty()) {
            List<CarouselFactory> carouselCycleList = cycleFactoryBuilder.initCarouselFactories(yearGroup, electiveChoices);
            carouselCycleList.forEach(cycleFactory -> cycleFactory.setBoxToConstrainCycle(yearGroupCycleBox));
            representativeFactoryList.addAll(carouselCycleList);
        }
        if (representativeFactoryList.isEmpty()) return;
        runAllocationLoop(yearGroupCycleBox, representativeFactoryList);

        representativeFactoryList.stream().map(CycleFactory::build).forEach(lessonCycle -> {
            yearGroupCycleBox.add(lessonCycle);
            yearGroupCourseCycleMap.put(lessonCycle.getCourse(), lessonCycle);
        });
    }

    @Override
    public void singleSoDokuAllocation(CycleFactory singletonFactory, WorkerGrouping<CycleFactory> singletonWorkerGrouping) {
        TaskBatch<CycleFactory> cycleFactoryTaskBatch = new TaskBatch<>(Set.of(singletonFactory.getTaskOfSize(singletonWorkerGrouping.getSize())));

        WorkerPool<CycleFactory> cycleFactoryWorkerPool = new WorkerPool<>(singletonWorkerGrouping.getWorkerUnits());
        cycleFactoryWorkerPool.addValidWorkerGroupings(Set.of(singletonWorkerGrouping));

        noQueueAuctionHouse.holdAuction(cycleFactoryWorkerPool, cycleFactoryTaskBatch, null);
    }

    private void runAllocationLoop(AbstractCycleBox<? extends Person> cycleBox, List<CycleFactory> cycleFactoryList) {
        List<TaskSource<CycleFactory>> taskSourceList = cycleFactoryList.stream()
                .map(cycleFactory -> (TaskSource<CycleFactory>) cycleFactory)
                .toList();

        @NotNull TaskPool<CycleFactory> cycleFactoryTaskPool = Utils.getNextTaskPool(taskSourceList);

        while (cycleFactoryTaskPool.hasNextTaskBatch()) {
            // Create the Year Group task pool.
//            WorkerPool<CycleFactory> workerPool;  = Utils.getCycleFactoryWorkerPool(cycleBox, cycleFactoryTaskPool);

            // Year Group Cycles Generated Via Allocation Auction

            // TODO Need to check yellow alerts and inject protected WorkerGroupings.
//            Set<ProtectedWorkers<CycleFactory>> protectedResources = cycleBox.getAlertLevels();
//            taskAuctionHouse.openAuctionSeries(workerPool, cycleFactoryTaskPool, protectedResources);
//
//            this.callAuctions();


            cycleBox.notifyFullStack();
            cycleFactoryTaskPool = Utils.getNextTaskPool(taskSourceList);
        }
    }

//    public void callAuctions() {
//        TimerLogger timerLogger = new TimerLogger();
//        int runningAuctions = taskAuctionHouse.countRunningAuctions();
//
//        timerLogger.log("Start Auctions: " + runningAuctions);
//
//        while (runningAuctions > 0) {
//            taskAuctionHouse.callNextAuction();
//            runningAuctions--;
//            timerLogger.log("Auctions left: " + runningAuctions);
//            timerLogger.log("Domains updated.");
//        }
//
//        timerLogger.printLog();
//    }

    private void generateIntersectingBoxes(List<MultiLayerCycleBox<Student>> formGroupBoxes, YearGroup yearGroup) {
        int numberOfIntersectingBoxes = cycleFactoryBuilder.computeNumberOfIntersectingBoxes(yearGroup, formGroupBoxes);
        List<MultiLayerCycleBox<Student>> intersectingCycleBoxList = cycleBoxBuilder.createIntersectingCyclesBoxes(yearGroup, numberOfIntersectingBoxes);
        if (intersectingCycleBoxList.isEmpty()) return;
        cycleFactoryBuilder.createIntersectingFactories(yearGroup, intersectingCycleBoxList);
    }

    private void runIntersectingCycleAllocation(YearGroup yearGroup) {
        List<MultiLayerCycleBox<Student>> intersectingBoxes = cycleBoxRegistryReadOnly.getIntersectingBoxes(yearGroup);
        if (intersectingBoxes.isEmpty()) return;
        Map<MultiLayerCycleBox<Student>, ? extends List<? extends CycleFactory>> cycleBoxListMap = intersectingBoxes.stream().collect(Collectors.toMap(
                box -> box,
                cycleFactoryRegistryReadOnly::getFactoriesForBox
        ));
        if (cycleBoxListMap.isEmpty()) return;
        cycleBoxListMap.forEach((box, factoryList) -> {
            List<CycleFactory> cycleFactoryList = factoryList.stream().map(cycleFactory -> (CycleFactory) cycleFactory).toList();
            this.runAllocationLoop(box, cycleFactoryList);
            factoryList.forEach(cycleFactory -> {
                LessonCycle cycle = cycleFactory.build();
                box.add(cycle);
            });
        });
    }

    private void initFormGroupCycleFactories(YearGroup yearGroup, List<MultiLayerCycleBox<Student>> formGroupBoxes) {
        for (MultiLayerCycleBox<Student> formGroupBox : formGroupBoxes) {
            // Init the independent factories.
            cycleFactoryBuilder.initObligatoryFactories(yearGroup, formGroupBox, AllocationType.INDEPENDENT);

        }

    }

    private void runFormGroupCycleAllocation(List<MultiLayerCycleBox<Student>> formGroupBoxes) {
        // Create the Form Group task pools.
        for (MultiLayerCycleBox<Student> formGroupBox : formGroupBoxes) {
            List<CycleFactory> cycleFactoryList = cycleFactoryRegistryReadOnly.getFactoriesForBox(formGroupBox).stream().map(cycleFactory -> (CycleFactory) cycleFactory).toList();
            runAllocationLoop(formGroupBox, cycleFactoryList);
            cycleFactoryList.stream().map(CycleFactory::build).forEach(formGroupBox::add);
        }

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

            noQueueAuctionHouse.holdAuction(cycleFactoryWorkerPool, taskBatch, null);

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

    public Map<? extends Person, SingleLayerCycleBox<? extends Person>> getPersonBoxesMap() {
        return cycleBoxRegistryReadOnly.getPersonBoxesMap();
    }
}
