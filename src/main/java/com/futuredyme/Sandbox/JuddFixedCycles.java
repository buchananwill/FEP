package com.futuredyme.Sandbox;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycleRegistry;
import com.futuredyme.Data.EducationScheduling.School.FixedCycles;
import com.futuredyme.Data.Scheduling.*;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;

public class JuddFixedCycles implements FixedCycles {
    private final JuddCoursePresets juddCourses;
    private final Timetable juddTimetable;
    private final LessonCycleRegistry cycleRegistry;

    private final TimetableQuery timetableQuery;

    private final HashMap<YearGroup, Set<LessonCycle>> fixedCycleMap = new HashMap<>();

    public JuddFixedCycles(JuddCoursePresets juddCourses, Timetable juddTimetable, LessonCycleRegistry cycleRegistry) {
        this.juddCourses = juddCourses;
        this.juddTimetable = juddTimetable;
        this.cycleRegistry = cycleRegistry;
        timetableQuery = new TimetableQuery(juddTimetable);

        compileFixedPeriods();
    }

    public Set<LessonCycle> getFixedCycles(YearGroup yearGroup) {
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
        Optional<CycleDivision> firstPeriodFriday0 = juddTimetable.stream()
                .filter(tP -> matchDayOfWeek(dayOfWeek, tP))
                .filter(tp -> tp.getZeroIndexedWeekNumber()==weekNumber)
                .sorted()
                .findFirst();
        LessonTime formPeriodLessonTime;
        if (firstPeriodFriday0.isPresent()) {formPeriodLessonTime = new LessonTime(firstPeriodFriday0.get());
        CycleFactory formPeriodFactory = new CycleFactory(formPeriod, cycleRegistry, timetableQuery);
        formPeriodFactory.receiveWorkerGrouping(formPeriodLessonTime, null);
        return formPeriodFactory.build();
        } else throw new IllegalStateException("Optional " + firstPeriodFriday0 + " empty - couldn't create cycle.");
    }


    private LessonCycle gamesFixedCycle(YearGroup yearGroup, DayOfWeek dayOfWeek, List<Integer> weekNumbers) {
        Course games = juddCourses.getCourse(yearGroup, SubjectName.GAMES);
        CycleFactory gamesFactory = new CycleFactory(games, cycleRegistry, timetableQuery);

        weekNumbers.stream().map(weekNumber -> {
                            List<CycleDivision> afternoonPeriods = juddTimetable.stream()
                                    .filter(tP -> matchDayOfWeek(dayOfWeek, tP))
                                    .filter(tp -> tp.getStartTime().isAfter(LocalTime.of(13, 0)))
                                    .filter(tp -> tp.getZeroIndexedWeekNumber() == weekNumber)
                                    .toList();
                            return new LessonTime(afternoonPeriods);
                        }
                )
                .forEach(lessonTime -> gamesFactory.receiveWorkerGrouping(lessonTime, null));

        return gamesFactory.build();
    }

    private static boolean matchDayOfWeek(DayOfWeek dayOfWeek, CycleDivision tP) {
        return tP.getZeroIndexedCycleDay() - tP.getZeroIndexedWeekNumber() * 7 == (dayOfWeek.getValue() - Constants.ZERO_INDEX_OFFSET);
    }

    private LessonCycle registrationFixedCycle(YearGroup yearGroup, List<Integer> weekNumbers) {
        Course registration = juddCourses.getCourse(yearGroup, SubjectName.REGISTRATION);
        CycleFactory registrationFactory = new CycleFactory(registration, cycleRegistry, timetableQuery);

        weekNumbers.forEach(integer -> {
            LessonTime lessonTime = juddTimetable.stream()
                    .sorted()
                    .filter(timetablePeriod -> timetablePeriod.getZeroIndexedWeekNumber() == integer)
                    .map(LessonTime::new)
                    .findFirst()
                    .orElseThrow();
            registrationFactory.receiveWorkerGrouping(lessonTime, null);
        });

        return registrationFactory.build();

    }
}
