package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxRegistry;
import com.futuredyme.Data.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.EducationScheduling.Boxes.SingleLayerCycleBox;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.HungarianAuction.Elements.TaskPool;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Development.TimerLogger;
import com.futuredyme.Sandbox.YearGroup;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class SchoolFactory {
    private final SchoolBuilder builder;

    private final CycleBoxRegistry cycleBoxRegistry;

    private final Map<Course, LessonCycle> yearGroupCourseCycleMap = new HashMap<>();

    private final Map<Student, SingleLayerCycleBox<Student>> studentLayerCycleBoxMap = new HashMap<>();
    private final Map<YearGroup, MultiLayerCycleBox<Student>> yearGroupCycleBoxMap = new HashMap<>();
    private final Map<YearGroup, List<MultiLayerCycleBox<Student>>> formGroupCycleBoxMap = new HashMap<>();
    private final Map<YearGroup, Map<MultiLayerCycleBox<Student>, List<CycleFactory>>> yearGroupIntersectingBoxListMap = new HashMap<YearGroup, Map<MultiLayerCycleBox<Student>, List<CycleFactory>>>();

    public List<TessellationBox<TimetablePeriod>> getAllBoxes() {
        return allBoxes;
    }

    public Map<Student, SingleLayerCycleBox<Student>> getStudentBoxesMap() {
        return Collections.unmodifiableMap(studentLayerCycleBoxMap);
    }

    private final List<TessellationBox<TimetablePeriod>> allBoxes = new ArrayList<>();

    public SchoolFactory(SchoolBuilder builder, CycleBoxRegistry cycleBoxRegistry) {
        this.builder = builder;
        this.cycleBoxRegistry = cycleBoxRegistry;
    }

    /**
     * 1. Takes a collection of students, a YearGroup and their electives.
     * 2. Assigns each student a new SingleLayerCycleBox.
     * 3. Creates the required number of FormGroupBoxes
     * 4. Carries out YearGroup level allocation.
     * 5. Carries out FormGroup level allocation.
     */
    public void buildYearGroup(List<Student> studentsToAllocate, YearGroup yearGroup, List<Set<Course>> electiveChoices) {


        formGroupCycleBoxMap.computeIfAbsent(yearGroup, k -> new ArrayList<>()).addAll(builder.createFormGroupCycleBoxes(yearGroup, studentsToAllocate));

        List<MultiLayerCycleBox<Student>> formGroupBoxes = formGroupCycleBoxMap.get(yearGroup);

        // Assign the students to formBoxes before the allocation begins.
        divideStudentsBetweenBoxes(formGroupBoxes, studentsToAllocate);

        // Store the boxes in the master list.
        allBoxes.addAll(formGroupBoxes);

        allocateYearGroup(yearGroup, formGroupBoxes, electiveChoices);

        studentsToAllocate.forEach(this::enrollStudent);
    }

    private void enrollStudent(Student student) {
        SingleLayerCycleBox<Student> studentSingleLayerCycleBox = studentLayerCycleBoxMap.get(student);
        studentSingleLayerCycleBox.getContentsIncludingParents().stream()
                .map(tessellates -> (LessonCycle) tessellates)
                .forEach(lessonCycle -> enrollStudentInCycle(lessonCycle, student));
    }

    /**<p style="font-size: 14px">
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
     * */
    private void allocateYearGroup(YearGroup yearGroup, List<MultiLayerCycleBox<Student>> formGroupBoxes, List<Set<Course>> electiveChoices) {
        TimerLogger timerLogger = new TimerLogger();
        timerLogger.log("Beginning year group allocation: " + yearGroup.toString());

        timerLogger.log("Make the Highest Level Box First.");
        MultiLayerCycleBox<Student> yearGroupCycleBox = getYearGroupMultiLayerBox(yearGroup);
        formGroupBoxes.forEach(yearGroupCycleBox::alignBox);
        timerLogger.log("Done");

        // Generate intersecting CycleFactories and boxes. Overrides the year group to form group hierarchy connection when in use.
        timerLogger.log("Generate partially intersecting cycles and boxes.");
        generateIntersectingFactories(formGroupBoxes, yearGroup, yearGroupCycleBox);
        timerLogger.log("Done");

        // Initialise the lowest level factories next.
        timerLogger.log("Initialise the lowest level factories next.");
        Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> boxBuilderMap = getFormGroupCycleFactoriesMap(yearGroup, formGroupBoxes);
        timerLogger.log("Done");

        // Generate the yearGroup cycles.
        timerLogger.log(" Generate the yearGroup cycles.");
        allocateYearGroupCycles(yearGroup, electiveChoices);
        timerLogger.log("Done");

        timerLogger.log("Generate the intersecting cycles.");
        runYearGroupIntersectingAllocation(yearGroup);
        timerLogger.log("Done");

        timerLogger.log("Generate the independent cycles.");
        // Generate the independent cycles.
        allocateFormGroupCycles(boxBuilderMap, formGroupBoxes);
        timerLogger.log("Done");

        timerLogger.printLog();
    }

    @NotNull
    private Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> getFormGroupCycleFactoriesMap(YearGroup yearGroup, List<MultiLayerCycleBox<Student>> formGroupBoxes) {
        Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> boxBuilderMap = new HashMap<>();
        for (MultiLayerCycleBox<Student> formGroupBox : formGroupBoxes
        ) {
            // Get the independent factories.
            List<CycleFactory> independentFactories = builder.initObligFactories(yearGroup, formGroupBox, AllocationType.INDEPENDENT);

            // Store the independent factories for later reference
            boxBuilderMap.put(formGroupBox, independentFactories);
        }
        return boxBuilderMap;
    }

    private void divideStudentsBetweenBoxes(List<MultiLayerCycleBox<Student>> formGroupBoxList, Collection<Student> studentsToAllocate) {

        // Map the student list to a SingleLayerCycleBox list.
        studentsToAllocate.forEach(student -> studentLayerCycleBoxMap.put(
                        student,
                        (SingleLayerCycleBox<Student>) builder.initSingleLayerCycleBox().setOwner(student)
                )
        );

        Deque<MultiLayerCycleBox<Student>> formGroupBoxDeque = new ArrayDeque<>(formGroupBoxList);
        for (Student student : studentsToAllocate) {
            if (formGroupBoxDeque.isEmpty()) throw new IllegalArgumentException("Where are the boxes?");
            SingleLayerCycleBox<Student> studentSingleLayerCycleBox = studentLayerCycleBoxMap.get(student);
            MultiLayerCycleBox<Student> nextBox = formGroupBoxDeque.poll();
            if (studentSingleLayerCycleBox != null && nextBox != null) {
                nextBox.alignBox(studentSingleLayerCycleBox);
                studentSingleLayerCycleBox.setDomains(nextBox.getDomains());
            }
            formGroupBoxDeque.add(nextBox);
        }

    }


    private void enrollStudentInCycle(LessonCycle lessonCycle, Student student) {
        if (!lessonCycle.getCourse().getCurriculum().academicSubject().equals(CarouselFactory.CAROUSEL)) {
            lessonCycle.enrollStudent(student);
        } else {
            Set<Course> electives = student.getElectives();
            List<LessonCycle> cyclesFromCarousel = builder.getCyclesFromCarousel(student.getCurrentYearGroup(), electives);
            cyclesFromCarousel.forEach(lessonCycleFromCarousel -> {
                if (!lessonCycleFromCarousel.hasStudent(student)) lessonCycleFromCarousel.enrollStudent(student);
            });
            SingleLayerCycleBox<Student> studentSingleLayerCycleBox = studentLayerCycleBoxMap.get(student);
            List<LessonCycle> carouselCyclesList = studentSingleLayerCycleBox.getContents().stream()
                    .map(tessellates -> (LessonCycle) tessellates)
                    .filter(otherLessonCycle -> otherLessonCycle.getCourse().getCurriculum().academicSubject().equals(CarouselFactory.CAROUSEL))
                    .toList();
            if (!carouselCyclesList.isEmpty()) {
                carouselCyclesList.forEach(studentSingleLayerCycleBox::remove);
                cyclesFromCarousel.forEach(studentSingleLayerCycleBox::add);
            }
        }
    }

    private void generateIntersectingFactories(List<MultiLayerCycleBox<Student>> formGroupBoxes, YearGroup yearGroup, MultiLayerCycleBox<Student> yearGroupCycleBox) {
        Map<MultiLayerCycleBox<Student>, List<CycleFactory>> intersectedCycleBoxListMap = builder.makeIntersectingCyclesBoxes(yearGroup, formGroupBoxes,yearGroupCycleBox);

        yearGroupIntersectingBoxListMap.put(yearGroup, intersectedCycleBoxListMap);
    }

    private void runYearGroupIntersectingAllocation(YearGroup yearGroup) {
        Map<MultiLayerCycleBox<Student>, List<CycleFactory>> intersectedCycleBoxListMap = yearGroupIntersectingBoxListMap.get(yearGroup);

        if (intersectedCycleBoxListMap.isEmpty()) return;

        intersectedCycleBoxListMap.forEach((box, factoryList) -> {
            @NotNull TaskPool<CycleFactory> taskPool = Utils.getTaskPool(factoryList);
            builder.addAllocationsToQueue(box, taskPool);
            builder.callAuctions();
            factoryList.forEach(cycleFactory -> {
                LessonCycle cycle = cycleFactory.build();
                box.add(cycle);
            });
            cycleBoxRegistry.addEntry(box);
        });
    }

    private void allocateFormGroupCycles(Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> boxBuilderMap, List<MultiLayerCycleBox<Student>> formGroupBoxes) {
        // Create the non-intersecting task pools.
        Map<TessellationBox<TimetablePeriod>, TaskPool<CycleFactory>> boxTaskPoolMap = Utils.getTessellationBoxTaskPoolMap(boxBuilderMap);

        // Do the independent cycle allocation.
        formGroupBoxes.forEach(levelCycleBox -> {
            builder.addAllocationsToQueue(levelCycleBox, boxTaskPoolMap.get(levelCycleBox));
        });
        builder.callAuctions();

        formGroupBoxes.stream()
                .map(boxBuilderMap::get)
                .flatMap(List::stream)
                .forEach(CycleFactory::build);

        // Build all the independent cycles and put them in the boxes.
//        Utils.buildCyclesAndPutIntoBoxes(boxBuilderMap);
    }

    private void allocateYearGroupCycles(YearGroup yearGroup, List<Set<Course>> electiveChoices) {

        MultiLayerCycleBox<Student> yearGroupCycleBox = getYearGroupMultiLayerBox(yearGroup);
        builder.inputFixedCycles(yearGroup, yearGroupCycleBox);

        List<CycleFactory> representativeFactoryList = new ArrayList<>(
                builder.initObligFactories(yearGroup, yearGroupCycleBox, AllocationType.YEAR_GROUP)
        );

        if (!electiveChoices.isEmpty()) {
            List<CarouselFactory> carouselCycleList = builder.initCarouselFactories(yearGroup, electiveChoices);
            carouselCycleList.forEach(cycleFactory -> cycleFactory.setBoxToConstrainCycle(yearGroupCycleBox));
            representativeFactoryList.addAll(carouselCycleList);
        }
        if (representativeFactoryList.isEmpty()) return;
        generateYearGroupCycles(yearGroupCycleBox, representativeFactoryList);

    }

    private MultiLayerCycleBox<Student> getYearGroupMultiLayerBox(YearGroup yearGroup) {
        return yearGroupCycleBoxMap.computeIfAbsent(
                yearGroup,
                k -> builder.getMultiLayerCycleBox()
        );
    }

    private void getExistingYearGroupCycles(List<SingleLayerCycleBox<Student>> boxList, YearGroup yearGroup, List<Course> courseList) {
        List<LessonCycle> lessonCycleList = courseList.stream()
                .map(yearGroupCourseCycleMap::get)
                .toList();
        MultiLayerCycleBox<Student> existingMultiLayerCycleBox = yearGroupCycleBoxMap.get(yearGroup);
        boxList.forEach(lessonCycleBox -> {
            lessonCycleBox.addAll(lessonCycleList);
            existingMultiLayerCycleBox.alignBox(lessonCycleBox);
//            Utils.incrementCourseTeacherRequirements(lessonCycleList);
        });
    }

    private void generateYearGroupCycles(MultiLayerCycleBox<Student> multiLayerCycleBox,
                                         List<CycleFactory> representativeFactoryList) {
        // Create the intersecting task pool.
        @NotNull TaskPool<CycleFactory> yearGroupTaskPool = Utils.getTaskPool(representativeFactoryList);

        // Year Group Cycles Generated Via Allocation Auction
        builder.addAllocationsToQueue(multiLayerCycleBox, yearGroupTaskPool);
        builder.callAuctions();

        // Add the YearGroup Cycles to the box.
        representativeFactoryList.stream()
                .map(CycleFactory::build)
                .forEach(lessonCycle -> {
                    multiLayerCycleBox.add(lessonCycle);
                    yearGroupCourseCycleMap.put(lessonCycle.getCourse(), lessonCycle);
                });
        cycleBoxRegistry.addEntry(multiLayerCycleBox);
    }


}
