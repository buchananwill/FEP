package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import org.javatozod.GenerateZodSchema;

import java.util.List;

@GenerateZodSchema
public class LessonCycleMetricSummaryDTO {

    // ServiceProductCycle.getId
    private final String id;

    private final List<LessonCycleMetricDTO> lessonCycleMetrics;

    // ServiceProductCycleSchema.name
    private final String lessonCycleSummary;

    public LessonCycleMetricSummaryDTO(String id, List<LessonCycleMetricDTO> lessonCycleMetrics, String lessonCycleSummary) {
        this.id = id;
        this.lessonCycleMetrics = lessonCycleMetrics;
        this.lessonCycleSummary = lessonCycleSummary;
    }

    public String getId() {
        return id;
    }

    public List<LessonCycleMetricDTO> getLessonCycleMetrics() {
        return lessonCycleMetrics;
    }

    public String getLessonCycleSummary() {
        return lessonCycleSummary;
    }

    @Override
    public String toString() {
        return "LessonCycleMetricSummaryDTO{" +
                "getId='" + id + '\'' +
                ", lessonCycleMetrics=" + lessonCycleMetrics +
                ", lessonCycleSummary='" + lessonCycleSummary + '\'' +
                '}';
    }
}
