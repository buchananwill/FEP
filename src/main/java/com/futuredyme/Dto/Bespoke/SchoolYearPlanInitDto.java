package com.futuredyme.Dto.Bespoke;

import org.javatozod.GenerateZodSchema;

import java.util.Map;

@GenerateZodSchema
public class SchoolYearPlanInitDto {

    private final Map<Integer, Map<String,LessonAllocationInit >> yearLessonAllocationPlans;

    private final Integer periodsInReferenceCycle;

    private final Long targetCycleId;

    public Map<Integer, Map<String, LessonAllocationInit>> getYearLessonAllocationPlans() {
        return yearLessonAllocationPlans;
    }

    public Integer getPeriodsInReferenceCycle() {
        return periodsInReferenceCycle;
    }

    public Long getTargetCycleId() {
        return targetCycleId;
    }

    public SchoolYearPlanInitDto(Map<Integer, Map<String, LessonAllocationInit>> yearLessonAllocationPlans, Integer periodsInReferenceCycle, Long targetCycleId) {
        this.yearLessonAllocationPlans = yearLessonAllocationPlans;
        this.periodsInReferenceCycle = periodsInReferenceCycle;
        this.targetCycleId = targetCycleId;
    }
}
