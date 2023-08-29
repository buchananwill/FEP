package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxRegistry;
import com.futuredyme.Data.EducationScheduling.Boxes.IntersectedCycleBox;
import com.futuredyme.Data.EducationScheduling.Boxes.LessonCycleBox;
import com.futuredyme.Data.EducationScheduling.Cycle.CarouselFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.HungarianAuction.TaskPool;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBox;
import com.futuredyme.Sandbox.YearGroup;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class SchoolFactory {
    private final SchoolBuilder builder;

    private final CycleBoxRegistry cycleBoxRegistry;

    private final Map<Course, LessonCycle> yearGroupIntersectionCourseCycleMap = new HashMap<>();




    private final Map<YearGroup, IntersectedCycleBox<Student>> yearGroupIntersectionBoxMap = new HashMap<>();
    private final Map<YearGroup, List<LessonCycleBox<Student>>> yearGroupLessonCycleBoxMap = new HashMap<>();

    public List<TessellationBox<TimetablePeriod>> getAllBoxes() {
        return allBoxes;
    }

    private final List<TessellationBox<TimetablePeriod>> allBoxes = new ArrayList<>();

    public SchoolFactory(SchoolBuilder builder, CycleBoxRegistry cycleBoxRegistry) {
        this.builder = builder;
        this.cycleBoxRegistry = cycleBoxRegistry;
    }

    /* TODO
     * Three possible kinds of allocation:
     * 1. Full year group intersection.
     * 2. Partial year group intersection - must divide the year group evenly.
     * 3. Independent allocation.
     * CASE:
     * 1. If adding a box after the initial allocation round, the box must include the intersecting cycles that already were generated.
     * -> FixedCycles are a special case where the allocation has been manually decided in advance.
     * 2. Allocations must be done in groups according to the size of the intersection. Incomplete intersection sizes must not be allocated.
     *      Additionally: smaller intersection sizes must only subdivide the hierarchy above, they cannot remix from further up the hierarchy.
     * 3. Can only complete after 1 and 2, and fills in remaining space.
     *
     * Additional concept: carousel allocations. Cycles with equal length can be linked into a carousel, so that alternative student groupings can be shared across the carousel.
     * Carousel Allocation is a type of Partial Year Group Intersection.
     *
     * So where does that leave us? The logic for partially intersecting cycles is considerably more intertwined than I initially thought.
     *
     * SOLUTION: for now, put in a simple placeholder set up, where only one set of partially intersecting cycles is allowed, with a single computation to determine the size.
     */
    public void buildYearGroup(Collection<Student> studentsToAllocate, YearGroup yearGroup, List<Set<Course>> electiveChoices) {

        /* What are the options?
        1. Fixed cycle - ignores number of students.
        2. YearGroupIntersection - ignores number of students.
        3. Partially intersecting cycles - needs to check student per cycle limit and create enough unique cycles for the student number.
        4. Independent cycles - same as 3, but will be larger number of cycles as this is the smallest student group size.

        So:
         1. Find the most restricted size for the independent cycles, and make that number of LessonCycleBoxes. DONE.
         2. Carry out the allocation as previously.
         3. Evenly spread the students between the boxes. DO THIS LAST.

         Partially intersecting cycles:
         1. Need a priority queue ordered by the boxes with the largest intersection first.
         2. If Cycles have the same student capacity , i.e. the same number of intersecting boxes are required, they will join the same round of allocation - as before.
         3. Each yearGroup needs its own PriorityQueue.
        So:
            Map<YearGroup, PriorityQueue<List<IntersectingBoxes>>>

        And then:
           1. Retrieve each queue.
           2. Process each item as previously.


         */



        yearGroupLessonCycleBoxMap.computeIfAbsent(yearGroup, k -> new ArrayList<>()).addAll(builder.makeIndependentCycleBoxes(yearGroup, studentsToAllocate));


//        Map<YearGroup, List<LessonCycleBox<Student>>> yearGroupLessonCycleBoxMap = builder.makeIndependentCycleBoxes(studentsToAllocate);

//        Map<YearGroup, Map<IntersectedCycleBox<Student>, List<CycleFactory>>> yearGroupMapMap = yearGroupListMap.entrySet().stream().collect(Collectors.toMap(
//                Map.Entry::getKey,
//                entry -> builder.makePartiallyIntersectingCyclesBoxes(entry.getKey(), entry.getValue())
//        ));

//        yearGroupMapMap.forEach(this::allocatePartiallyIntersectingCycles);

        allocateYearGroup(yearGroup, yearGroupLessonCycleBoxMap.get(yearGroup), electiveChoices);

        divideStudentsBetweenBoxes(yearGroupLessonCycleBoxMap.get(yearGroup), studentsToAllocate);

    }

    private void allocatePartiallyIntersectingCycles(YearGroup yearGroup, Map<IntersectedCycleBox<Student>, List<CycleFactory>> intersectedCycleBoxListMap) {
        List<LessonCycleBox<Student>> lessonCycleBoxes = yearGroupLessonCycleBoxMap.get(yearGroup);
        // TODO get out of this mess.
    }

    private void allocateYearGroup(YearGroup yearGroup, List<LessonCycleBox<Student>> formGroupBoxes, List<Set<Course>> electiveChoices) {
        Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> boxBuilderMap = getTessellationBoxCycleFactoriesMap(yearGroup, formGroupBoxes);
//        }

        // Store the boxes in the master list.
        allBoxes.addAll(formGroupBoxes);

        // Get or generate the yearGroup intersecting cycles.
        generateYearGroupCycles(formGroupBoxes, yearGroup, electiveChoices);

        // Generate partially intersecting cycles.
        generatePartiallyIntersectingCycles(formGroupBoxes, yearGroup);

        // Generate the independent cycles.
        allocateIndependentCycles(boxBuilderMap, formGroupBoxes);
    }

    @NotNull
    private Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> getTessellationBoxCycleFactoriesMap(YearGroup yearGroup, List<LessonCycleBox<Student>> yearGroupBoxes) {
        Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> boxBuilderMap = new HashMap<>();
        // Check for the fixedCycles or generate them.
        for (LessonCycleBox<Student> box:yearGroupBoxes
             ) {
            getOrGenerateFixedCycles(box, yearGroup);

            // Get the independent factories.
            List<CycleFactory> independentFactories = builder.initObligFactories(yearGroup, box, AllocationType.INDEPENDENT);

            // Store the independent factories for later reference
            boxBuilderMap.put(box, independentFactories);
        }
        return boxBuilderMap;
    }

    private void divideStudentsBetweenBoxes(List<LessonCycleBox<Student>> formGroupBoxList, Collection<Student> studentsToAllocate) {
        Deque<LessonCycleBox<Student>> formGroupBoxDeque = new ArrayDeque<>(formGroupBoxList);
        for (Student student : studentsToAllocate) {
            if (formGroupBoxDeque.isEmpty()) throw new IllegalArgumentException("Where are the boxes?");
            LessonCycleBox<Student> nextBox = formGroupBoxDeque.poll();
            if (nextBox.getMinimumStudentVacancy() == 0)
                throw new IllegalStateException("No space to allocate remaining students: " + nextBox);
            nextBox.getContents().stream()
                    .map(timetablePeriodCanTessellate -> (LessonCycle) timetablePeriodCanTessellate)
                    .forEach(lessonCycle -> this.enrollStudent(lessonCycle, student));
            formGroupBoxDeque.add(nextBox);
        }

    }

    private void enrollStudent(LessonCycle lessonCycle, Student student) {
        if (!lessonCycle.getCourse().getCurriculum().academicSubject().equals(CarouselFactory.CAROUSEL)) {
            lessonCycle.enrollStudent(student);
        } else {
            Set<Course> electives = student.getElectives();
            List<LessonCycle> cyclesFromCarousel = builder.getCyclesFromCarousel(student.getCurrentYearGroup(), electives);
            cyclesFromCarousel.forEach(lessonCycleFromCarousel -> {
                if (!lessonCycleFromCarousel.hasStudent(student)) lessonCycleFromCarousel.enrollStudent(student);
            });
        }
    }

    private void getOrGenerateFixedCycles(LessonCycleBox<Student> box, YearGroup yearGroup) {
        IntersectedCycleBox<Student> studentIntersectedCycleBox = yearGroupIntersectionBoxMap.computeIfAbsent(yearGroup, k -> new IntersectedCycleBox<>());
        Set<LessonCycle> fixedCycles = builder.getFixedCycles(yearGroup);
        studentIntersectedCycleBox.alignBox(box);
        fixedCycles.forEach(studentIntersectedCycleBox::add);
        Utils.incrementCourseTeacherRequirements(
                new ArrayList<>(fixedCycles)
        );

    }

    private void generatePartiallyIntersectingCycles(Collection<LessonCycleBox<Student>> yearGroupBoxes, YearGroup yearGroup) {
        Map<IntersectedCycleBox<Student>, List<CycleFactory>> intersectedCycleBoxListMap = builder.makePartiallyIntersectingCyclesBoxes(yearGroup, yearGroupBoxes);

        if (intersectedCycleBoxListMap.isEmpty()) return;

        intersectedCycleBoxListMap.forEach((box, factoryList) -> {
            @NotNull TaskPool<CycleFactory> taskPool = Utils.getTaskPool(factoryList);
            builder.addAllocationsToQueue(box, taskPool);
            builder.callAuctions();
            factoryList.forEach(cycleFactory -> {
                LessonCycle cycle = cycleFactory.build();
                box.add(cycle);
            });
            cycleBoxRegistry.add(box);
        });
    }

    private void allocateIndependentCycles(Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> boxBuilderMap, List<LessonCycleBox<Student>> yearGroupBoxes) {
        // Create the non-intersecting task pools.
        Map<TessellationBox<TimetablePeriod>, TaskPool<CycleFactory>> boxTaskPoolMap = Utils.getTessellationBoxTaskPoolMap(boxBuilderMap);

        // Do the independent cycle allocation.
        yearGroupBoxes.forEach(levelCycleBox -> {
            builder.addAllocationsToQueue(levelCycleBox, boxTaskPoolMap.get(levelCycleBox));
        });
        builder.callAuctions();

        // Build all the independent cycles and put them in the boxes.
        Utils.buildCyclesAndPutIntoBoxes(boxBuilderMap);
    }

    private void generateYearGroupCycles(List<LessonCycleBox<Student>> boxList, YearGroup yearGroup, List<Set<Course>> electiveChoices) {

        IntersectedCycleBox<Student> intersectedCycleBox = yearGroupIntersectionBoxMap.computeIfAbsent(
                yearGroup,
                k -> new IntersectedCycleBox<>()
        );
        List<CycleFactory> representativeFactoryList = new ArrayList<>(
                builder.initObligFactories(yearGroup, intersectedCycleBox, AllocationType.YEAR_GROUP_INTERSECTION)
        );

        if (!electiveChoices.isEmpty()) {
            List<CarouselFactory> carouselCycleList = builder.initCarouselFactories(yearGroup, electiveChoices);
            carouselCycleList.forEach(cycleFactory -> cycleFactory.setBoxToConstrainCycle(intersectedCycleBox));
            representativeFactoryList.addAll(carouselCycleList);
        }
        if (representativeFactoryList.isEmpty()) return;
        generateYearGroupCycles(boxList, intersectedCycleBox, representativeFactoryList);

    }

    private void getExistingYearGroupCycles(List<LessonCycleBox<Student>> boxList, YearGroup yearGroup, List<Course> courseList) {
        List<LessonCycle> lessonCycleList = courseList.stream()
                .map(yearGroupIntersectionCourseCycleMap::get)
                .toList();
        IntersectedCycleBox<Student> existingIntersectedCycleBox = yearGroupIntersectionBoxMap.get(yearGroup);
        boxList.forEach(lessonCycleBox -> {
            lessonCycleBox.addAll(lessonCycleList);
            existingIntersectedCycleBox.alignBox(lessonCycleBox);
            Utils.incrementCourseTeacherRequirements(lessonCycleList);
    });
    }

    private void generateYearGroupCycles(List<LessonCycleBox<Student>> boxList,
                                         IntersectedCycleBox<Student> intersectedCycleBox,
                                         List<CycleFactory> representativeFactoryList) {
        // Align all boxes in this allocation (which is an entire year group at the moment).
        boxList.forEach(intersectedCycleBox::alignBox);

        // Create the intersecting task pool.
        @NotNull TaskPool<CycleFactory> intersectedTaskPool = Utils.getTaskPool(representativeFactoryList);

        // Do the YearGroup cycles first.
        builder.addAllocationsToQueue(intersectedCycleBox, intersectedTaskPool);
        builder.callAuctions();

        // Add the intersectedCycles to the boxes.
        representativeFactoryList.stream()
                .map(CycleFactory::build)
                .forEach(lessonCycle -> {
                    intersectedCycleBox.add(lessonCycle);
                    yearGroupIntersectionCourseCycleMap.put(lessonCycle.getCourse(), lessonCycle);
                });
        cycleBoxRegistry.add(intersectedCycleBox);
    }


}
