package com.futuredyme.Sandbox;

import com.futuredyme.Data.HungarianAuction.TaskSource;
import com.futuredyme.Data.HungarianAuction.TaskAuctionHouse;
import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.LessonCycle;
import com.futuredyme.Data.EducationScheduling.LevelCycleBox;
import com.futuredyme.Data.HungarianAuction.Worker;
import com.futuredyme.Data.Interface.ITimetable;
import com.futuredyme.Data.Registry.LessonCycles;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetableQuery;

import java.util.*;
import java.util.stream.Collectors;

public class SpecificSchoolBuilder {
    private final TimetableQuery queryEngine;
    private final LessonCycles cycleRegistry;
    private final CoursePresets coursePresets;
    private final TaskAuctionHouse<LessonCycle.Factory> taskAuctionHouse = new TaskAuctionHouse<>();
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

    public Set<LessonCycle.Factory> initialiseObligatoryBuilders (YearGroup yearGroup, LevelCycleBox levelCycleBox){
        Set<Course> courses = new HashSet<>(coursePresets.getObligatoryCourses(yearGroup));

        if (!levelCycleBox.getLevel().equals(coursePresets.getAcademicLevel(yearGroup)))
            throw new IllegalArgumentException("Box level and cycle level mismatch: "+levelCycleBox + " -- " + yearGroup);

        Set<LessonCycle.Factory> factorySet = courses.stream()
                .map(course -> new LessonCycle.Factory(course, cycleRegistry, queryEngine))
                .collect(Collectors.toSet());
        factorySet.forEach(builder -> builder.setBoxToContainCycle(levelCycleBox));
        return factorySet;
    }

    public LevelCycleBox getLevelCycleBox(YearGroup yearGroup){
        LevelCycleBox box = new LevelCycleBox(coursePresets.getAcademicLevel(yearGroup), queryEngine.getStartingCapacity());
        box.addAll(this.fixedCycles.getFixedCycles(yearGroup));
        return box;
    }

    public void addTokenAuctionsToQueue(Set<LessonCycle.Factory> factories, LevelCycleBox boxForCycles, int lessonSize) {
        Set<TaskSource<LessonCycle.Factory>> taskSourceSet = new HashSet<>(factories);

        Set<Worker<LessonCycle.Factory>> lessonTimes = queryEngine.getLessons(lessonSize)
                .filter(lessonTime -> lessonTime.fits(boxForCycles.getResidual().getShape()))
                .collect(Collectors.toSet());

            taskAuctionHouse.openAuctionSeries(lessonTimes, taskSourceSet, lessonSize);
    }

    public void callAuctions() {
        taskAuctionHouse.callRunningAuctions();
    }
}
