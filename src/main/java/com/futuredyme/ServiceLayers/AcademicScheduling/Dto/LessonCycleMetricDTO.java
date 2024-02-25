package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.WorkProjectSeriesMetric;
import com.futuredyme.Data.Generic.Time.CycleSubspan;
import com.futuredyme.Data.Generic.Time.CycleSubspanGroup;
import org.javatozod.GenerateZodSchema;

import java.util.List;
import java.util.Map;

@GenerateZodSchema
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

    public Integer getId() {
        return id;
    }

    public String getLessonCycleId() {
        return lessonCycleId;
    }

    public List<Integer> getPeriodIdList() {
        return periodIdList;
    }

    public Integer getInfinityCostCount() {
        return infinityCostCount;
    }

    public Integer getFiniteCostCount() {
        return finiteCostCount;
    }

    public static LessonCycleMetricDTO extract(WorkProjectSeriesMetric serviceProductSeriesMetric) {
        return new LessonCycleMetricDTO(
                serviceProductSeriesMetric.getId(),
                serviceProductSeriesMetric.getServiceProductCycle().getId().toString(),
                serviceProductSeriesMetric.getCycleSubspanGroup().getCycleSubspansList().stream().map(CycleSubspan::getId).toList(),
                serviceProductSeriesMetric.getInfinityCostCount(),
                serviceProductSeriesMetric.getFiniteCostCount()
        );
    }

    public static class Convertor {
        private final Map<CycleSubspanGroup, List<CycleSubspan>> cycleSubspanGroupListMap;


        public Convertor(Map<CycleSubspanGroup, List<CycleSubspan>> cycleSubspanGroupListMap) {
            this.cycleSubspanGroupListMap = cycleSubspanGroupListMap;
        }

        public LessonCycleMetricDTO convert(WorkProjectSeriesMetric serviceProductSeriesMetric) {
            CycleSubspanGroup cycleSubspanGroup = serviceProductSeriesMetric.getCycleSubspanGroup();
            List<Integer> cycleSubspanIdList = cycleSubspanGroupListMap.get(cycleSubspanGroup).stream().map(CycleSubspan::getId).toList();
            return new LessonCycleMetricDTO(
                    serviceProductSeriesMetric.getId(),
                    serviceProductSeriesMetric.getServiceProductCycle().getId().toString(),
                    cycleSubspanIdList,
                    serviceProductSeriesMetric.getInfinityCostCount(),
                    serviceProductSeriesMetric.getFiniteCostCount()
            );
        }
    }

    @Override
    public String toString() {
        return "LessonCycleMetricDTO{" +
                "getId=" + id +
                ", lessonCycleId='" + lessonCycleId + '\'' +
                ", periodIdList=" + periodIdList +
                ", infinityCostCount=" + infinityCostCount +
                ", finiteCostCount=" + finiteCostCount +
                '}';
    }
}
