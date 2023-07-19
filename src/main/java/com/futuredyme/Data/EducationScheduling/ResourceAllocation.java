package com.futuredyme.Data.EducationScheduling;

import com.futuredyme.Data.Registry.LessonCycles;
import com.futuredyme.Data.Registry.SimpleRegistryQueries;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Data.Interface.RegistryHub;
import com.futuredyme.Data.Interface.Student;
import com.futuredyme.Data.Scheduling.TimetablePeriod;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class ResourceAllocation {
    private final TimetableQuery timetableQuery;
    private final RegistryHub registryHub;


    public ResourceAllocation(TimetableQuery timetableQuery, RegistryHub registryHub) {
        this.timetableQuery = timetableQuery;
        this.registryHub = registryHub;
    }

    public int countSameDayVacancies(TimetablePeriod period, Student student) {
        // Pull in data and method
        int dayNum = period.cycleDay();

        SimpleRegistryQueries<LessonCycle> cycleRegistry = registryHub.getSimpleQueries(LessonCycle.class);

        // Do counting
        int occupiedPeriods = (int) cycleRegistry.getAllEntries().stream()
                .filter(lessonCycle -> lessonCycle.getEnrolledStudents().contains(student))
                .flatMap(LessonCycle::stream)
                .filter(timetablePeriod -> timetablePeriod.cycleDay()==dayNum)
                .count();


        int totalPeriods = timetableQuery.countPeriods(dayNum);

        return totalPeriods - occupiedPeriods;
    }



}
