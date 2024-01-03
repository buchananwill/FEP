package com.futuredyme.Sandbox;

import com.futuredyme.GenericData.Scheduling.Models.Cycle;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspan;
import com.futuredyme.GenericData.Scheduling.Models.TimeSpan;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class CycleModelGenerator {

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

   private final List<TimeSpan> timeSpanList = new ArrayList<>();

    private final Cycle cycle;

    private CycleModelGenerator(LocalTime cycleDayStartTime, LocalTime cycleDayEndTime, Integer timespanLengthInMinutes, Integer cycleLengthInDays, DayOfWeek cycleStartDay) {
        cycle = new Cycle(cycleLengthInDays);
        cycle.setCycleStartDay(cycleStartDay);
        generateTimeSpans(cycleDayStartTime, cycleDayEndTime, timespanLengthInMinutes);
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
}
