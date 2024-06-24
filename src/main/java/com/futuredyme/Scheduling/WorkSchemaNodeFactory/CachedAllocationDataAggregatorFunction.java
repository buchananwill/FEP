package com.futuredyme.Scheduling.WorkSchemaNodeFactory;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Scheduling.Cache.AllocationData;
import com.futuredyme.Scheduling.Cache.BandwidthGraphConcurrencyCostFunction;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.AllocationCostFunctions.AllocationCostFunction;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.AllocationCostFunctions.DeltaOverlapCostFunction;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.AllocationCostFunctions.PhaseCostFunction;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.AllocationCostFunctions.WorkTaskTypeConcurrencyLimitFunction;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces.AllocationCostFunctionGenerator;

import java.util.List;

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
public class CachedAllocationDataAggregatorFunction implements AllocationCostFunctionGenerator {

    private final AllocationData allocationData;

    public CachedAllocationDataAggregatorFunction(AllocationData registriesWithAllocationData) {
        this.allocationData = registriesWithAllocationData;
    }

    /** Adds the CycleFactory to the CostFunctions and instantiates them so that they can calculate instance cost data.
     * */
    @Override
    @SchedulingLogic.SchedulingConstraint("Combines active constraints.")
    public List<AllocationCostFunction> apply(WorkProjectSeriesFactory workProjectSeriesFactory, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {

        int teachersPerSubject = allocationData.getAbsoluteBandwidthLimit(workProjectSeriesFactory.getWorkTaskType(taskRequest));

        PhaseCostFunction phaseCostFunction = new PhaseCostFunction(() -> workProjectSeriesFactory.getIdealCycleSubspanManager().peekIdealPeriod(), this.allocationData.getTimetableQuery());
        DeltaOverlapCostFunction deltaOverlapCostFunction = new DeltaOverlapCostFunction(workProjectSeriesFactory.workProjectSeries, allocationData.getWorkProjectSeriesCache().getSnapshot(), teachersPerSubject,10D );
//        WorkTaskTypeConcurrencyLimitFunction workTaskTypeConcurrencyLimitFunction = getWorkTaskTypeConcurrencyLimitFunction(workProjectSeriesFactory, taskRequest);
        BandwidthGraphConcurrencyCostFunction bandwidthGraphConcurrencyCostFunction = new BandwidthGraphConcurrencyCostFunction(workProjectSeriesFactory, allocationData.getWorkProjectSeriesCache().getSnapshot(), taskRequest);


        return List.of(
//                workTaskTypeConcurrencyLimitFunction,
                bandwidthGraphConcurrencyCostFunction,
                deltaOverlapCostFunction,
                phaseCostFunction
        );
    }

    private WorkTaskTypeConcurrencyLimitFunction getWorkTaskTypeConcurrencyLimitFunction(WorkProjectSeriesFactory workProjectSeriesFactory, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return allocationData.getWorkProjectSeriesCache().getSnapshot().getWorkTaskTypeConcurrencyLimitFunction(
                workProjectSeriesFactory.getWorkProjectSeriesSchema().getWorkTaskType(),
                allocationData.getAbsoluteBandwidthLimit(workProjectSeriesFactory.getWorkProjectSeriesSchema().getWorkTaskType()),
                workProjectSeriesFactory.getTotalTaskBandwidth(taskRequest));
    }
}
