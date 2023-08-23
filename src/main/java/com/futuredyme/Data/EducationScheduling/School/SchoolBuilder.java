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
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBox;
import com.futuredyme.Sandbox.YearGroup;
import org.jetbrains.annotations.NotNull;

import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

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

    public LessonCycleBox<Person> initLessonCycleBox(YearGroup yearGroup){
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
}
