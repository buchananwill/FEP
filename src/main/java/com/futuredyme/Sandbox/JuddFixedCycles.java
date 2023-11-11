package com.futuredyme.Sandbox;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryWorkerGrouping;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.ServiceProductCycleCache;
import com.futuredyme.Data.EducationScheduling.School.FixedCycles;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Models.Cycle;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;

import static com.futuredyme.Sandbox.CoreTypes.*;

public class JuddFixedCycles implements FixedCycles {
    private final CoursePresets courseDatabase;
    private final Cycle juddCycle;
    private final ServiceProductCycleCache cycleRegistry;

    private final TimetableQuery timetableQuery;

    private final Map<ServiceProductCategory, Set<ServiceProductCycle>> fixedCycleMap = new HashMap<>();

    public JuddFixedCycles(CoursePresets courseDatabase, Cycle juddCycle, ServiceProductCycleCache cycleRegistry) {
        this.courseDatabase = courseDatabase;
        this.juddCycle = juddCycle;
        this.cycleRegistry = cycleRegistry;
        timetableQuery = new TimetableQuery(juddCycle);

        compileFixedPeriods();
    }

    public Set<ServiceProductCycle> getFixedCycles(ServiceProductCategory serviceProductGroup) {


        return new HashSet<>(fixedCycleMap.get(serviceProductGroup));
    }

    public void compileFixedPeriods() {


        fixedCycleMap.put(
                courseDatabase.getYearGroupProductCategory(7),
                Set.of(gamesFixedCycle(courseDatabase.getYearGroupProductCategory(7), DayOfWeek.FRIDAY, List.of(0, 1)),
                        registrationFixedCycle(courseDatabase.getYearGroupProductCategory(7), List.of(0, 1))
                )
        );
        fixedCycleMap.put(courseDatabase.getYearGroupProductCategory(8),
                Set.of(gamesFixedCycle(courseDatabase.getYearGroupProductCategory(8), DayOfWeek.MONDAY, List.of(0, 1)),
                        registrationFixedCycle(courseDatabase.getYearGroupProductCategory(8), List.of(0, 1))
                )
        );
        fixedCycleMap.put(courseDatabase.getYearGroupProductCategory(9),
                Set.of(gamesFixedCycle(courseDatabase.getYearGroupProductCategory(9), DayOfWeek.TUESDAY, List.of(0, 1)),
                        registrationFixedCycle(courseDatabase.getYearGroupProductCategory(9), List.of(0, 1))
                )
        );
        fixedCycleMap.put(courseDatabase.getYearGroupProductCategory(10),
                Set.of(gamesFixedCycle(courseDatabase.getYearGroupProductCategory(10), DayOfWeek.THURSDAY, List.of(0)),
                        registrationFixedCycle(courseDatabase.getYearGroupProductCategory(10), List.of(0, 1))
                )
        );
        fixedCycleMap.put(courseDatabase.getYearGroupProductCategory(11),
                Set.of(gamesFixedCycle(courseDatabase.getYearGroupProductCategory(11), DayOfWeek.WEDNESDAY, List.of(0)),
//                        gamesFixedCycle(YearGroup.YEAR_11, DayOfWeek.WEDNESDAY, List.of(1)),
                        registrationFixedCycle(courseDatabase.getYearGroupProductCategory(11), List.of(0, 1))
                )
        );
        fixedCycleMap.put(courseDatabase.getYearGroupProductCategory(12),
                Set.of(gamesFixedCycle(courseDatabase.getYearGroupProductCategory(12), DayOfWeek.WEDNESDAY, List.of(0)),
                        gamesFixedCycle(courseDatabase.getYearGroupProductCategory(12), DayOfWeek.WEDNESDAY, List.of(1)),
                        formPeriodCycle(courseDatabase.getYearGroupProductCategory(12), DayOfWeek.FRIDAY, 0),
                        registrationFixedCycle(courseDatabase.getYearGroupProductCategory(12), List.of(0, 1))
                )
        );
        fixedCycleMap.put(courseDatabase.getYearGroupProductCategory(13),
                Set.of(formPeriodCycle(courseDatabase.getYearGroupProductCategory(13), DayOfWeek.FRIDAY, 1),
                        registrationFixedCycle(courseDatabase.getYearGroupProductCategory(13), List.of(0, 1)))
        );
    }

