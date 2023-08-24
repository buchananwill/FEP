package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxRegistry;
import com.futuredyme.Data.EducationScheduling.Boxes.IntersectedCycleBox;
import com.futuredyme.Data.EducationScheduling.Boxes.LessonCycleBox;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.HungarianAuction.TaskPool;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBox;
import com.futuredyme.Sandbox.YearGroup;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

public class SchoolFactory {
    private final SchoolBuilder builder;

    private final CycleBoxRegistry cycleBoxRegistry;

    private final Map<Course, LessonCycle> yearGroupIntersectionCourseCycleMap = new HashMap<>();



    private final Map<YearGroup, IntersectedCycleBox<Student>> yearGroupIntersectionBoxMap = new HashMap<>();
    private Map<YearGroup, List<LessonCycleBox<Student>>> yearGroupLessonCycleBoxMap;

    public List<TessellationBox<TimetablePeriod>> getAllBoxes() {
        return allBoxes;
    }

    private final List<TessellationBox<TimetablePeriod>> allBoxes = new ArrayList<>();

    public SchoolFactory(SchoolBuilder builder, CycleBoxRegistry cycleBoxRegistry) {
        this.builder = builder;
        this.cycleBoxRegistry = cycleBoxRegistry;
    }

    /**
     * Three possible kinds of allocation:
     * 1. Full year group intersection.
     * 2. Partial year group intersection.
     * 3. Independent allocation.
     * CASE:
     * 1. If adding a box after the initial allocation round, the box must include the intersecting cycles that already were generated.
     * -> FixedCycles are a special case where the allocation has been manually decided in advance.
     * 2. Allocations must be done in groups according to the size of the intersection. Incomplete intersection sizes must not be allocated.
     * 3. Can only complete after 1 and 2, and fills in remaining space.
     */
    public void buildYearGroup(Collection<Student> studentsToAllocate) {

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

        Map<YearGroup, List<Student>> yearGroupListMap = studentsToAllocate.stream().collect(Collectors.groupingBy(Student::getCurrentYearGroup));

        yearGroupLessonCycleBoxMap = yearGroupListMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> builder.makeIndependentCycleBoxes(entry.getKey(), entry.getValue())
        ));

