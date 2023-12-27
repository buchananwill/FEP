package com.futuredyme.ServiceLayers.AcademicScheduling.DTO;

import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.ServiceProductCycleMetric;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspan;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspanGroup;

import java.util.List;
import java.util.Map;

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

    public static LessonCycleMetricDTO extract(ServiceProductCycleMetric serviceProductCycleMetric) {
        return new LessonCycleMetricDTO(
                serviceProductCycleMetric.getId(),
                serviceProductCycleMetric.getServiceProductCycle().getId().toString(),
                serviceProductCycleMetric.getCycleSubspanGroup().getCycleSubspansList().stream().map(CycleSubspan::getId).toList(),
                serviceProductCycleMetric.getInfinityCostCount(),
                serviceProductCycleMetric.getFiniteCostCount()
        );
    }

    public static class Convertor {
        private final Map<CycleSubspanGroup, List<CycleSubspan>> cycleSubspanGroupListMap;


        public Convertor(Map<CycleSubspanGroup, List<CycleSubspan>> cycleSubspanGroupListMap) {
            this.cycleSubspanGroupListMap = cycleSubspanGroupListMap;
        }

        public LessonCycleMetricDTO convert(ServiceProductCycleMetric serviceProductCycleMetric) {
            CycleSubspanGroup cycleSubspanGroup = serviceProductCycleMetric.getCycleSubspanGroup();
            List<Integer> cycleSubspanIdList = cycleSubspanGroupListMap.get(cycleSubspanGroup).stream().map(CycleSubspan::getId).toList();
            return new LessonCycleMetricDTO(
                    serviceProductCycleMetric.getId(),
                    serviceProductCycleMetric.getServiceProductCycle().getId().toString(),
                    cycleSubspanIdList,
                    serviceProductCycleMetric.getInfinityCostCount(),
                    serviceProductCycleMetric.getFiniteCostCount()
            );
        }
    }

    @Override
    public String toString() {
        return "LessonCycleMetricDTO{" +
                "id=" + id +
                ", lessonCycleId='" + lessonCycleId + '\'' +
                ", periodIdList=" + periodIdList +
                ", infinityCostCount=" + infinityCostCount +
                ", finiteCostCount=" + finiteCostCount +
                '}';
    }
}
