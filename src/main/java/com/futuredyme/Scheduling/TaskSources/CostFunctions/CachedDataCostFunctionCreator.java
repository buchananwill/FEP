package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.Cache.AllocationData;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime.CaptiveTimeCostFunction;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime.CaptiveTimeOutliers;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime.CaptiveTimeOutliersFactory;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.AllocationCostFunctionGenerator;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;

import java.util.List;
import java.util.Map;

/*
 * CycleAllocationCalculator Class Review:
 *
 * 1. Encapsulation and Single Responsibility:
 *    - The class handles creating AllocationCostFunctions based on given data. This aligns well with the single responsibility principle.
 *    - The use of AllocationData as a container for related data is a good design choice.
 *
 * 2. Function Instantiation in apply():
 *    - Directly instantiating the functions (PhaseCostFunction and ExclusionCostFunction) within the apply method couples the logic tightly.
 *    - Consider moving this instantiation logic to a separate method or even class to allow for more extensibility and testability.
 *
 * 3. Null Safety and Validation:
 *    - The constructor and the apply method do not contain null checks or validation for the incoming data.
 *      Adding such checks could prevent potential errors or logical inconsistencies later.
 *
 *
 * 6. Documentation:
 *    - The class and methods lack comments or Javadoc. Adding these would help in understanding the purpose and function of this class.
 *
 *
 */

/** Requires constructing with a concrete data source to supply to the cost functions.
 * Applies the specific CycleFactory injected to the active set of CostFunctions and returns the list.
 * */
public class CachedDataCostFunctionCreator implements AllocationCostFunctionGenerator {

    private final AllocationData allocationData;

    public CachedDataCostFunctionCreator(AllocationData registriesWithAllocationData) {
        this.allocationData = registriesWithAllocationData;
    }

    /** Adds the CycleFactory to the CostFunctions and instantiates them so that they can calculate instance cost data.
     * */
    @Override
    @SchedulingLogic.SchedulingConstraint("Combines active constraints.")
    public List<AllocationCostFunction> apply(WorkProjectSeriesFactory workProjectSeriesFactory, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {

        WorkTaskType workTaskTypeThisRequest = workProjectSeriesFactory.getWorkTaskType(taskRequest);
        int teachersPerSubject = allocationData.getAbsoluteBandwidthLimit(workTaskTypeThisRequest);
        Map<WorkTaskType, Integer> taskRequestToWorkTaskTypeBandwidthMap = workProjectSeriesFactory.getTaskRequestToWorkTaskTypeBandwidthMap(taskRequest);
        WorkTaskTypeConcurrencySnapshot<Party> partySnapshot = allocationData.getWorkProjectSeriesCache().getPartySnapshot();
        List<CycleSubspanGroup> cycleSubspanGroupList = partySnapshot.getAllAllocatedCycleSubspanGroups(workTaskTypeThisRequest);
        CaptiveTimeOutliers captiveTimeOutliers = CaptiveTimeOutliersFactory.create(cycleSubspanGroupList);


        PhaseCostFunction phaseCostFunction = new PhaseCostFunction(() -> workProjectSeriesFactory.getIdealCycleSubspanManager().peekIdealPeriod(), this.allocationData.getTimetableQuery());
        DeltaOverlapCostFunction deltaOverlapCostFunction = new DeltaOverlapCostFunction(workProjectSeriesFactory.getWorkProjectSeries(), partySnapshot, teachersPerSubject,10D );
        AbsoluteConcurrencyCostFunction<Party> partyAbsoluteConcurrencyCostFunction = new AbsoluteConcurrencyCostFunction<>(partySnapshot, workTaskTypeThisRequest, taskRequestToWorkTaskTypeBandwidthMap);
        AbsoluteConcurrencyCostFunction<Asset> assetAbsoluteConcurrencyCostFunction = new AbsoluteConcurrencyCostFunction<>(allocationData.getWorkProjectSeriesCache().getAssetSnapshot(), workTaskTypeThisRequest, taskRequestToWorkTaskTypeBandwidthMap);
        PartyCycleSubspanConcurrencyFunction partyCycleSubspanConcurrencyFunction = new PartyCycleSubspanConcurrencyFunction(partySnapshot, workTaskTypeThisRequest, taskRequestToWorkTaskTypeBandwidthMap);
        CaptiveTimeCostFunction captiveTimeCostFunction = new CaptiveTimeCostFunction(captiveTimeOutliers, 1D);


        return List.of(
                assetAbsoluteConcurrencyCostFunction,
                partyAbsoluteConcurrencyCostFunction,
                deltaOverlapCostFunction,
                partyCycleSubspanConcurrencyFunction,
//                phaseCostFunction,
                captiveTimeCostFunction
        );
    }

}
