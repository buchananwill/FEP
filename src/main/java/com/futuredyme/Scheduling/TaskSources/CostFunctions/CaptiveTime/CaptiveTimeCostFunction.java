package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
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

    public static final int DEFAULT_CAPTIVE_TIME_COST_COEFFICIENT = 1;
    private final CaptiveTimeOutliers outliersMap;

    private final int costCoefficient;

    public CaptiveTimeCostFunction(CaptiveTimeOutliers captiveTimeOutliers, int costCoefficient) {
        this.outliersMap = captiveTimeOutliers;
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
            WorkTaskType workTaskTypeThisRequest = workProjectSeriesFactory.getWorkTaskType(taskRequest);
            List<CycleSubspanGroup> cycleSubspanGroupList = partySnapshot.getAllAllocatedCycleSubspanGroups(workTaskTypeThisRequest);
            CaptiveTimeOutliers captiveTimeOutliers = CaptiveTimeOutliersFactory.create(cycleSubspanGroupList);
            return new CaptiveTimeCostFunction(captiveTimeOutliers, DEFAULT_CAPTIVE_TIME_COST_COEFFICIENT);
        }
    }

    @Override
    public Integer apply(CycleSubspanGroup cycleSubspanGroup) {
        return Math.toIntExact(outliersMap.computeCaptiveTimeDelta(cycleSubspanGroup).toMinutes() * costCoefficient);
    }
}
