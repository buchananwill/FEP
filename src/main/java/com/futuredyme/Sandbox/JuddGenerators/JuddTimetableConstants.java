package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.TimeSpan;
import com.futuredyme.Sandbox.CycleModelGenerator;
import com.futuredyme.ServiceLayers.Repositories.CycleRepository;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanGroupRepository;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import com.futuredyme.ServiceLayers.Repositories.TimeSpanRepository;
import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.IntStream;

@Component
@Profile("init-judd")
public class JuddTimetableConstants {

    private final SessionFactory sessionFactory;

    private final TimeSpanRepository timeSpanRepository;

    private final CycleSubspanRepository cycleSubspanRepository;

    private final CycleSubspanGroupRepository cycleSubspanGroupRepository;

    private final CycleRepository cycleRepository;

    public JuddTimetableConstants(SessionFactory sessionFactory, TimeSpanRepository timeSpanRepository, CycleSubspanRepository cycleSubspanRepository, CycleSubspanGroupRepository cycleSubspanGroupRepository, CycleRepository cycleRepository) {
        this.sessionFactory = sessionFactory;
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
        List<TimeSpan> timeSpanList = cycleSubspanList.stream().map(CycleSubspan::getTimeSpan).distinct().toList();
        cycleRepository.save(cycle);
        timeSpanRepository.saveAll(timeSpanList);
        cycleSubspanRepository.saveAll(cycleSubspanList);
        validCycleSubspanGroups.forEach(CycleSubspanGroup::prePersist);
        cycleSubspanGroupRepository.saveAllAndFlush(validCycleSubspanGroups);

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

    public Cycle buildTimetable() {
        Map<LocalTime, TimeSpan> timeDivisionMap = new HashMap<>();

        Cycle juddCycle = new Cycle(14);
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
                    juddCycle.addCycleSubspan(new CycleSubspan(
                            timeSpan,
                            zicd,
                            timeSpan.getName(),
                            juddCycle
                    ));
                }
            }
        }

        juddCycle.addValidSubspanGroupSize(1);
        juddCycle.addValidSubspanGroupSize(2);

        Set<LocalTime> exceptionTimes = Set.of(
                LocalTime.of(9, 40),
                LocalTime.of(10, 25)
        );

        Function<List<CycleSubspan>, Boolean> continuousLessonCalculator = CycleModelGenerator.getContinuousLessonCalculator(juddCycle, exceptionTimes);


        List<CycleSubspanGroup> validCycleSubspanGroups = juddCycle.getValidCycleSubspanGroupSizes().stream()
                .flatMap(size -> IntStream.range(0, juddCycle.getCycleSubSpans().size() - size + 1)
                        .mapToObj(i -> juddCycle.getCycleSubSpans().subList(i, i + size))
                        .filter(continuousLessonCalculator::apply)
                        .map(CycleSubspanGroup::new))
                .toList();



        juddCycle.setCycleStartDay(DayOfWeek.MONDAY);

        return juddCycle;
    }


}
