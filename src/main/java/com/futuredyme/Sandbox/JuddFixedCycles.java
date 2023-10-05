package com.futuredyme.Sandbox;

import com.futuredyme.Data.Education.AcademicLevel;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycle;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.LessonCycleRegistry;
import com.futuredyme.Data.EducationScheduling.School.FixedCycles;
import com.futuredyme.Data.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Scheduling.Models.Cycle;
import com.futuredyme.Data.Scheduling.Models.CycleSubSpan;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;

public class JuddFixedCycles implements FixedCycles {
    private final JuddCoursePresets juddCourses;
    private final Cycle juddCycle;
    private final LessonCycleRegistry cycleRegistry;

    private final TimetableQuery timetableQuery;

    private final HashMap<YearGroup, Set<LessonCycle>> fixedCycleMap = new HashMap<>();

    public JuddFixedCycles(JuddCoursePresets juddCourses, Cycle juddCycle, LessonCycleRegistry cycleRegistry) {
        this.juddCourses = juddCourses;
        this.juddCycle = juddCycle;
        this.cycleRegistry = cycleRegistry;
        timetableQuery = new TimetableQuery(juddCycle);

        compileFixedPeriods();
    }

    public Set<LessonCycle> getFixedCycles(AcademicLevel academicLevel) {
        YearGroup yearGroup = juddCourses.getYearGroup(academicLevel);

        return new HashSet<>(fixedCycleMap.get(yearGroup));
    }

    public void compileFixedPeriods() {
        fixedCycleMap.put(
                YearGroup.YEAR_7,
                Set.of(gamesFixedCycle(YearGroup.YEAR_7, DayOfWeek.FRIDAY, List.of(0, 1)),
                        registrationFixedCycle(YearGroup.YEAR_7, List.of(0, 1))
                )
        );
        fixedCycleMap.put(YearGroup.YEAR_8,
                Set.of(gamesFixedCycle(YearGroup.YEAR_8, DayOfWeek.MONDAY, List.of(0, 1)),
                        registrationFixedCycle(YearGroup.YEAR_8, List.of(0, 1))
                )
        );
        fixedCycleMap.put(YearGroup.YEAR_9,
                Set.of(gamesFixedCycle(YearGroup.YEAR_9, DayOfWeek.TUESDAY, List.of(0, 1)),
                        registrationFixedCycle(YearGroup.YEAR_9, List.of(0, 1))
                )
        );
        fixedCycleMap.put(YearGroup.YEAR_10,
                Set.of(gamesFixedCycle(YearGroup.YEAR_10, DayOfWeek.THURSDAY, List.of(0)),
                        registrationFixedCycle(YearGroup.YEAR_10, List.of(0, 1))
                )
        );
        fixedCycleMap.put(YearGroup.YEAR_11,
                Set.of(gamesFixedCycle(YearGroup.YEAR_11, DayOfWeek.WEDNESDAY, List.of(0)),
//                        gamesFixedCycle(YearGroup.YEAR_11, DayOfWeek.WEDNESDAY, List.of(1)),
                        registrationFixedCycle(YearGroup.YEAR_11, List.of(0, 1))
                )
        );
        fixedCycleMap.put(YearGroup.YEAR_12,
                Set.of(gamesFixedCycle(YearGroup.YEAR_12, DayOfWeek.WEDNESDAY, List.of(0)),
                        gamesFixedCycle(YearGroup.YEAR_12, DayOfWeek.WEDNESDAY, List.of(1)),
                        formPeriodCycle(YearGroup.YEAR_12, DayOfWeek.FRIDAY, 0),
                        registrationFixedCycle(YearGroup.YEAR_12, List.of(0, 1))
                        )
                );
        fixedCycleMap.put(YearGroup.YEAR_13,
                Set.of(formPeriodCycle(YearGroup.YEAR_13, DayOfWeek.FRIDAY, 1),
                        registrationFixedCycle(YearGroup.YEAR_13, List.of(0, 1)))
                );
        }

    private LessonCycle formPeriodCycle(YearGroup yearGroup, DayOfWeek dayOfWeek, int weekNumber) {
        Course formPeriod = juddCourses.getCourse(yearGroup, SubjectName.FORM_PERIOD);
        Optional<CycleSubSpan> firstPeriodFriday0 = juddCycle.stream()
                .filter(tP -> matchDayOfWeek(dayOfWeek, tP))
                .filter(tp -> tp.getZeroIndexedWeekNumber()==weekNumber)
                .sorted()
                .findFirst();
        CombinedCycleSubSpan formPeriodCombinedCycleSubSpan;
        if (firstPeriodFriday0.isPresent()) {
            formPeriodCombinedCycleSubSpan = new CombinedCycleSubSpan(firstPeriodFriday0.get());
        CycleFactory formPeriodFactory = new CycleFactory(formPeriod, cycleRegistry, timetableQuery);
        formPeriodFactory.receiveWorkerGrouping(formPeriodCombinedCycleSubSpan, null);
        return formPeriodFactory.build();
        } else throw new IllegalStateException("Optional " + firstPeriodFriday0 + " empty - couldn't create cycle.");
    }


    private LessonCycle gamesFixedCycle(YearGroup yearGroup, DayOfWeek dayOfWeek, List<Integer> weekNumbers) {
        Course games = juddCourses.getCourse(yearGroup, SubjectName.GAMES);
        CycleFactory gamesFactory = new CycleFactory(games, cycleRegistry, timetableQuery);

        weekNumbers.stream().map(weekNumber -> {
                            List<CycleSubSpan> afternoonPeriods = juddCycle.stream()
                                    .filter(tP -> matchDayOfWeek(dayOfWeek, tP))
                                    .filter(tp -> tp.getStartTime().isAfter(LocalTime.of(13, 0)))
                                    .filter(tp -> tp.getZeroIndexedWeekNumber() == weekNumber)
                                    .toList();
                            return new CombinedCycleSubSpan(afternoonPeriods);
                        }
                )
                .forEach(lessonTime -> gamesFactory.receiveWorkerGrouping(lessonTime, null));

        return gamesFactory.build();
    }

    private static boolean matchDayOfWeek(DayOfWeek dayOfWeek, CycleSubSpan tP) {
        return tP.getDayOfWeek().equals(dayOfWeek);
    }

    private LessonCycle registrationFixedCycle(YearGroup yearGroup, List<Integer> weekNumbers) {
        Course registration = juddCourses.getCourse(yearGroup, SubjectName.REGISTRATION);
        CycleFactory registrationFactory = new CycleFactory(registration, cycleRegistry, timetableQuery);

        weekNumbers.forEach(integer -> {
            CombinedCycleSubSpan combinedCycleSubSpan = juddCycle.stream()
                    .sorted()
                    .filter(timetablePeriod -> timetablePeriod.getZeroIndexedWeekNumber() == integer)
                    .map(CombinedCycleSubSpan::new)
                    .findFirst()
                    .orElseThrow();
            registrationFactory.receiveWorkerGrouping(combinedCycleSubSpan, null);
        });

        return registrationFactory.build();

    }
}
