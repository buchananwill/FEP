package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.JGraphT.Graphs.ClassificationGraph;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.jetbrains.annotations.NotNull;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

public class WorkTaskTypeGraphBasedCache implements SchedulingWorkProjectSeriesCache {

    private static final Logger logger = LoggerFactory.getLogger(WorkTaskTypeGraphBasedCache.class);

    private final BandwidthClassificationGraphManager<Party> partyGraphManager;
    private final BandwidthClassificationGraphManager<Asset> assetGraphManager;
    private final Map<CycleSubspan, Map<WorkTaskType, Integer>> allAllocationsMap = new HashMap<>();

    public WorkTaskTypeGraphBasedCache(
            ClassificationGraph<WorkTaskType, Party, Set<ResourceRequirementItem>, DefaultWeightedEdge> workTaskTypeClassificationGraph,
            ClassificationGraph<WorkTaskType, Asset, Set<ResourceRequirementItem>, DefaultWeightedEdge> assetSuitabilityBandwidthGraph,
            BiFunction<Asset, Set<ResourceRequirementItem>, Integer> assetCapacityFunction,
            BiFunction<Party, Set<ResourceRequirementItem>, Integer> partyCapacityFunction) {
        partyGraphManager = new BandwidthClassificationGraphManager<>(workTaskTypeClassificationGraph, partyCapacityFunction);
        assetGraphManager = new BandwidthClassificationGraphManager<>(assetSuitabilityBandwidthGraph, assetCapacityFunction);

    }

    private void propagateToManagers(Consumer<BandwidthClassificationGraphManager<?>> consumer) {
        consumer.accept(partyGraphManager);
        consumer.accept(assetGraphManager);
    }

    @Override
    public void addEntry(@NotNull WorkProjectSeries workProjectSeries) {
        propagateToManagers(manager -> manager.addEntry(workProjectSeries));
    }



    @Override
    public void removeCycleSubspanGroupFromSeries(CycleSubspanGroup cycleSubSpanGroup, WorkProjectSeries workProjectSeries) {
        boolean stateChange = workProjectSeries.removeWorkTaskSeries(cycleSubSpanGroup);
        if (stateChange) {
            propagateToManagers(manager -> manager.removeSeriesClassificationFromCache(workProjectSeries));
            updateAllCache(cycleSubSpanGroup, (workTaskTypeIntegerMap, integerIntegerFunction) -> {
                integerIntegerFunction.apply(workTaskTypeIntegerMap.computeIfAbsent(workProjectSeries.getWorkTaskType(), k -> 0));
            }, integer -> integer - 1);
        } else {
            logger.warn("No removal, so no propagation.");
        }
    }

    private void updateAllCache(CycleSubspanGroup cycleSubSpanGroup, BiConsumer<Map<WorkTaskType, Integer>, Function<Integer, Integer>> mapMapper, Function<Integer, Integer> countMapper) {
        cycleSubSpanGroup.getCycleSubSpans().forEach(cs -> mapMapper.accept(allAllocationsMap.computeIfAbsent(cs, k -> new HashMap<>()), countMapper));
    }

    @Override
    public boolean addCycleSubspanGroupToSeries(CycleSubspanGroup cycleSubSpanGroup, WorkProjectSeries workProjectSeries) {
        boolean stateChange = workProjectSeries.addWorkTaskSeries(cycleSubSpanGroup);
        if (stateChange) {
            propagateToManagers(manager -> manager.addCycleSubspanGroupToSeries(workProjectSeries));
            updateAllCache(cycleSubSpanGroup, (workTaskTypeIntegerMap, integerIntegerFunction) -> {
                integerIntegerFunction.apply(workTaskTypeIntegerMap.computeIfAbsent(workProjectSeries.getWorkTaskType(), k -> 0));
            }, integer -> integer + 1);
        } else {
            logger.info("No addition, so no propagation.");
        }
        return stateChange;
    }

    @Override
    public Set<WorkProjectSeries> getWorkProjectSeriesSet() {
        return partyGraphManager.getWorkProjectSeriesSet();
    }

    @Override
    public WorkTaskTypeConcurrencySnapshot<Party> getPartySnapshot() {
        return partyGraphManager.getCurrentSnapshot();
    }

    @Override
    public WorkTaskTypeConcurrencySnapshot<Asset> getAssetSnapshot() {
        return assetGraphManager.getCurrentSnapshot();
    }


    @Override
    public Set<Classification<WorkTaskType, Party, Set<ResourceRequirementItem>>> getAllPartyClassifications() {
        return partyGraphManager.getWorkTaskTypeClassificationGraph().getAllTypeAReferences();
    }

    @Override
    public Map<WorkTaskType, Integer> getCurrentWorkTaskLoad(CycleSubspanGroup cycleSubspanGroup) {
        return cycleSubspanGroup.getCycleSubSpans().stream().map(allAllocationsMap::get).filter(Objects::nonNull)
                .map(Map::entrySet)
                .flatMap(Set::stream)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        Math::max
                ));
    }
}
