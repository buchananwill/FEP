package com.futuredyme.REST.AcademicScheduling.DTO;

import java.time.DayOfWeek;
import java.time.LocalTime;

public class CycleSubSpanDTO {
    private final Long cycleSubSpanId;
    private LocalTime startTime;
    private LocalTime endTime;
    private String dayOfWeek;
    private String dayOfCycle;
    private String cycleLengthInDays;
    private String cycleId;
    public CycleSubSpanDTO(Long cycleSubSpanId) {
        this.cycleSubSpanId = cycleSubSpanId;
    }

    public Long getCycleSubSpanId() {
        return cycleSubSpanId;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public CycleSubSpanDTO setStartTime(LocalTime startTime) {
        this.startTime = startTime;
        return this;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public CycleSubSpanDTO setEndTime(LocalTime endTime) {
        this.endTime = endTime;
        return this;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public CycleSubSpanDTO setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
        return this;
    }

    public String getDayOfCycle() {
        return dayOfCycle;

    }

    public CycleSubSpanDTO setDayOfCycle(String dayOfCycle) {
        this.dayOfCycle = dayOfCycle;
        return this;
    }

    public String getCycleLengthInDays() {
        return cycleLengthInDays;
    }

    public CycleSubSpanDTO setCycleLengthInDays(String cycleLengthInDays) {
        this.cycleLengthInDays = cycleLengthInDays;
        return this;
    }

    public String getCycleId() {
        return cycleId;

    }

    public CycleSubSpanDTO setCycleId(String cycleId) {
        this.cycleId = cycleId;
        return this;
    }
}
