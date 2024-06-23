package com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.FactoryManagers;

import com.futuredyme.Entities.Metrics.BuildMetric;
import com.futuredyme.Entities.Metrics.QueueTreeNode;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesMetric;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Time.CycleSubspanGroup;

import java.util.*;

public class FactoryMetricManager {

    private final WorkProjectSeries workProjectSeries;

    public Map<CycleSubspanGroup, WorkProjectSeriesMetric> getSubspanGroupWorkProjectSeriesMetricMap() {
        return subspanGroupWorkProjectSeriesMetricMap;
    }

    public Map<CycleSubspanGroup, Integer> getCycleSubspanGroupInfinityCountMap() {
        return cycleSubspanGroupInfinityCountMap;
    }

    public Map<CycleSubspanGroup, Integer> getCycleSubspanGroupFiniteCountMap() {
        return cycleSubspanGroupFiniteCountMap;
    }

    final Map<CycleSubspanGroup, WorkProjectSeriesMetric> subspanGroupWorkProjectSeriesMetricMap = new HashMap<CycleSubspanGroup, WorkProjectSeriesMetric>();
    final Map<CycleSubspanGroup, Integer> cycleSubspanGroupInfinityCountMap = new HashMap<CycleSubspanGroup, Integer>();
    final Map<CycleSubspanGroup, Integer> cycleSubspanGroupFiniteCountMap = new HashMap<CycleSubspanGroup, Integer>();

    public FactoryMetricManager(WorkProjectSeries workProjectSeries) {
        this.workProjectSeries = workProjectSeries;
    }

    public void linkWorkProjectSeriesMetrics(BuildMetric buildMetric) {
        Set<CycleSubspanGroup> cycleSubspanGroups = new HashSet<>(cycleSubspanGroupInfinityCountMap.keySet());
        cycleSubspanGroups.addAll(cycleSubspanGroupFiniteCountMap.keySet());
        cycleSubspanGroups.forEach(cycleSubspanGroup -> {
            Integer finiteCount = Optional.ofNullable(cycleSubspanGroupFiniteCountMap.get(cycleSubspanGroup)).orElse(0);
            Integer infinityCount = Optional.ofNullable(this.cycleSubspanGroupInfinityCountMap.get(cycleSubspanGroup)).orElse(0);
            subspanGroupWorkProjectSeriesMetricMap.computeIfAbsent(cycleSubspanGroup, k -> new WorkProjectSeriesMetric(workProjectSeries, cycleSubspanGroup, finiteCount, infinityCount, buildMetric));
        });
    }

    public Set<WorkProjectSeriesNodeLink> establishQueueTreeNodeLink(CycleSubspanGroup cycleSubspanGroup, QueueTreeNode queueTreeNode) {
        return new HashSet<>(Collections.singleton(new WorkProjectSeriesNodeLink(this.workProjectSeries, cycleSubspanGroup, queueTreeNode)));
    }



    public void incrementInfinityCount(CycleSubspanGroup cycleSubSpanGroup) {
        cycleSubspanGroupInfinityCountMap.compute(cycleSubSpanGroup, (k, oldValue) -> oldValue == null ? 1 : oldValue + 1);
    }

    public void incrementFiniteCount(CycleSubspanGroup cycleSubSpanGroup) {
        cycleSubspanGroupFiniteCountMap.compute(cycleSubSpanGroup, (k, oldValue) -> oldValue == null ? 1 : oldValue + 1);
    }
}