package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Entities.Time.*;
import com.futuredyme.ServiceLayers.Repositories.CycleRepository;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanGroupRepository;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import com.futuredyme.ServiceLayers.Repositories.TimeSpanRepository;
import com.futuredyme.Sandbox.GeneratorsV2.CycleSubspanGroupGenerator;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;

@Component
@Profile("init-judd")
public class JuddTimetableConstants {

    public static final int JUDD_CYCLE_LENGTH_IN_WEEKS = 2;
    public static final int JUDD_MAX_GROUP_SIZE = 2;
    public static final Set<Integer> JUDD_VALID_CYCLE_SUBSPAN_GROUP_SIZES = Set.of(1, 2);

    private final TimeSpanRepository timeSpanRepository;

    private final CycleSubspanRepository cycleSubspanRepository;

    private final CycleSubspanGroupRepository cycleSubspanGroupRepository;

    private final CycleRepository cycleRepository;

    public JuddTimetableConstants(TimeSpanRepository timeSpanRepository, CycleSubspanRepository cycleSubspanRepository, CycleSubspanGroupRepository cycleSubspanGroupRepository, CycleRepository cycleRepository) {
        this.timeSpanRepository = timeSpanRepository;
        this.cycleSubspanRepository = cycleSubspanRepository;
        this.cycleSubspanGroupRepository = cycleSubspanGroupRepository;
        this.cycleRepository = cycleRepository;
    }

    @Transactional
    public void run() {
        Cycle cycle = this.buildTimetable();
        Set<CycleSubspanGroup> validCycleSubspanGroups = new HashSet<>(cycle.getValidCycleSubspanGroups());
        List<CycleSubspan> cycleSubspanList = validCycleSubspanGroups.stream().map(CycleSubspanGroup::getCycleSubSpans).flatMap(Collection::stream).distinct().toList();

        /*
         * I think these are all redundant, having moved to a "save CSG before adding joins" policy.
         * */
//        List<TimeSpan> timeSpanList = cycleSubspanList.stream().map(CycleSubspan::getTimeSpan).distinct().toList();
//        timeSpanRepository.saveAll(timeSpanList);
//        cycleSubspanRepository.saveAll(cycleSubspanList);
//        validCycleSubspanGroups.forEach(CycleSubspanGroup::onJoinsChange);
//        cycleSubspanGroupRepository.saveAllAndFlush(validCycleSubspanGroups);
    }

    private static final int NUMBER_OF_PERIODS = 6;
    private static final int[][] PERIOD_START_TIMES = {
            {9, 10},
            {10, 0},
            {11, 20},
            {12, 10},
            {14, 0},
            {14, 50},
    };

    private static final int[][] PERIOD_END_TIMES = {
            {10, 00},
            {10, 55},
            {12, 10},
            {13, 5},
            {14, 50},
            {15, 45}
    };



    private static DayOfWeek[] getSchoolDays() {
        var schoolDays =  new DayOfWeek[5];

        schoolDays[0] = DayOfWeek.MONDAY;
        schoolDays[1] = DayOfWeek.TUESDAY;
        schoolDays[2] = DayOfWeek.WEDNESDAY;
        schoolDays[3] = DayOfWeek.THURSDAY;
        schoolDays[4] = DayOfWeek.FRIDAY;

        return schoolDays;
    }


    private static LocalTime getPeriodStartTime(int week, DayOfWeek day, int period) {
        int hour;
        int minute;
        LocalTime startTime = null;

        if (day != DayOfWeek.MONDAY) {
            hour = PERIOD_START_TIMES[period][0];
            minute = PERIOD_START_TIMES[period][1];
            startTime = LocalTime.of(hour, minute);
        }

        if (day == DayOfWeek.MONDAY) {
            if (period > 1) {
                hour = PERIOD_START_TIMES[period][0];
                minute = PERIOD_START_TIMES[period][1];
                startTime = LocalTime.of(hour, minute);
            }
           if (period == 1) {
               hour = 10;
               minute = 25;
               startTime = LocalTime.of(hour, minute);

           }
           if (period == 0) {
               hour = 10;
               minute = 10;
               startTime = LocalTime.of(hour, minute);
           }
           if (period == 2) {
               hour = 11;
               minute = 15;
               startTime = LocalTime.of(hour, minute);
           }

        }

        return startTime;
    }


    private static LocalTime getPeriodEndTime(int week, DayOfWeek day, int period) {
        int hour;
        int minute;
        LocalTime endTime = null;

        if (day != DayOfWeek.MONDAY) {
            hour = PERIOD_END_TIMES[period][0];
            minute = PERIOD_END_TIMES[period][1];
            endTime = LocalTime.of(hour, minute);
        }

        if (day == DayOfWeek.MONDAY) {
            if (period > 1) {
                hour = PERIOD_END_TIMES[period][0];
                minute = PERIOD_END_TIMES[period][1];
                endTime = LocalTime.of(hour, minute);
            }
            if (period == 1) {
                hour = 11;
                minute = 15;
                endTime = LocalTime.of(hour, minute);

            }
            if (period == 0) {
                hour = 10;
                minute = 25;
                endTime = LocalTime.of(hour, minute);
            }
            if (period == 2) {
                hour = 12;
                minute = 10;
                endTime = LocalTime.of(hour, minute);
            }


        }

        return endTime;
    }

    private Cycle buildTimetable() {
        Map<LocalTime, TimeSpan> timeDivisionMap = new HashMap<>();

        Cycle juddCycle = new Cycle(JUDD_CYCLE_LENGTH_IN_WEEKS);
        for (int week = 0; week < juddCycle.getCycleLengthInWeeks(); week++) {
            for (int dayValue = 0; dayValue < getSchoolDays().length; dayValue++) {
                DayOfWeek day = getSchoolDays()[dayValue];
                for (int period = 0; period < NUMBER_OF_PERIODS; period++) {
                    LocalTime periodStartTime = getPeriodStartTime(week, day, period);
                    LocalTime periodEndTime = getPeriodEndTime(week, day, period);
                    TimeSpan timeSpan = timeDivisionMap.computeIfAbsent(periodStartTime, k -> new TimeSpan(periodStartTime, periodEndTime));
                    int zicd = week * DayOfWeek.values().length + dayValue;
                    if (timeSpan.getName() == null) {
                        if (day.equals(DayOfWeek.MONDAY)) {
                            String name = period == 0 ? "Registration" :
                                    period > 2 ? String.format("Period %s", period + 1) :
                                            String.format("Period %s Monday", period + 1);
                            timeSpan.setName(name);
                        } else {
                            timeSpan.setName(String.format("Period %s", period + 1));
                        }
                    }
                    juddCycle.createCycleSubspan(
                            timeSpan,
                            zicd,
                            timeSpan.getName()
                    );
                }
            }
        }

        Set<LocalTime> exceptionTimes = Set.of(
                LocalTime.of(9, 40),
                LocalTime.of(10, 25)
        );

        cycleRepository.saveAndFlush(juddCycle);
        CycleSubspanGroupGenerator.generateContiguousCycleSubspanGroups(juddCycle, exceptionTimes, cycleSubspanGroupRepository, cycleSubspanRepository, JUDD_VALID_CYCLE_SUBSPAN_GROUP_SIZES);


        juddCycle.setCycleStartDay(DayOfWeek.MONDAY);

        return juddCycle;
    }


}
