package com.futuredyme.ServiceLayers.AcademicScheduling.DTO;

import java.util.List;

public class LessonCycleMetricSummaryDTO {

    // ServiceProductCycle.id
    private final String id;

    private final List<LessonCycleMetricDTO> lessonCycleMetrics;

    // ServiceProductCycleSchema.name
    private final String lessonCycleSummary;

    public LessonCycleMetricSummaryDTO(String id, List<LessonCycleMetricDTO> lessonCycleMetrics, String lessonCycleSummary) {
        this.id = id;
        this.lessonCycleMetrics = lessonCycleMetrics;
        this.lessonCycleSummary = lessonCycleSummary;
    }
}
