package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime.CaptiveTimeCostFunction;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class CostFunctionCreatorFactory {

    private static final Map<String, CostFunctionCreator> costFunctionCreatorMap = new HashMap<>();
    public static final String DELTA_OVERLAPS = "DELTA_OVERLAPS";
    public static final String PHASE_DIFFERENCE_FROM_IDEAL = "PHASE_DIFFERENCE_FROM_IDEAL";
    public static final String PARTY_CYCLE_SUBSPAN_CONCURRENCY = "PARTY_CYCLE_SUBSPAN_CONCURRENCY";
    public static final String CAPTIVE_TIME = "CAPTIVE_TIME";
    public static final String RESOURCE_FLOW_PARTIES = "RESOURCE_FLOW_PARTIES";
    public static final String RESOURCE_FLOW_ASSETS = "RESOURCE_FLOW_ASSETS";

    public CostFunctionCreatorFactory() {
        CostFunctionCreator deltaCreator = new DeltaOverlapClassificationCostFunction.Creator<>(allocationContext -> allocationContext.getWorkProjectSeriesCache().getPartySnapshot());
        costFunctionCreatorMap.put(DELTA_OVERLAPS, deltaCreator);

        CostFunctionCreator phaseCostFunction = new PhaseCostFunction.Creator();
        costFunctionCreatorMap.put(PHASE_DIFFERENCE_FROM_IDEAL, phaseCostFunction);

        CostFunctionCreator partyCycleSubspanConcurrencyFunction = new PartyCycleSubspanConcurrencyFunction.Creator(allocationContext -> allocationContext.getWorkProjectSeriesCache().getPartySnapshot());
        costFunctionCreatorMap.put(PARTY_CYCLE_SUBSPAN_CONCURRENCY, partyCycleSubspanConcurrencyFunction);

        CostFunctionCreator captiveTimeCostFunction = new CaptiveTimeCostFunction.Creator(allocationContext -> allocationContext.getWorkProjectSeriesCache().getPartySnapshot());
        costFunctionCreatorMap.put(CAPTIVE_TIME, captiveTimeCostFunction);

        CostFunctionCreator resourceFlowCostFunction = new ResourceFlowAnalysisCostFunction.Creator(ResourceType.PARTY);
        costFunctionCreatorMap.put(RESOURCE_FLOW_PARTIES, resourceFlowCostFunction);

        CostFunctionCreator resourceFlowCostFunctionAssets = new ResourceFlowAnalysisCostFunction.Creator(ResourceType.ASSET);
        costFunctionCreatorMap.put(RESOURCE_FLOW_PARTIES, resourceFlowCostFunctionAssets);
    }

    public static List<String> getDefaultList() {
        return List.of(
                PARTY_CYCLE_SUBSPAN_CONCURRENCY,
                CAPTIVE_TIME,
                DELTA_OVERLAPS,
                PHASE_DIFFERENCE_FROM_IDEAL,
                RESOURCE_FLOW_PARTIES,
                RESOURCE_FLOW_ASSETS
        );
    }

    public List<CostFunctionCreator> create(List<String> keys) {
        return keys.stream().map(costFunctionCreatorMap::get).filter(Objects::nonNull).toList();
    }

}
