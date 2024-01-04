package com.futuredyme.Sandbox;

import com.futuredyme.GenericData.Scheduling.Models.Cycle;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspan;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.Scheduling.Models.TimeSpan;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class CycleModelGenerator {

   private final List<TimeSpan> timeSpanList = new ArrayList<>();
    private final Cycle cycle;

    public CycleModelGenerator(LocalTime cycleDayStartTime, LocalTime cycleDayEndTime, Integer timespanLengthInMinutes, Integer cycleLengthInDays, DayOfWeek cycleStartDay) {
        cycle = new Cycle(cycleLengthInDays);
        cycle.setCycleStartDay(cycleStartDay);
        generateTimeSpans(cycleDayStartTime, cycleDayEndTime, timespanLengthInMinutes);
    }

    public static void main(String[] args) {
        LocalTime startTime = LocalTime.of(7,0);
        LocalTime endTime = LocalTime.of(19,0);
        CycleModelGenerator cycleModelGenerator = new CycleModelGenerator(startTime, endTime, 15, 7, DayOfWeek.MONDAY);
        for (int i = 0; i < 5; i++) {
            cycleModelGenerator.addDay(i, startTime, endTime);
        }
        Cycle generatedCycle = cycleModelGenerator.getCycle();
        generatedCycle.getCycleSubSpans().forEach(System.out::println);
    }

    public static Function<List<CycleSubspan>, Boolean> getContinuousLessonCalculator(Cycle cycle){
        BiFunction<CycleSubspan, CycleSubspan, Duration> shortestDurationCalculator = getShortestDurationCalculator(cycle);
        return (cycleTimeSpanList -> {
            Duration epsilon = Duration.ofSeconds(1);
            Collections.sort(cycleTimeSpanList);
            for (int period = 0; period < cycleTimeSpanList.size() - 1; period++) {
                CycleSubspan period1 = cycleTimeSpanList.get(period);
                CycleSubspan period2 = cycleTimeSpanList.get(period + 1);
                if ((period1.getZeroIndexedCycleDay() != period2.getZeroIndexedCycleDay()) ||
                        (epsilon.minus(shortestDurationCalculator.apply(period1, period2)).isNegative()
                        )
                ) return false;
                if (cycleTimeSpanList.size()>1) {
                    if (period1.getStartTime().equals(LocalTime.of(9, 40))) return false;
                    if (period1.getStartTime().equals(LocalTime.of(10, 25))) return false;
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

    private void generateTimeSpans(LocalTime cycleDayStartTime, LocalTime cycleDayEndTime, Integer timespanLengthInMinutes) {
        LocalTime startDivision = cycleDayStartTime;
        LocalTime endDivision = cycleDayStartTime.plusMinutes(timespanLengthInMinutes);
        while (startDivision.isBefore(cycleDayEndTime)) {
            timeSpanList.add(new TimeSpan(startDivision, endDivision));
            startDivision = LocalTime.of(endDivision.getHour(), endDivision.getMinute());
            endDivision = endDivision.plusMinutes(timespanLengthInMinutes);
        }
    }

    public Cycle getCycle() {
        return cycle;
    }

    public void addDay(int dayNumber, LocalTime dayStartTime, LocalTime dayEndTime) {
        for (TimeSpan timeSpan : timeSpanList) {
            LocalTime startTime = timeSpan.getStartTime();
            LocalTime endTime = timeSpan.getEndTime();
            boolean startWithinBounds = startTime.equals(dayStartTime) || startTime.isAfter(dayStartTime);
            boolean endWithinBounds = endTime.equals(dayEndTime) || endTime.isBefore(dayEndTime);
            if (startWithinBounds && endWithinBounds) {
                DayOfWeek dayOfWeek = cycle.getCycleDayZero().plus(dayNumber);
                String description = dayOfWeek + ": " + startTime + "-" + endTime;
                CycleSubspan cycleSubspan = new CycleSubspan(timeSpan, dayNumber, description, this.cycle);
                this.cycle.addCycleSubspan(cycleSubspan);
            }
        }
    }

    public void addCycleSubspanGroupSizes(List<Integer> integers) {
        Function<List<CycleSubspan>, Boolean> continuousGroupCalculator = CycleModelGenerator.getContinuousLessonCalculator(this.cycle);


        Set<CycleSubspanGroup> validCycleSubspanGroups = integers.stream()
                .flatMap(size -> IntStream.range(0, cycle.getCycleSubSpans().size() - size + 1)
                        .mapToObj(i -> cycle.getCycleSubSpans().subList(i, i + size))
                        .filter(continuousGroupCalculator::apply)
                        .map(CycleSubspanGroup::new))
                .collect(Collectors.toSet());

    }
}
