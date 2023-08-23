package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxRegistry;
import com.futuredyme.Data.EducationScheduling.Boxes.IntersectedCycleBox;
import com.futuredyme.Data.EducationScheduling.Boxes.LessonCycleBox;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.HungarianAuction.TaskOffering;
import com.futuredyme.Data.HungarianAuction.TaskPool;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBox;
import com.futuredyme.Sandbox.YearGroup;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class SchoolFactory {
    private final SchoolBuilder builder;

    private final CycleBoxRegistry cycleBoxRegistry;

    private final Map<Course, LessonCycle> yearGroupIntersectionCourseCycleMap = new HashMap<>();

    private final Map<YearGroup, IntersectedCycleBox<Person>> yearGroupIntersectionBoxMap = new HashMap<>();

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
    public void buildYearGroup(int numberOfAllocations, YearGroup yearGroup) {
        ArrayList<LessonCycleBox<Person>> yearGroupBoxes = new ArrayList<>();

        // Data maps
        Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> boxBuilderMap = new HashMap<>();

        // Initialise the cycles and boxes for allocation.
        for (int i = 0; i < numberOfAllocations; i++) {

            // Make a new cycle box.
            LessonCycleBox<Person> box = builder.initLessonCycleBox(yearGroup);

            // Check for the fixedCycles or generate them.
            getOrGenerateFixedCycles(box, yearGroup);

            // Get the independent factories.
            List<CycleFactory> independentFactories = builder.initObligFactories(yearGroup, box, AllocationType.INDEPENDENT);

            // Store the independent factories for later reference
            boxBuilderMap.put(box, independentFactories);
            yearGroupBoxes.add(box);
        }

        // Store the boxes in the master list.
        allBoxes.addAll(yearGroupBoxes);

        // Get or generate the yearGroup intersecting cycles.
        getOrGenerateYearGroupCycles(yearGroupBoxes, yearGroup);

        // Generate partially intersecting cycles.
        generatePartiallyIntersectingCycles(yearGroupBoxes, yearGroup);

        // Generate the independent cycles.
        allocateIndependentCycles(boxBuilderMap, yearGroupBoxes);

    }

    private void getOrGenerateFixedCycles(LessonCycleBox<Person> box, YearGroup yearGroup) {
        IntersectedCycleBox<Person> personIntersectedCycleBox = yearGroupIntersectionBoxMap.computeIfAbsent(yearGroup, k -> new IntersectedCycleBox<>());
        Set<LessonCycle> fixedCycles = builder.getFixedCycles(yearGroup);
        personIntersectedCycleBox.alignBox(box);
        fixedCycles.forEach(personIntersectedCycleBox::add);
        Utils.incrementCourseTeacherRequirements(
                new ArrayList<>(fixedCycles)
        );

    }

    private void generatePartiallyIntersectingCycles(Collection<LessonCycleBox<Person>> yearGroupBoxes, YearGroup yearGroup) {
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

    private void allocateIndependentCycles(Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> boxBuilderMap, ArrayList<LessonCycleBox<Person>> yearGroupBoxes) {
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

    private void getOrGenerateYearGroupCycles(List<LessonCycleBox<Person>> boxList, YearGroup yearGroup) {

        IntersectedCycleBox<Person> intersectedCycleBox = yearGroupIntersectionBoxMap.computeIfAbsent(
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

    private void getExistingYearGroupCycles(List<LessonCycleBox<Person>> boxList, YearGroup yearGroup, List<Course> courseList) {
        List<LessonCycle> lessonCycleList = courseList.stream()
                .map(yearGroupIntersectionCourseCycleMap::get)
                .toList();
        IntersectedCycleBox<Person> existingIntersectedCycleBox = yearGroupIntersectionBoxMap.get(yearGroup);
        boxList.forEach(lessonCycleBox -> {
            lessonCycleBox.addAll(lessonCycleList);
            existingIntersectedCycleBox.alignBox(lessonCycleBox);
            Utils.incrementCourseTeacherRequirements(lessonCycleList);
    });
    }

    private void generateYearGroupCycles(List<LessonCycleBox<Person>> boxList,
                                         IntersectedCycleBox<Person> intersectedCycleBox,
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
