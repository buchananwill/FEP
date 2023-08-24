package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.EducationScheduling.Boxes.IntersectedCycleBox;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Boxes.LessonCycleBox;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.HungarianAuction.*;
import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.Interface.ITimetable;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycleRegistry;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBox;
import com.futuredyme.Sandbox.YearGroup;
import org.jetbrains.annotations.NotNull;

import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Currently responsible for the order in which auctions are added to the stack, on the basis on the token size.
 * */

public class SchoolBuilder {
    private final TimetableQuery queryEngine;
    private final LessonCycleRegistry cycleRegistry;
    private final CoursePresets coursePresets;
    private final TaskAuctionHouse<CycleFactory> taskAuctionHouse = new TaskAuctionHouse<>();
    private final Map<TessellationBox<TimetablePeriod>, WorkerPool<CycleFactory>> lessonCycleBoxWorkerPoolMap = new HashMap<>();
    private final FixedCycles fixedCycles;

    public SchoolBuilder(ITimetable schoolTimetableModel,
                         LessonCycleRegistry cycleRegistry,
                         CoursePresets coursePresets,
                         FixedCycles fixedCycles) {
        this.queryEngine = new TimetableQuery(schoolTimetableModel);
        this.cycleRegistry = cycleRegistry;
        this.coursePresets = coursePresets;
        this.fixedCycles = fixedCycles;
    }

    public List<CycleFactory> initObligFactories(YearGroup yearGroup, TessellationBox<TimetablePeriod> box, AllocationType aType){
        if (aType==AllocationType.INDEPENDENT && box.getClass() == IntersectedCycleBox.class ||
            aType!=AllocationType.INDEPENDENT && box.getClass() == LessonCycleBox.class) throw new
                IllegalArgumentException("Box type must match allocation type: " + box + aType);

        Set<Course> courses = getObligatoryCourses(yearGroup, aType);

        List<CycleFactory> factoryList = convertCoursesToCycleFactories(courses);
        factoryList.forEach(factory -> factory.setBoxToConstrainCycle(box));
        return factoryList;
    }

    @NotNull
    private Set<Course> getObligatoryCourses(YearGroup yearGroup, AllocationType allocationType) {
        return coursePresets.getObligatoryCourses(yearGroup)
                .stream()
                .filter(course -> course.getAllocationType().equals(allocationType))
                .collect(Collectors.toSet());
    }

    public LessonCycleBox<Person> initLessonCycleBox(){
        return new LessonCycleBox<>(queryEngine.getStartingCapacity());
    }

    public void addAllocationsToQueue(TessellationBox<TimetablePeriod> boxForCycles, TaskPool<CycleFactory> taskPool) {
        Set<Integer> taskSizesSet = taskPool.getTaskSizesSet();
        Set<TimetablePeriod> shape = boxForCycles.getResidual().getShape();

        // Set the WorkerPool one time. Add valid WorkerGroupings as you need them.
        WorkerPool<CycleFactory> workerPool = lessonCycleBoxWorkerPoolMap.computeIfAbsent(boxForCycles, k -> new WorkerPool<>(shape));

        for (Integer taskSize:taskSizesSet) {

            Set<WorkerGrouping<CycleFactory>> validWorkerGroupings = queryEngine.getLessons(taskSize)
                    .filter(lessonTime -> lessonTime.fits(shape))
                    .filter(this::filterExceptionLessonTimes)
                    .map(lessonTime -> (WorkerGrouping<CycleFactory>) lessonTime)
                    .collect(Collectors.toSet());


            workerPool.addValidWorkerGroupings(validWorkerGroupings);
        }

            taskAuctionHouse.openAuctionSeries(workerPool, taskPool);
    }

    private boolean filterExceptionLessonTimes(LessonTime lessonTime) {
        return lessonTime.length() != 2
                || !lessonTime.getStartTime().equals(LocalTime.of(10, 25));
    }

    public void callAuctions() {
        taskAuctionHouse.callRunningAuctions();
    }

    @NotNull
    private List<CycleFactory> convertCoursesToCycleFactories(Set<Course> courses) {
        return courses.stream()
                .map(course -> new CycleFactory(course, cycleRegistry, queryEngine))
                .toList();
    }

    public Set<LessonCycle> getFixedCycles(YearGroup yearGroup) {
        return fixedCycles.getFixedCycles(yearGroup);
    }

    public List<LessonCycleBox<Student>> makeIndependentCycleBoxes(YearGroup yearGroup, Collection<Student> studentsToAllocate) {
        return this.getYearGroupCycleBoxes(yearGroup, new ArrayList<>(studentsToAllocate));
    }

    private List<LessonCycleBox<Student>> getYearGroupCycleBoxes(YearGroup key, List<Student> students) {
        int boxCapacity = coursePresets.getIndependentTutorGroupSize(key);
        int numberOfIndependentBoxes = computeNumberOfBoxesNeeded(boxCapacity, students);

        return Stream.generate(() -> new LessonCycleBox<Student>(queryEngine.getStartingCapacity()))
                .limit(numberOfIndependentBoxes)
                .toList();
    }

    private int computeNumberOfBoxesNeeded(int boxCapacity, Collection<Student> students) {
        int numberOfStudents = students.size();
        int integerDivision = numberOfStudents / boxCapacity;
        return numberOfStudents % boxCapacity == 0 ?
                integerDivision : integerDivision +1;
    }

    public Map<IntersectedCycleBox<Student>, List<CycleFactory>> makePartiallyIntersectingCyclesBoxes(YearGroup key, Collection<Student> studentsToAllocate) {
        Map<Integer, List<Course>> boxCountCourseMap = coursePresets.getObligatoryCourses(key)
                .stream().filter(course -> course.getAllocationType().equals(AllocationType.PARTIAL_INTERSECTION))
                .collect(Collectors.toMap(
                        Function.identity(),
                        course -> computeNumberOfBoxesNeeded(course.getMaximumStudentsPerCycle(), studentsToAllocate)
                ))
                .entrySet()
                .stream()
                .collect(Collectors.groupingBy(
                        Map.Entry::getValue,
                        Collectors.mapping(Map.Entry::getKey, Collectors.toList())
                ));
        // Integer -> how many boxes to make.
        // Courses -> what cycles to associate with these boxes.
        Map<IntersectedCycleBox<Student>, List<CycleFactory>> masterMap = boxCountCourseMap.entrySet()
                .stream()
                .flatMap(entry -> {
                            Integer numberOfBoxes = entry.getKey();
                            List<Course> courseList = entry.getValue();
                            List<IntersectedCycleBox<Student>> boxList = Stream.generate(IntersectedCycleBox<Student>::new).limit(numberOfBoxes).toList();
                            List<List<CycleFactory>> factoryList = Stream.generate(() -> courseList.stream().map(course -> new CycleFactory(course, cycleRegistry, queryEngine)).toList()).limit(numberOfBoxes).toList();
                            Map<IntersectedCycleBox<Student>, List<CycleFactory>> cycleBoxListMap = IntStream.range(0, numberOfBoxes)
                                    .boxed()
                                    .collect(Collectors.toMap(
                                            boxList::get,
                                            factoryList::get
                                    ));
                            return cycleBoxListMap.entrySet().stream();
                        }

                )
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue
                ));
        return masterMap;
    }

}