//        Map<YearGroup, List<LessonCycleBox<Student>>> yearGroupLessonCycleBoxMap = builder.makeIndependentCycleBoxes(studentsToAllocate);

        Map<YearGroup, Map<IntersectedCycleBox<Student>, List<CycleFactory>>> yearGroupMapMap = yearGroupListMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> builder.makePartiallyIntersectingCyclesBoxes(entry.getKey(), entry.getValue())
        ));

        yearGroupMapMap.forEach(this::allocatePartiallyIntersectingCycles);

        yearGroupLessonCycleBoxMap.forEach(this::allocateYearGroup);

        divideStudentsBetweenBoxes(yearGroupLessonCycleBoxMap, studentsToAllocate);

    }

    private void allocatePartiallyIntersectingCycles(YearGroup yearGroup, Map<IntersectedCycleBox<Student>, List<CycleFactory>> intersectedCycleBoxListMap) {
        List<LessonCycleBox<Student>> lessonCycleBoxes = yearGroupLessonCycleBoxMap.get(yearGroup);
        // TODO get out of this mess.
    }

    private void allocateYearGroup(YearGroup yearGroup, List<LessonCycleBox<Student>> yearGroupBoxes) {
        Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> boxBuilderMap = getTessellationBoxCycleFactoriesMap(yearGroup, yearGroupBoxes);
//        }

        // Store the boxes in the master list.
        allBoxes.addAll(yearGroupBoxes);

        // Get or generate the yearGroup intersecting cycles.
        getOrGenerateYearGroupCycles(yearGroupBoxes, yearGroup);

        // Generate partially intersecting cycles.
        generatePartiallyIntersectingCycles(yearGroupBoxes, yearGroup);

        // Generate the independent cycles.
        allocateIndependentCycles(boxBuilderMap, yearGroupBoxes);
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

    private void divideStudentsBetweenBoxes(Map<YearGroup, List<LessonCycleBox<Student>>> yearGroupLessonCycleBoxMap, Collection<Student> studentsToAllocate) {
//        studentsToAllocate.forEach(student -> {
//            List<LessonCycleBox<Student>> lessonCycleBoxes = yearGroupLessonCycleBoxMap.get(student.getCurrentYearGroup());
//            LessonCycleBox<Student> mostVacantBox = lessonCycleBoxes.stream().max(Comparator.comparingInt(LessonCycleBox::getMinimumStudentVacancy)).orElseThrow();
//            if (mostVacantBox.getMinimumStudentVacancy()==0) throw new IllegalStateException("No space to allocate remaining students: " + mostVacantBox);
//            mostVacantBox.getContents().stream()
//                    .map(timetablePeriodCanTessellate -> (LessonCycle) timetablePeriodCanTessellate)
//                    .forEach(lessonCycle -> lessonCycle.enrollStudent(student));
//        });

        for (Student student : studentsToAllocate) {
            List<LessonCycleBox<Student>> lessonCycleBoxes = yearGroupLessonCycleBoxMap.get(student.getCurrentYearGroup());
            boolean seen = false;
            LessonCycleBox<Student> best = null;
            Comparator<LessonCycleBox<Student>> comparator = Comparator.comparingInt(LessonCycleBox::getMinimumStudentVacancy);
            for (LessonCycleBox<Student> lessonCycleBox : lessonCycleBoxes) {
                if (!seen || comparator.compare(lessonCycleBox, best) > 0) {
                    seen = true;
                    best = lessonCycleBox;
                }
            }
            LessonCycleBox<Student> mostVacantBox = (seen ? Optional.of(best) : Optional.<LessonCycleBox<Student>>empty()).orElseThrow();
            if (mostVacantBox.getMinimumStudentVacancy() == 0)
                throw new IllegalStateException("No space to allocate remaining students: " + mostVacantBox);
            mostVacantBox.getContents().stream()
                    .map(timetablePeriodCanTessellate -> (LessonCycle) timetablePeriodCanTessellate)
                    .forEach(lessonCycle -> lessonCycle.enrollStudent(student));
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
        IntersectedCycleBox<Person> intersectedCycleBox = new IntersectedCycleBox<>();
        yearGroupBoxes.forEach(intersectedCycleBox::alignBox);
        List<CycleFactory> cycleFactories = builder.initObligFactories(yearGroup, intersectedCycleBox, AllocationType.PARTIAL_INTERSECTION);
        if (cycleFactories.isEmpty()) return;
        @NotNull TaskPool<CycleFactory> taskPool = Utils.getTaskPool(cycleFactories);
        builder.addAllocationsToQueue(intersectedCycleBox, taskPool);
        builder.callAuctions();
        cycleFactories.forEach(cycleFactory -> {
            LessonCycle cycle = cycleFactory.build();
            intersectedCycleBox.add(cycle);
        });
        cycleBoxRegistry.add(intersectedCycleBox);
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

    private void getOrGenerateYearGroupCycles(List<LessonCycleBox<Student>> boxList, YearGroup yearGroup) {

        IntersectedCycleBox<Student> intersectedCycleBox = yearGroupIntersectionBoxMap.computeIfAbsent(
                yearGroup,
                k -> new IntersectedCycleBox<>()
        );
        List<CycleFactory> representativeFactoryList = builder.initObligFactories(yearGroup, intersectedCycleBox, AllocationType.YEAR_GROUP_INTERSECTION);
        if (representativeFactoryList.isEmpty()) return;

        List<Course> courseList = representativeFactoryList.stream().map(CycleFactory::getCourse).toList();
        long existingIntersectionCycleCount = courseList.stream().filter(yearGroupIntersectionCourseCycleMap::containsKey).count();


        if (existingIntersectionCycleCount == representativeFactoryList.size()) {
            getExistingYearGroupCycles(boxList, yearGroup, courseList);
        } else if (existingIntersectionCycleCount == 0) {
            generateYearGroupCycles(boxList, intersectedCycleBox, representativeFactoryList);
        } else {
            throw new IllegalStateException("Mismatch between number of yeargroup cycles needed and number found: " + courseList + representativeFactoryList);
        }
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
