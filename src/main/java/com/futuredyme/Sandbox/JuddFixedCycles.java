package com.futuredyme.Sandbox;

import com.futuredyme.DomainData.EducationScheduling.Cycle.ServiceProductCycleCache;
import com.futuredyme.DomainData.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.DomainData.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.DomainData.EducationScheduling.School.CourseCache;
import com.futuredyme.DomainData.EducationScheduling.School.FixedCycles;
import com.futuredyme.GenericData.Timetables.Functions.TimetableQuery;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspanJoin;
import com.futuredyme.GenericData.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import org.jetbrains.annotations.NotNull;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;

public class JuddFixedCycles implements FixedCycles {
    private final CourseCache courseDatabase;
    private final ServiceProductCycleCache cycleRegistry;

    private final TimetableQuery timetableQuery;

    private final Map<KnowledgeLevel, Set<ServiceProductSeries>> fixedCycleMap = new HashMap<>();

    public JuddFixedCycles(CourseCache courseDatabase, TimetableQuery juddCycle, ServiceProductCycleCache cycleRegistry) {
        this.courseDatabase = courseDatabase;
        this.cycleRegistry = cycleRegistry;
        timetableQuery = juddCycle;

        compileFixedPeriods();
    }

    public Set<ServiceProductSeries> getFixedCycles(KnowledgeLevel knowledgeLevel) {


        return new HashSet<>(fixedCycleMap.get(knowledgeLevel));
    }

    public void compileFixedPeriods() {

        for (int i = 7; i < 14; i++) {
            KnowledgeLevel knowledgeLevel = courseDatabase.getKnowledgeLevel(i);
            Set<ServiceProductSeries> serviceProductSeries = getServiceProductCycles(knowledgeLevel);
            fixedCycleMap.put(
                    knowledgeLevel,
                    serviceProductSeries
            );
        }

    }

    @NotNull
    private Set<ServiceProductSeries> getServiceProductCycles(KnowledgeLevel knowledgeLevel) {
        Integer levelOrdinal = knowledgeLevel.getLevelOrdinal();
        switch (levelOrdinal) {
            case 7 -> {
                return Set.of(
                        gamesFixedCycle(knowledgeLevel, DayOfWeek.FRIDAY, List.of(0, 1)),
                        registrationFixedCycle(knowledgeLevel, List.of(0, 1))
                );
            }
            case 8 -> {
                return Set.of(
                        gamesFixedCycle(knowledgeLevel, DayOfWeek.MONDAY, List.of(0, 1)),
                        registrationFixedCycle(knowledgeLevel, List.of(0, 1))
                );
            }
            case 9 -> {
                return Set.of(
                        gamesFixedCycle(knowledgeLevel, DayOfWeek.TUESDAY, List.of(0, 1)),
                        registrationFixedCycle(knowledgeLevel, List.of(0, 1))
                );

            }
            case 10 -> {
                return Set.of(
                        gamesFixedCycle(knowledgeLevel, DayOfWeek.THURSDAY, List.of(0)),
                        registrationFixedCycle(knowledgeLevel, List.of(0, 1))
                );

            }
            case 11 -> {
                return Set.of(
                        gamesFixedCycle(knowledgeLevel, DayOfWeek.WEDNESDAY, List.of(0)),
                        registrationFixedCycle(knowledgeLevel, List.of(0, 1)));

            }
            case 12 -> {
                return Set.of(
//                        gamesFixedCycle(knowledgeLevel, DayOfWeek.WEDNESDAY, List.of(0)),
                        gamesFixedCycle(knowledgeLevel, DayOfWeek.WEDNESDAY, List.of(1)),
//                        formPeriodCycle(knowledgeLevel, DayOfWeek.FRIDAY, 0),
                        registrationFixedCycle(knowledgeLevel, List.of(0, 1))
                );

            }
            case 13 -> {
                return Set.of(
                        formPeriodCycle(knowledgeLevel, DayOfWeek.FRIDAY, 1),
                        registrationFixedCycle(knowledgeLevel, List.of(0, 1)));

            }
            default -> throw new IllegalStateException("Unexpected value: " + levelOrdinal);
        }

    }

