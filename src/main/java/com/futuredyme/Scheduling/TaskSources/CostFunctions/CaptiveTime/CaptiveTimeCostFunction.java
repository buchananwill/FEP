package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.EntityViews.time.CycleSubspanGroupViewDto;
import com.futuredyme.Scheduling.Cache.AllocationContext;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.AllocationCostFunction;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.CostFunctionCreator;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.CycleSubspanGroupCostFunction;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;

import java.util.List;
import java.util.function.Function;

public class CaptiveTimeCostFunction extends AllocationCostFunction {

    private final CaptiveTimeOutliers outliersMap;
    private final Function<CycleSubspanGroupIndexDto, CycleSubspanGroupViewDto> indexToViewFunction;
    private final Double costCoefficient;

    public CaptiveTimeCostFunction(CaptiveTimeOutliers captiveTimeOutliers, Function<CycleSubspanGroupIndexDto, CycleSubspanGroupViewDto> indexToViewFunction, Double costCoefficient) {
        this.outliersMap = captiveTimeOutliers;
        this.indexToViewFunction = indexToViewFunction;
        this.costCoefficient = costCoefficient;
    }

    public static class Creator implements CostFunctionCreator {
        private final Function<AllocationContext, WorkTaskTypeConcurrencySnapshot<Party>> snapshotFunction;

        public Creator(Function<AllocationContext, WorkTaskTypeConcurrencySnapshot<Party>> snapshotFunction) {
            this.snapshotFunction = snapshotFunction;
        }

        @Override
        public CycleSubspanGroupCostFunction createWith(AllocationContext allocationContext, WorkProjectSeriesFactory workProjectSeriesFactory, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
            WorkTaskTypeConcurrencySnapshot<Party> partySnapshot = snapshotFunction.apply(allocationContext);
            Integer workTaskTypeThisRequest = workProjectSeriesFactory.getWorkTaskTypeIndex(taskRequest);
            List<CycleSubspanGroupIndexDto> cycleSubspanGroupList = partySnapshot.getAllAllocatedCycleSubspanGroups(workTaskTypeThisRequest);
            List<CycleSubspanGroupViewDto> list = cycleSubspanGroupList.stream().map(allocationContext::getcycleSubspanGroupViewDto).toList();
            CaptiveTimeOutliers captiveTimeOutliers = CaptiveTimeOutliersFactory.create(list);
            return new CaptiveTimeCostFunction(captiveTimeOutliers, allocationContext::getcycleSubspanGroupViewDto, 1D);
        }
    }

    @Override
    public Double apply(CycleSubspanGroupIndexDto cycleSubspanGroup) {
        return (double) outliersMap.computeCaptiveTimeDelta(indexToViewFunction.apply(cycleSubspanGroup)).toMinutes() * costCoefficient;
    }
}
