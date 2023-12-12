package com.futuredyme.ServiceLayers.AcademicScheduling.DTO;

import java.util.List;

public class LessonCycleMetricDTO {
    // ID of this specific Metric
    private final Integer id;

    // Is UUID of ServiceProductCycle
    private final String lessonCycleId;

    // CycleSubspans
    private final List<Integer> periodIdList;

    private final Integer infinityCostCount;

    private final Integer finiteCostCount;

    public LessonCycleMetricDTO(Integer id, String lessonCycleId, List<Integer> periodIdList, Integer infinityCostCount, Integer finiteCostCount) {
        this.id = id;
        this.lessonCycleId = lessonCycleId;
        this.periodIdList = periodIdList;
        this.infinityCostCount = infinityCostCount;
        this.finiteCostCount = finiteCostCount;
    }
}
