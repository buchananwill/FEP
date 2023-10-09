package com.futuredyme.Sandbox;

import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycle;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycleRegistry;
import com.futuredyme.Data.EducationScheduling.School.FixedCycles;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Models.Cycle;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubSpan;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;

public class JuddFixedCycles implements FixedCycles {
    private final JuddCoursePresets juddCourses;
    private final Cycle juddCycle;
    private final LessonCycleRegistry cycleRegistry;

    private final TimetableQuery timetableQuery;

    private final HashMap<JuddYearGroup, Set<LessonCycle>> fixedCycleMap = new HashMap<>();

    public JuddFixedCycles(JuddCoursePresets juddCourses, Cycle juddCycle, LessonCycleRegistry cycleRegistry) {
        this.juddCourses = juddCourses;
        this.juddCycle = juddCycle;
        this.cycleRegistry = cycleRegistry;
        timetableQuery = new TimetableQuery(juddCycle);

        compileFixedPeriods();
    }

    public Set<LessonCycle> getFixedCycles(AcademicLevel academicLevel) {
        JuddYearGroup juddYearGroup = juddCourses.getYearGroup(academicLevel);

        return new HashSet<>(fixedCycleMap.get(juddYearGroup));
    }

    public void compileFixedPeriods() {
        fixedCycleMap.put(
                JuddYearGroup.YEAR_7,
                Set.of(gamesFixedCycle(JuddYearGroup.YEAR_7, DayOfWeek.FRIDAY, List.of(0, 1)),
                        registrationFixedCycle(JuddYearGroup.YEAR_7, List.of(0, 1))
                )
        );
        fixedCycleMap.put(JuddYearGroup.YEAR_8,
                Set.of(gamesFixedCycle(JuddYearGroup.YEAR_8, DayOfWeek.MONDAY, List.of(0, 1)),
                        registrationFixedCycle(JuddYearGroup.YEAR_8, List.of(0, 1))
                )
        );
        fixedCycleMap.put(JuddYearGroup.YEAR_9,
                Set.of(gamesFixedCycle(JuddYearGroup.YEAR_9, DayOfWeek.TUESDAY, List.of(0, 1)),
                        registrationFixedCycle(JuddYearGroup.YEAR_9, List.of(0, 1))
                )
        );
        fixedCycleMap.put(JuddYearGroup.YEAR_10,
                Set.of(gamesFixedCycle(JuddYearGroup.YEAR_10, DayOfWeek.THURSDAY, List.of(0)),
                        registrationFixedCycle(JuddYearGroup.YEAR_10, List.of(0, 1))
                )
        );
        fixedCycleMap.put(JuddYearGroup.YEAR_11,
                Set.of(gamesFixedCycle(JuddYearGroup.YEAR_11, DayOfWeek.WEDNESDAY, List.of(0)),
//                        gamesFixedCycle(YearGroup.YEAR_11, DayOfWeek.WEDNESDAY, List.of(1)),
                        registrationFixedCycle(JuddYearGroup.YEAR_11, List.of(0, 1))
                )
        );
        fixedCycleMap.put(JuddYearGroup.YEAR_12,
                Set.of(gamesFixedCycle(JuddYearGroup.YEAR_12, DayOfWeek.WEDNESDAY, List.of(0)),
                        gamesFixedCycle(JuddYearGroup.YEAR_12, DayOfWeek.WEDNESDAY, List.of(1)),
                        formPeriodCycle(JuddYearGroup.YEAR_12, DayOfWeek.FRIDAY, 0),
                        registrationFixedCycle(JuddYearGroup.YEAR_12, List.of(0, 1))
                        )
                );
        fixedCycleMap.put(JuddYearGroup.YEAR_13,
                Set.of(formPeriodCycle(JuddYearGroup.YEAR_13, DayOfWeek.FRIDAY, 1),
                        registrationFixedCycle(JuddYearGroup.YEAR_13, List.of(0, 1)))
                );
        }

    private LessonCycle formPeriodCycle(JuddYearGroup juddYearGroup, DayOfWeek dayOfWeek, int weekNumber) {
        Course formPeriod = juddCourses.getCourse(juddYearGroup, SubjectName.FORM_PERIOD);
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


    private LessonCycle gamesFixedCycle(JuddYearGroup juddYearGroup, DayOfWeek dayOfWeek, List<Integer> weekNumbers) {
        Course games = juddCourses.getCourse(juddYearGroup, SubjectName.GAMES);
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

    private LessonCycle registrationFixedCycle(JuddYearGroup juddYearGroup, List<Integer> weekNumbers) {
        Course registration = juddCourses.getCourse(juddYearGroup, SubjectName.REGISTRATION);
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
