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
import com.futuredyme.Sandbox.YearGroup;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class SchoolFactory {
    private final SchoolBuilder builder;

    private final CycleBoxRegistry cycleBoxRegistry;

    private final Map<Course, LessonCycle> yearGroupIntersectionCourseCycleMap = new HashMap<>();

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
        studentSingleLayerCycleBox.getContents().stream()
                .map(tessellates -> (LessonCycle) tessellates)
                .forEach(lessonCycle -> enrollStudentInCycle(lessonCycle, student));
    }

    private void allocateYearGroup(YearGroup yearGroup, List<MultiLayerCycleBox<Student>> formGroupBoxes, List<Set<Course>> electiveChoices) {

        // Make the Highest Level Box First.
        MultiLayerCycleBox<Student> yearGroupCycleBox = getYearGroupMultiLayerBox(yearGroup);

        // Generate partially intersecting cycles and boxes. Currently has a "side effect" of aligned the three main hierarchy levels. Move to another separate method?
        generateIntersectingFactories(formGroupBoxes, yearGroup, yearGroupCycleBox);

        // Initialise the lowest level factories next.
        Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> boxBuilderMap = getFormGroupCycleFactoriesMap(yearGroup, formGroupBoxes);

        // Generate the yearGroup intersecting cycles.
        allocateYearGroupCycles(formGroupBoxes, yearGroup, electiveChoices);

        runYearGroupIntersectingAllocation(yearGroup);

        // Generate the independent cycles.
        allocateFormGroupCycles(boxBuilderMap, formGroupBoxes);
    }

    @NotNull
    private Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> getFormGroupCycleFactoriesMap(YearGroup yearGroup, List<MultiLayerCycleBox<Student>> formGroupBoxes) {
        Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> boxBuilderMap = new HashMap<>();
        // Check for the fixedCycles or generate them.
        for (MultiLayerCycleBox<Student> formGroupBox : formGroupBoxes
        ) {
            getOrGenerateFixedCycles(formGroupBox, yearGroup);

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
                student, builder.initSingleLayerCycleBox()
        ));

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

    private void getOrGenerateFixedCycles(TessellationBox<TimetablePeriod> box, YearGroup yearGroup) {
        if (yearGroupCycleBoxMap.containsKey(yearGroup)) {
            MultiLayerCycleBox<Student> yearGroupCycleBox = yearGroupCycleBoxMap.get(yearGroup);
            yearGroupCycleBox.alignBox(box);
        } else {
            yearGroupCycleBoxMap.put(yearGroup, builder.getMultiLayerCycleBox());
            MultiLayerCycleBox<Student> yearGroupCycleBox = yearGroupCycleBoxMap.get(yearGroup);
            Set<LessonCycle> fixedCycles = builder.getFixedCycles(yearGroup);
            yearGroupCycleBox.alignBox(box);
            fixedCycles.forEach(yearGroupCycleBox::add);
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

        // Build all the independent cycles and put them in the boxes.
//        Utils.buildCyclesAndPutIntoBoxes(boxBuilderMap);
    }

    private void allocateYearGroupCycles(List<MultiLayerCycleBox<Student>> boxList, YearGroup yearGroup, List<Set<Course>> electiveChoices) {

        MultiLayerCycleBox<Student> yearGroupCycleBox = getYearGroupMultiLayerBox(yearGroup);
        List<CycleFactory> representativeFactoryList = new ArrayList<>(
                builder.initObligFactories(yearGroup, yearGroupCycleBox, AllocationType.YEAR_GROUP)
        );

        if (!electiveChoices.isEmpty()) {
            List<CarouselFactory> carouselCycleList = builder.initCarouselFactories(yearGroup, electiveChoices);
            carouselCycleList.forEach(cycleFactory -> cycleFactory.setBoxToConstrainCycle(yearGroupCycleBox));
            representativeFactoryList.addAll(carouselCycleList);
        }
        if (representativeFactoryList.isEmpty()) return;
        generateYearGroupCycles(boxList, yearGroupCycleBox, representativeFactoryList);

    }

    private MultiLayerCycleBox<Student> getYearGroupMultiLayerBox(YearGroup yearGroup) {
        return yearGroupCycleBoxMap.computeIfAbsent(
                yearGroup,
                k -> builder.getMultiLayerCycleBox()
        );
    }

    private void getExistingYearGroupCycles(List<SingleLayerCycleBox<Student>> boxList, YearGroup yearGroup, List<Course> courseList) {
        List<LessonCycle> lessonCycleList = courseList.stream()
                .map(yearGroupIntersectionCourseCycleMap::get)
                .toList();
        MultiLayerCycleBox<Student> existingMultiLayerCycleBox = yearGroupCycleBoxMap.get(yearGroup);
        boxList.forEach(lessonCycleBox -> {
            lessonCycleBox.addAll(lessonCycleList);
            existingMultiLayerCycleBox.alignBox(lessonCycleBox);
//            Utils.incrementCourseTeacherRequirements(lessonCycleList);
        });
    }

    private void generateYearGroupCycles(List<MultiLayerCycleBox<Student>> boxList,
                                         MultiLayerCycleBox<Student> multiLayerCycleBox,
                                         List<CycleFactory> representativeFactoryList) {
        // Align all boxes in this allocation (which is an entire year group at the moment).
        boxList.forEach(multiLayerCycleBox::alignBox);

        // Create the intersecting task pool.
        @NotNull TaskPool<CycleFactory> intersectedTaskPool = Utils.getTaskPool(representativeFactoryList);

        // Do the YearGroup cycles first.
        builder.addAllocationsToQueue(multiLayerCycleBox, intersectedTaskPool);
        builder.callAuctions();

        // Add the intersectedCycles to the boxes.
        representativeFactoryList.stream()
                .map(CycleFactory::build)
                .forEach(lessonCycle -> {
                    multiLayerCycleBox.add(lessonCycle);
                    yearGroupIntersectionCourseCycleMap.put(lessonCycle.getCourse(), lessonCycle);
                });
        cycleBoxRegistry.addEntry(multiLayerCycleBox);
    }


}
