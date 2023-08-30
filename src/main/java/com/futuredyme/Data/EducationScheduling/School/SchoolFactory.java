package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxRegistry;
import com.futuredyme.Data.EducationScheduling.Boxes.IntersectedCycleBox;
import com.futuredyme.Data.EducationScheduling.Boxes.UnifiedCycleBox;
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

    private final Map<Student, UnifiedCycleBox> studentUnifiedCycleBoxMap = new HashMap<>();
    private final Map<YearGroup, IntersectedCycleBox<Student>> yearGroupIntersectionBoxMap = new HashMap<>();
    private final Map<YearGroup, List<UnifiedCycleBox<Student>>> yearGroupLessonCycleBoxMap = new HashMap<>();

    public List<TessellationBox<TimetablePeriod>> getAllBoxes() {
        return allBoxes;
    }

    private final List<TessellationBox<TimetablePeriod>> allBoxes = new ArrayList<>();

    public SchoolFactory(SchoolBuilder builder, CycleBoxRegistry cycleBoxRegistry) {
        this.builder = builder;
        this.cycleBoxRegistry = cycleBoxRegistry;
    }

    /** 1. Takes a collection of students, a YearGroup and their electives.
     *  2. Assigns each student a new UnifiedCycleBox. TODO: create this method.
     *  3. Creates the required number of FormGroupBoxes TODO: change the FormGroupBoxes to be Intersected ones.
     *  4. Carries out YearGroup level allocation.
     *  5. Carries out FormGroup level allocation.
     * */
    public void buildYearGroup(List<Student> studentsToAllocate, YearGroup yearGroup, List<Set<Course>> electiveChoices) {

        // map the student list to a unified box list.

        yearGroupLessonCycleBoxMap.computeIfAbsent(yearGroup, k -> new ArrayList<>()).addAll(builder.createFormGroupCycleBoxes(yearGroup, studentsToAllocate));

        allocateYearGroup(yearGroup, yearGroupLessonCycleBoxMap.get(yearGroup), electiveChoices);

        divideStudentsBetweenBoxes(yearGroupLessonCycleBoxMap.get(yearGroup), studentsToAllocate);

    }

    private void allocatePartiallyIntersectingCycles(YearGroup yearGroup, Map<IntersectedCycleBox<Student>, List<CycleFactory>> intersectedCycleBoxListMap) {
        List<UnifiedCycleBox<Student>> unifiedCycleBoxes = yearGroupLessonCycleBoxMap.get(yearGroup);
        // TODO get out of this mess.
    }

    private void allocateYearGroup(YearGroup yearGroup, List<UnifiedCycleBox<Student>> formGroupBoxes, List<Set<Course>> electiveChoices) {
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
    private Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> getTessellationBoxCycleFactoriesMap(YearGroup yearGroup, List<UnifiedCycleBox<Student>> yearGroupBoxes) {
        Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> boxBuilderMap = new HashMap<>();
        // Check for the fixedCycles or generate them.
        for (UnifiedCycleBox<Student> box:yearGroupBoxes
             ) {
            getOrGenerateFixedCycles(box, yearGroup);

            // Get the independent factories.
            List<CycleFactory> independentFactories = builder.initObligFactories(yearGroup, box, AllocationType.INDEPENDENT);

            // Store the independent factories for later reference
            boxBuilderMap.put(box, independentFactories);
        }
        return boxBuilderMap;
    }

    private void divideStudentsBetweenBoxes(List<UnifiedCycleBox<Student>> formGroupBoxList, Collection<Student> studentsToAllocate) {
        Deque<UnifiedCycleBox<Student>> formGroupBoxDeque = new ArrayDeque<>(formGroupBoxList);
        for (Student student : studentsToAllocate) {
            if (formGroupBoxDeque.isEmpty()) throw new IllegalArgumentException("Where are the boxes?");
            UnifiedCycleBox<Student> nextBox = formGroupBoxDeque.poll();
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

    private void getOrGenerateFixedCycles(UnifiedCycleBox<Student> box, YearGroup yearGroup) {
        IntersectedCycleBox<Student> studentIntersectedCycleBox = yearGroupIntersectionBoxMap.computeIfAbsent(yearGroup, k -> new IntersectedCycleBox<>());
        Set<LessonCycle> fixedCycles = builder.getFixedCycles(yearGroup);
        studentIntersectedCycleBox.alignBox(box);
        fixedCycles.forEach(studentIntersectedCycleBox::add);
        Utils.incrementCourseTeacherRequirements(
                new ArrayList<>(fixedCycles)
        );

    }

    private void generatePartiallyIntersectingCycles(Collection<UnifiedCycleBox<Student>> yearGroupBoxes, YearGroup yearGroup) {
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

    private void allocateIndependentCycles(Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> boxBuilderMap, List<UnifiedCycleBox<Student>> yearGroupBoxes) {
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

    private void generateYearGroupCycles(List<UnifiedCycleBox<Student>> boxList, YearGroup yearGroup, List<Set<Course>> electiveChoices) {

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

    private void getExistingYearGroupCycles(List<UnifiedCycleBox<Student>> boxList, YearGroup yearGroup, List<Course> courseList) {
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

    private void generateYearGroupCycles(List<UnifiedCycleBox<Student>> boxList,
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
