package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime.CaptiveTimeCostFunction;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class CostFunctionCreatorFactory {

    private static final Map<String, CostFunctionCreator> costFunctionCreatorMap = new HashMap<>();
    public static final String DELTA_CREATOR = "DELTA_CREATOR";
    public static final String PHASE_COST_FUNCTION = "PHASE_COST_FUNCTION";
    public static final String PARTY_ABSOLUTE_CONCURRENCY_FUNCTION = "PARTY_ABSOLUTE_CONCURRENCY_FUNCTION";
    public static final String ASSET_ABSOLUTE_CONCURRENCY_FUNCTION = "ASSET_ABSOLUTE_CONCURRENCY_FUNCTION";
    public static final String PARTY_CYCLE_SUBSPAN_CONCURRENCY_FUNCTION = "PARTY_CYCLE_SUBSPAN_CONCURRENCY_FUNCTION";
    public static final String CAPTIVE_TIME_COST_FUNCTION = "CAPTIVE_TIME_COST_FUNCTION";

    public CostFunctionCreatorFactory() {
        CostFunctionCreator deltaCreator = new DeltaOverlapClassificationCostFunction.Creator<>(allocationContext -> allocationContext.getWorkProjectSeriesCache().getPartySnapshot());
        costFunctionCreatorMap.put(DELTA_CREATOR, deltaCreator);

        CostFunctionCreator phaseCostFunction = new PhaseCostFunction.Creator();
        costFunctionCreatorMap.put(PHASE_COST_FUNCTION, phaseCostFunction);

        CostFunctionCreator partyAbsoluteConcurrencyCostFunction = new AbsoluteConcurrencyCostFunction.Creator<>(allocationContext -> allocationContext.getWorkProjectSeriesCache().getPartySnapshot());
        costFunctionCreatorMap.put(PARTY_ABSOLUTE_CONCURRENCY_FUNCTION, partyAbsoluteConcurrencyCostFunction);

        CostFunctionCreator assetAbsoluteConcurrencyCostFunction = new AbsoluteConcurrencyCostFunction.Creator<>(allocationContext -> allocationContext.getWorkProjectSeriesCache().getAssetSnapshot());
        costFunctionCreatorMap.put(ASSET_ABSOLUTE_CONCURRENCY_FUNCTION, assetAbsoluteConcurrencyCostFunction);

        CostFunctionCreator partyCycleSubspanConcurrencyFunction = new PartyCycleSubspanConcurrencyFunction.Creator(allocationContext -> allocationContext.getWorkProjectSeriesCache().getPartySnapshot());
        costFunctionCreatorMap.put(PARTY_CYCLE_SUBSPAN_CONCURRENCY_FUNCTION, partyCycleSubspanConcurrencyFunction);

        CostFunctionCreator captiveTimeCostFunction = new CaptiveTimeCostFunction.Creator(allocationContext -> allocationContext.getWorkProjectSeriesCache().getPartySnapshot());
        costFunctionCreatorMap.put(CAPTIVE_TIME_COST_FUNCTION, captiveTimeCostFunction);
    }

    public static List<String> getDefaultList() {
        return List.of(
                ASSET_ABSOLUTE_CONCURRENCY_FUNCTION,
                PARTY_ABSOLUTE_CONCURRENCY_FUNCTION,
                PARTY_CYCLE_SUBSPAN_CONCURRENCY_FUNCTION,
                CAPTIVE_TIME_COST_FUNCTION,
                DELTA_CREATOR,
                PHASE_COST_FUNCTION
        );
    }

    public List<CostFunctionCreator> create(List<String> keys) {
        return keys.stream().map(costFunctionCreatorMap::get).filter(Objects::nonNull).toList();
    }

}
