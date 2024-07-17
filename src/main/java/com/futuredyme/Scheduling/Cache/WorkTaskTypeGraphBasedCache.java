package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.JGraphT.Graphs.ClassificationGraph;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.jetbrains.annotations.NotNull;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;

public class WorkTaskTypeGraphBasedCache implements SchedulingWorkProjectSeriesCache {

    private final BandwidthClassificationGraphManager<Party> partyGraphManager;
    private final BandwidthClassificationGraphManager<Asset> assetGraphManager;

    public WorkTaskTypeGraphBasedCache(
            ClassificationGraph<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> workTaskTypeClassificationGraph,
            ClassificationGraph<WorkTaskType, Asset, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> assetSuitabilityBandwidthGraph,
            BiFunction<Asset, Set<WorkTaskTypeResourceRequirement>, Integer> assetCapacityFunction,
            BiFunction<Party, Set<WorkTaskTypeResourceRequirement>, Integer> partyCapacityFunction) {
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
        }
    }

    @Override
    public boolean addCycleSubspanGroupToSeries(CycleSubspanGroup cycleSubSpanGroup, WorkProjectSeries workProjectSeries) {
        boolean stateChange = workProjectSeries.addTaskSeries(cycleSubSpanGroup);
        if (stateChange) {
            propagateToManagers(manager -> manager.addCycleSubspanGroupToSeries(workProjectSeries));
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
    public Set<Classification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>> getAllPartyClassifications() {
        return partyGraphManager.getWorkTaskTypeClassificationGraph().getAllTypeAReferences();
    }
}