    private ServiceProductSeries formPeriodCycle(KnowledgeLevel knowledgeLevel, DayOfWeek dayOfWeek, int weekNumber) {
        ServiceProductSeriesSchema formPeriod = courseDatabase.getCourse(knowledgeLevel, AcademicConstants.FORM_PERIOD);
        Optional<CycleSubspanGroup> firstPeriodFriday0 = timetableQuery.getCycleSubspanJoins().stream()
                .filter(tP -> matchDayOfWeek(dayOfWeek, tP))
                .filter(tp -> (tp.getCycleSubspan().getZeroIndexedCycleDay() / 7) == weekNumber)
                .map(CycleSubspanJoin::getCycleSubspanGroup)
                .distinct()
                .sorted()
                .findFirst();
        CycleSubspanGroup formPeriodCycleSubspanGroup;
        if (firstPeriodFriday0.isPresent()) {
            formPeriodCycleSubspanGroup = firstPeriodFriday0.get();
            CycleFactory formPeriodFactory = new CycleFactory(formPeriod, cycleRegistry, timetableQuery);
            formPeriodFactory.receiveWorkerGrouping(new CycleWorkerGrouping(formPeriodCycleSubspanGroup), new TaskRequest<>(formPeriodFactory, new EntryToken<>(formPeriodCycleSubspanGroup.getSize())));
            return formPeriodFactory.build();
        } else throw new IllegalStateException("Optional " + firstPeriodFriday0 + " empty - couldn't create cycle.");
    }


    private ServiceProductSeries gamesFixedCycle(KnowledgeLevel knowledgeLevel, DayOfWeek dayOfWeek, List<Integer> weekNumbers) {
        ServiceProductSeriesSchema games = courseDatabase.getCourse(knowledgeLevel, AcademicConstants.GAMES);
        CycleFactory gamesFactory = new CycleFactory(games, cycleRegistry, timetableQuery);

        Set<CycleSubspanJoin> validCombinedCycleTimeSpans = new HashSet<>(timetableQuery.getCycleSubspanJoins());
        validCombinedCycleTimeSpans.removeIf(cycleSubspanJoin -> !weekNumbers.contains(cycleSubspanJoin.getCycleSubspan().getZeroIndexedCycleDay() / 7));
        validCombinedCycleTimeSpans.removeIf(combinedCycleSubSpan -> !matchDayOfWeek(dayOfWeek, combinedCycleSubSpan));
        validCombinedCycleTimeSpans.removeIf(cycleSubspanJoin -> cycleSubspanJoin.getCycleSubspan().getStartTime().isBefore(LocalTime.of(13, 0)));
        validCombinedCycleTimeSpans.removeIf(cycleSubspanJoin -> cycleSubspanJoin.getCycleSubspanGroup().getSize()!=2);

        validCombinedCycleTimeSpans.stream().map(CycleSubspanJoin::getCycleSubspanGroup).distinct().forEach(cycleSubspanGroup -> gamesFactory.receiveWorkerGrouping(new CycleWorkerGrouping(cycleSubspanGroup), new TaskRequest<>(gamesFactory, new EntryToken<>(cycleSubspanGroup.getSize()))));


        return gamesFactory.build();
    }

    private static boolean matchDayOfWeek(DayOfWeek dayOfWeek, CycleSubspanJoin cycleSubspanJoin) {
        return cycleSubspanJoin.getCycleSubspan().getDayOfWeek().equals(dayOfWeek);
    }

    private ServiceProductSeries registrationFixedCycle(KnowledgeLevel knowledgeLevel, List<Integer> weekNumbers) {
        ServiceProductSeriesSchema registration = courseDatabase.getCourse(knowledgeLevel, AcademicConstants.REGISTRATION);
        CycleFactory registrationFactory = new CycleFactory(registration, cycleRegistry, timetableQuery);

        weekNumbers.forEach(integer -> {
            CycleSubspanGroup cycleSubSpanGroup = timetableQuery.getCycleSubspanJoins().stream()
                    .sorted()
                    .filter(join -> join.getCycleSubspan().getZeroIndexedWeekNumber() == integer)
                    .map(CycleSubspanJoin::getCycleSubspanGroup)
                    .filter(cycleSubspanGroup -> cycleSubspanGroup.getSize() == 1)
                    .sorted()
                    .findFirst()
                    .orElseThrow();
            registrationFactory.receiveWorkerGrouping(new CycleWorkerGrouping(cycleSubSpanGroup), new TaskRequest<>(registrationFactory, new EntryToken<>(cycleSubSpanGroup.getSize())));
        });

        return registrationFactory.build();

    }
}
