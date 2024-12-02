package com.futuredyme.Scheduling.TaskSources.Factories.Managers;

import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Entities.Metrics.BuildMetric;
import com.futuredyme.Entities.Metrics.QueueTreeNode;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesMetric;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * During an automated scheduling during, the {@link FactoryMetricManager} records the results of cost assessments,
 * to later analyse which {@link CycleSubspanGroup} were causing assignment difficulties.
 * */
public class FactoryMetricManager {

    // TODO: Could be Long id to retrieve at the end.
    @Setter
    @Getter
    private UUID workProjectSeriesId;

    // TODO: Replace the two read/write integer maps with arrays indexed by the CSGs BOM index.
    final Map<CycleSubspanGroupIndexDto, Integer> cycleSubspanGroupInfinityCountMap = new HashMap<>();
    final Map<CycleSubspanGroupIndexDto, Integer> cycleSubspanGroupFiniteCountMap = new HashMap<>();

    // TODO remove this map and move the logic into a different class
    final Map<CycleSubspanGroup, WorkProjectSeriesMetric> subspanGroupWorkProjectSeriesMetricMap = new HashMap<>();

    public FactoryMetricManager() {
        
    }

    /**
     * Called at the termination of an automated scheduling run,
     * to generate the persistence {@link WorkProjectSeriesMetric} entities,
     * to store the data logged during the run.
     * TODO: move this logic into a different class, that can re-map the indices to the CycleSubspanGroups, and instantiate the entities.
     * Given the BuildMetric, and the Long id, the WorkProjectSeries could be found from the chain: BuildMetric -> Schedule -> WorkProjectSeries
     * */
    public void linkWorkProjectSeriesMetrics(BuildMetric buildMetric) {
        Set<WorkProjectSeries> projectSeriesSet = buildMetric.getSchedule().getWorkProjectSeries();
        getWorkProjectSeries(projectSeriesSet).ifPresent(workProjectSeries -> {
        Set<CycleSubspanGroupIndexDto> cycleSubspanGroups = new HashSet<>(cycleSubspanGroupInfinityCountMap.keySet());
        cycleSubspanGroups.addAll(cycleSubspanGroupFiniteCountMap.keySet());
        cycleSubspanGroups.forEach(cycleSubspanGroup -> {
            Integer finiteCount = Optional.ofNullable(cycleSubspanGroupFiniteCountMap.get(cycleSubspanGroup)).orElse(0);
            Integer infinityCount = Optional.ofNullable(this.cycleSubspanGroupInfinityCountMap.get(cycleSubspanGroup)).orElse(0);
            buildMetric.getSchedule().getCycle().getValidCycleSubspanGroups().stream().filter(csg -> csg.getId().equals(cycleSubspanGroup.cycleSubspanGroupId())).findFirst().ifPresent(csg -> {
            subspanGroupWorkProjectSeriesMetricMap.computeIfAbsent(csg, k -> new WorkProjectSeriesMetric(workProjectSeries, csg, finiteCount, infinityCount, buildMetric));

            });
        });
        });
    }

    private @NotNull Optional<WorkProjectSeries> getWorkProjectSeries(Set<WorkProjectSeries> projectSeriesSet) {
        return projectSeriesSet.stream().filter(wps -> wps.getId().equals(workProjectSeriesId)).findFirst();
    }

    /**
     * Called at the termination of an automated scheduling run,
     * to record which (if any) {@link CycleSubspanGroup} were allocated at which {@link QueueTreeNode}.
     * */
    public Set<WorkProjectSeriesNodeLink> establishQueueTreeNodeLink(CycleSubspanGroup cycleSubspanGroup, QueueTreeNode queueTreeNode) {
        return getWorkProjectSeries(queueTreeNode.getBuildMetric().getSchedule().getWorkProjectSeries()).map(wps -> {
            return new HashSet<>(Collections.singleton(new WorkProjectSeriesNodeLink(wps, cycleSubspanGroup, queueTreeNode)));
        }).orElseGet(HashSet::new);
    }


    /**
     * This method is called in the automated scheduling run, each time a cost assessment is made and returns infinity.
     * */
    public void incrementInfinityCount(CycleSubspanGroupIndexDto cycleSubSpanGroup) {
        cycleSubspanGroupInfinityCountMap.compute(cycleSubSpanGroup, (k, oldValue) -> oldValue == null ? 1 : oldValue + 1);
    }

    /**
     * This method is called in the automated scheduling run, each time a cost assessment is made and returns a finite amount.
     * */
    public void incrementFiniteCount(CycleSubspanGroupIndexDto cycleSubSpanGroup) {
        cycleSubspanGroupFiniteCountMap.compute(cycleSubSpanGroup, (k, oldValue) -> oldValue == null ? 1 : oldValue + 1);
    }
}