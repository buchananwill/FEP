package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Boxes.LessonCycleBox;
import com.futuredyme.Data.HungarianAuction.TaskSource;
import com.futuredyme.Data.HungarianAuction.TaskAuctionHouse;
import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.HungarianAuction.Worker;
import com.futuredyme.Data.Interface.ITimetable;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycles;
import com.futuredyme.Data.Scheduling.TimetableQuery;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Currently responsible for the order in which auctions are added to the stack, on the basis on the token size.
 * */

public class SpecificSchoolBuilder {
    private final TimetableQuery queryEngine;
    private final LessonCycles cycleRegistry;
    private final CoursePresets coursePresets;
    private final TaskAuctionHouse<CycleFactory> taskAuctionHouse = new TaskAuctionHouse<>();
    private final FixedCycles fixedCycles;

    public SpecificSchoolBuilder(ITimetable schoolTimetableModel,
                                 LessonCycles cycleRegistry,
                                 CoursePresets coursePresets,
                                 FixedCycles fixedCycles) {
        this.queryEngine = new TimetableQuery(schoolTimetableModel);
        this.cycleRegistry = cycleRegistry;
        this.coursePresets = coursePresets;
        this.fixedCycles = fixedCycles;
    }

    public Set<CycleFactory> initialiseObligatoryBuilders (YearGroup yearGroup, LessonCycleBox<Person> levelCycleBox){
        Set<Course> courses = new HashSet<>(coursePresets.getObligatoryCourses(yearGroup));

        Set<CycleFactory> factorySet = courses.stream()
                .map(course -> new CycleFactory(course, cycleRegistry, queryEngine))
                .collect(Collectors.toSet());
        factorySet.forEach(builder -> builder.setBoxToContainCycle(levelCycleBox));
        return factorySet;
    }

    public LessonCycleBox<Person> getLessonCycleBox(YearGroup yearGroup){
        LessonCycleBox<Person> box = new LessonCycleBox<>(queryEngine.getStartingCapacity());
        box.addAll(this.fixedCycles.getFixedCycles(yearGroup));
        return box;
    }

    public void addTokenAuctionsToQueue(Set<CycleFactory> factories, LessonCycleBox<Person> boxForCycles, int lessonSize) {
        Set<TaskSource<CycleFactory>> taskSourceSet = new HashSet<>(factories);

        Set<Worker<CycleFactory>> lessonTimes = queryEngine.getLessons(lessonSize)
                .filter(lessonTime -> lessonTime.fits(boxForCycles.getResidual().getShape()))
                .collect(Collectors.toSet());

            taskAuctionHouse.openAuctionSeries(lessonTimes, taskSourceSet, lessonSize);
    }

    public void callAuctions() {
        taskAuctionHouse.callRunningAuctions();
    }
}
