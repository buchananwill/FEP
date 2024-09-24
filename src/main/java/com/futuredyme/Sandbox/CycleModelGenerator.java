package com.futuredyme.Sandbox;

import com.futuredyme.Dto.Generic.Primary.BreakDto;
import com.futuredyme.Dto.Generic.Primary.CycleInitDto;
import com.futuredyme.Dto.Generic.Tertiary.TimeSpanDto;
import com.futuredyme.Entities.Time.*;
import com.futuredyme.ServiceLayers.Repositories.CycleRepository;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanGroupRepository;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanGroupService;
import com.futuredyme.ServiceLayers.V2.Services.Time.TimeSpanService;
import org.jetbrains.annotations.NotNull;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class CycleModelGenerator {

    private final Cycle cycle;
    private final CycleRepository cycleRepository;
    private final TimeSpanService timeSpanService;
    private final CycleSubspanGroupRepository cycleSubspanGroupService;
    private final CycleSubspanRepository cycleSubspanRepository;

    public CycleModelGenerator(CycleInitDto initDto, CycleRepository cycleRepository, TimeSpanService timeSpanService, CycleSubspanGroupRepository cycleSubspanGroupService, CycleSubspanRepository subspanRepository) {
        cycle = initCycle(initDto.durationInWeeks(), initDto.startDay());
        this.cycleRepository = cycleRepository;
        this.timeSpanService = timeSpanService;
        this.cycleSubspanGroupService = cycleSubspanGroupService;
        cycleSubspanRepository = subspanRepository;
        generateCycleSubspans(initDto);
        cycleRepository.saveAndFlush(cycle);
        addCycleSubspanGroupSizes(initDto.groupSizes(), initDto.breaks());
    }

    private @NotNull Cycle initCycle(Integer cycleLengthInWeeks, DayOfWeek cycleStartDay) {
        final Cycle cycle;
        cycle = new Cycle(cycleLengthInWeeks);
        cycle.setCycleStartDay(cycleStartDay);
        return cycle;
    }

    private void generateCycleSubspans(CycleInitDto initDto) {
        Map<LocalTime, TimeSpan> startTimeToTimeSpanMap = new HashMap<>();
        Map<Integer, LocalTime> exceptionsStart = Optional.ofNullable(initDto.startOfDay().exceptions()).orElseGet(HashMap::new);
        Map<Integer, LocalTime> exceptionsEnd = Optional.ofNullable(initDto.endOfDay().exceptions()).orElseGet(HashMap::new);
        List<Integer> omittedDays = initDto.omitDays();
        for (int i = 0; i < initDto.durationInWeeks() * 7; i++) {
            if (omittedDays.contains(i)) continue;
            LocalTime startDivision = exceptionsStart.getOrDefault(i, initDto.startOfDay().defaultTime());
            LocalTime endOfDayTime = exceptionsEnd.getOrDefault(i, initDto.endOfDay().defaultTime());
            LocalTime endDivision = startDivision.plusMinutes(initDto.cycleSubspanDuration());
            int periodNum = 0;
            while (startDivision.isBefore(endOfDayTime)) {
                int finalPeriodNum = periodNum;
                periodNum++;
                LocalTime finalStartDivision = startDivision;
                LocalTime finalEndDivision = endDivision;
                TimeSpan timeSpan = startTimeToTimeSpanMap.computeIfAbsent(startDivision, k -> getOrCreateTimeSpan(finalStartDivision, finalEndDivision));
                cycle.createCycleSubspan(timeSpan, i, String.format("Period %s.%s", i, finalPeriodNum));
                startDivision = LocalTime.of(endDivision.getHour(), endDivision.getMinute());
                endDivision = endDivision.plusMinutes(initDto.cycleSubspanDuration());
            }

        }


    }

    private TimeSpan getOrCreateTimeSpan(LocalTime finalStartDivision, LocalTime finalEndDivision) {
        return timeSpanService.getOrCreateEntity(new TimeSpanDto(
                null,
                null,
                finalStartDivision,
                null,
                finalEndDivision,
                null
        ));
    }

    public Cycle getCycle() {
        return cycle;
    }


    public void addCycleSubspanGroupSizes(List<Integer> integers, Map<Integer, List<BreakDto>> breaks) {
        Function<List<CycleSubspan>, Boolean> continuousGroupCalculator = CycleModelGenerator.getContinuousLessonCalculator(this.cycle, new HashSet<>());
        ArrayList<CycleSubspan> cycleSubspans = new ArrayList<>(cycle.getCycleSubSpans());

        Predicate<CycleSubspan> potentialGroupPredicate = (cycleSubspan) -> {
            List<BreakDto> breakDtos = breaks.get(cycleSubspan.getZeroIndexedCycleDay());
            if (breakDtos == null) return true;
            return breakDtos.stream().noneMatch(breakDto -> cycleSubspan.overlapsWith(breakDto.startTime(), breakDto.endTime(), cycleSubspan.getZeroIndexedCycleDay()));
        };

        List<CycleSubspan> filteredList = cycleSubspans.stream().filter(potentialGroupPredicate).toList();

        Set<CycleSubspanGroup> validCycleSubspanGroups = integers.stream()
                .flatMap(size -> IntStream.range(0, filteredList.size() - size + 1)
                        .mapToObj(i -> new ArrayList<>(filteredList.subList(i, i + size)))
                        .filter(continuousGroupCalculator::apply)
                        .map(list -> CycleSubspanGroup.createCycleSubspanGroup(list.stream().map(CycleSubspan::getId).toList(), cycleSubspanGroupService, cycleSubspanRepository)))
                .collect(Collectors.toSet());

    }

    public static Function<List<CycleSubspan>, Boolean> getContinuousLessonCalculator(Cycle cycle, Set<LocalTime> exceptionExclusions){
        BiFunction<CycleSubspan, CycleSubspan, Duration> shortestDurationCalculator = getShortestDurationCalculator(cycle);
        return (cycleTimeSpanList -> {
            Duration epsilon = Duration.ofSeconds(1);
            Collections.sort(cycleTimeSpanList);
            for (int period = 0; period < cycleTimeSpanList.size() - 1; period++) {
                CycleSubspan period1 = cycleTimeSpanList.get(period);
                CycleSubspan period2 = cycleTimeSpanList.get(period + 1);
                if (!(period1.getZeroIndexedCycleDay().equals(period2.getZeroIndexedCycleDay())) ||
                        (epsilon.minus(shortestDurationCalculator.apply(period1, period2)).isNegative()
                        )
                ) return false;
                if (cycleTimeSpanList.size()>1) {
                    if (exceptionExclusions.contains(period1.getStartTime())) return false;
                }
            }
            return true;
        });
    }

    private static BiFunction<CycleSubspan, CycleSubspan, Duration> getShortestDurationCalculator(Cycle cycle){
        return ((cycleTimeSpan1, cycleTimeSpan2) -> {
            if (cycleTimeSpan1.equals(cycleTimeSpan2)) return Duration.ofSeconds(cycle.getCycleLengthInSeconds()-cycleTimeSpan1.getDuration().toSeconds());

            CycleSubspan firstPeriod = cycleTimeSpan1.compareTo(cycleTimeSpan2) < 0 ? cycleTimeSpan1 : cycleTimeSpan2;
            CycleSubspan secondPeriod = firstPeriod == cycleTimeSpan1 ? cycleTimeSpan2 : cycleTimeSpan1;

            Duration durationForwards = Duration.between(firstPeriod.getEndTime(), secondPeriod.getStartTime());
            Duration durationBackwards = Duration.between(secondPeriod.getEndTime(), firstPeriod.getStartTime());

            int daysDifference = secondPeriod.getZeroIndexedCycleDay() - firstPeriod.getZeroIndexedCycleDay();
            int weekDifference = secondPeriod.getZeroIndexedWeekNumber() - firstPeriod.getZeroIndexedWeekNumber();
            int totalDaysForwards = daysDifference + weekDifference * 7;
            int totalDaysWrapped = cycle.getCycleLengthInDays() - totalDaysForwards;

            Duration totalTimeForwards = Duration.ofSeconds(durationForwards.toSeconds()).plusDays(totalDaysForwards);
            Duration totalTimeBackwards = Duration.ofSeconds(durationBackwards.toSeconds()).plusDays(totalDaysWrapped);

            return totalTimeForwards.compareTo(totalTimeBackwards) < 0 ? totalTimeForwards : totalTimeBackwards;
        });
    }
}
