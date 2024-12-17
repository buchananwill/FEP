package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryArray;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Scheduling.Cache.SchedulingContext;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.AllocationCostFunction;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.CostFunctionCreator;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.CycleSubspanGroupCostFunction;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;

import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public class CaptiveTimeCostFunction extends AllocationCostFunction {

    private final Supplier<CaptiveTimeOutliers> outliersMapSupplier;
    private CaptiveTimeOutliers captiveTimeOutliers = null;
    private final Double costCoefficient;

    public CaptiveTimeCostFunction(Supplier<CaptiveTimeOutliers> captiveTimeOutliers, Double costCoefficient) {
        this.outliersMapSupplier = captiveTimeOutliers;
        this.costCoefficient = costCoefficient;
    }

    public static class Creator implements CostFunctionCreator {
        private final Function<SchedulingContext, WorkTaskTypeConcurrencySnapshot<Party>> snapshotFunction;
        Map<ResourceFlowQueryArray, CaptiveTimeOutliers> outliersCacheMap = new HashMap<>();

        public Creator(Function<SchedulingContext, WorkTaskTypeConcurrencySnapshot<Party>> snapshotFunction) {
            this.snapshotFunction = snapshotFunction;
        }

        @Override
        public CycleSubspanGroupCostFunction createWith(SchedulingContext schedulingContext, WorkProjectSeriesFactory workProjectSeriesFactory, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
            Supplier<CaptiveTimeOutliers> outliersSupplier = () -> {
            WorkTaskTypeConcurrencySnapshot<Party> partySnapshot = snapshotFunction.apply(schedulingContext);
            Integer workTaskTypeThisRequest = workProjectSeriesFactory.getWorkTaskTypeIndex(taskRequest);
            List<CycleSubspanGroupIndexDto> cycleSubspanGroupList = partySnapshot.getAllAllocatedCycleSubspanGroups(workTaskTypeThisRequest);
            int[] outliersCacheArray = new int[(schedulingContext.getTimetableQuery().getAllCycleSubspanGroupIndexDtos().length)];
            BitSet nonZeroIndices = new BitSet();
            for (CycleSubspanGroupIndexDto cycleSubspanGroupIndexDto : cycleSubspanGroupList) {
                outliersCacheArray[cycleSubspanGroupIndexDto.getZeroIndexed()]++;
                nonZeroIndices.set(cycleSubspanGroupIndexDto.getZeroIndexed());
            }
                ResourceFlowQueryArray resourceFlowQueryArray = new ResourceFlowQueryArray(outliersCacheArray, nonZeroIndices.stream());
                CaptiveTimeOutliers captiveTimeOutliers = outliersCacheMap.computeIfAbsent(resourceFlowQueryArray, k -> CaptiveTimeOutliersFactory.create(cycleSubspanGroupList));
                return captiveTimeOutliers;

            };
            return new CaptiveTimeCostFunction(outliersSupplier, 1D);
        }
    }

    @Override
    public Double apply(CycleSubspanGroupIndexDto cycleSubspanGroup) {
        if (captiveTimeOutliers == null) {
            captiveTimeOutliers = outliersMapSupplier.get();
        }
        return (double) captiveTimeOutliers.computeCaptiveTimeDelta(cycleSubspanGroup).toMinutes() * costCoefficient;
    }
}
