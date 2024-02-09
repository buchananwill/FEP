package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import org.javatozod.GenerateZodSchema;

import java.time.LocalTime;

@GenerateZodSchema
public class PeriodDTO {

    private final Integer periodId;
    private String description;
    private LocalTime startTime;
    private LocalTime endTime;
    private String dayOfWeek;
    private Integer dayOfCycle;
    private Integer cycleLengthInDays;
    private String cycleId;
    public PeriodDTO(Integer periodId) {
        this.periodId = periodId;
    }

    public String getDescription() {
        return description;
    }

    public PeriodDTO setDescription(String description) {
        this.description = description;
        return this;
    }

    public Integer getPeriodId() {
        return periodId;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public PeriodDTO setStartTime(LocalTime startTime) {
        this.startTime = startTime;
        return this;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public PeriodDTO setEndTime(LocalTime endTime) {
        this.endTime = endTime;
        return this;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public PeriodDTO setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
        return this;
    }

    public Integer getDayOfCycle() {
        return dayOfCycle;

    }

    public PeriodDTO setDayOfCycle(Integer dayOfCycle) {
        this.dayOfCycle = dayOfCycle;
        return this;
    }

    public Integer getCycleLengthInDays() {
        return cycleLengthInDays;
    }

    public PeriodDTO setCycleLengthInDays(Integer cycleLengthInDays) {
        this.cycleLengthInDays = cycleLengthInDays;
        return this;
    }

    public String getCycleId() {
        return cycleId;

    }

    public PeriodDTO setCycleId(String cycleId) {
        this.cycleId = cycleId;
        return this;
    }
}