    private ServiceProductCycle formPeriodCycle(ServiceProductCategory serviceProductGroup, DayOfWeek dayOfWeek, int weekNumber) {
        ServiceProductCycleSchema formPeriod = courseDatabase.getCourse(serviceProductGroup, FORM_PERIOD);
        Optional<CombinedCycleSubSpan> firstPeriodFriday0 = juddCycle.getValidCombinedCycleTimeSpans().stream()
                .filter(tP -> matchDayOfWeek(dayOfWeek, tP))
                .filter(tp -> (tp.getCycleDay() / 7) == weekNumber)
                .sorted()
                .findFirst();
        CombinedCycleSubSpan formPeriodCombinedCycleSubSpan;
        if (firstPeriodFriday0.isPresent()) {
            formPeriodCombinedCycleSubSpan = firstPeriodFriday0.get();
            CycleFactory formPeriodFactory = new CycleFactory(formPeriod, cycleRegistry, timetableQuery);
            formPeriodFactory.receiveWorkerGrouping(new CycleFactoryWorkerGrouping(formPeriodCombinedCycleSubSpan), null);
            return formPeriodFactory.build();
        } else throw new IllegalStateException("Optional " + firstPeriodFriday0 + " empty - couldn't create cycle.");
    }


    private ServiceProductCycle gamesFixedCycle(ServiceProductCategory yearGroupProductCategory, DayOfWeek dayOfWeek, List<Integer> weekNumbers) {
        ServiceProductCycleSchema games = courseDatabase.getCourse(yearGroupProductCategory, GAMES);
        CycleFactory gamesFactory = new CycleFactory(games, cycleRegistry, timetableQuery);

        Set<CombinedCycleSubSpan> validCombinedCycleTimeSpans = new HashSet<>(juddCycle.getValidCombinedCycleTimeSpans());
        validCombinedCycleTimeSpans.removeIf(combinedCycleSubSpan -> !weekNumbers.contains(combinedCycleSubSpan.getCycleDay() / 7));
        validCombinedCycleTimeSpans.removeIf(combinedCycleSubSpan -> !matchDayOfWeek(dayOfWeek, combinedCycleSubSpan));
        validCombinedCycleTimeSpans.removeIf(combinedCycleSubSpan -> combinedCycleSubSpan.getStartTime().isBefore(LocalTime.of(13, 0)));
        validCombinedCycleTimeSpans.removeIf(combinedCycleSubSpan -> combinedCycleSubSpan.getSize()!=2);

        validCombinedCycleTimeSpans.forEach(combinedCycleSubSpan -> gamesFactory.receiveWorkerGrouping(new CycleFactoryWorkerGrouping(combinedCycleSubSpan), null));


        return gamesFactory.build();
    }

    private static boolean matchDayOfWeek(DayOfWeek dayOfWeek, CombinedCycleSubSpan tP) {
        return tP.getDayOfWeek().equals(dayOfWeek);
    }

    private ServiceProductCycle registrationFixedCycle(ServiceProductCategory serviceProductGroup, List<Integer> weekNumbers) {
        ServiceProductCycleSchema registration = courseDatabase.getCourse(serviceProductGroup, REGISTRATION);
        CycleFactory registrationFactory = new CycleFactory(registration, cycleRegistry, timetableQuery);

        weekNumbers.forEach(integer -> {
            CombinedCycleSubSpan combinedCycleSubSpan = juddCycle.stream()
                    .sorted()
                    .filter(timetablePeriod -> timetablePeriod.getZeroIndexedWeekNumber() == integer)
                    .map(CombinedCycleSubSpan::new)
                    .findFirst()
                    .orElseThrow();
            registrationFactory.receiveWorkerGrouping(new CycleFactoryWorkerGrouping(combinedCycleSubSpan), null);
        });

        return registrationFactory.build();

    }
}
