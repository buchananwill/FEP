package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Scheduling.Cache.AllocationContext;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime.CaptiveTimeCostFunction;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.AllocationCostFunctionGenerator;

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
public class CostFunctionFactory implements AllocationCostFunctionGenerator {

    private final AllocationContext allocationData;

    public CostFunctionFactory(AllocationContext registriesWithAllocationData) {
        this.allocationData = registriesWithAllocationData;
    }

    /**
     * Adds the CycleFactory to the CostFunctions and instantiates them so that they can calculate instance cost data.
     */
    @Override
    @SchedulingLogic.SchedulingConstraint("Combines active constraints.")
    public List<CycleSubspanGroupCostFunction> apply(WorkProjectSeriesFactory workProjectSeriesFactory, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {

        DeltaOverlapClassificationCostFunction.Creator<Party> deltaCreator = new DeltaOverlapClassificationCostFunction.Creator<>(allocationContext -> allocationContext.getWorkProjectSeriesCache().getPartySnapshot());
        CycleSubspanGroupCostFunction deltaOverlapCostFunction = deltaCreator.createWith(allocationData, workProjectSeriesFactory, taskRequest);
        CycleSubspanGroupCostFunction phaseCostFunction = new PhaseCostFunction.Creator().createWith(allocationData, workProjectSeriesFactory, taskRequest);
        CycleSubspanGroupCostFunction partyAbsoluteConcurrencyCostFunction = new AbsoluteConcurrencyCostFunction.Creator<>(allocationContext -> allocationContext.getWorkProjectSeriesCache().getPartySnapshot()).createWith(allocationData, workProjectSeriesFactory, taskRequest);
        CycleSubspanGroupCostFunction assetAbsoluteConcurrencyCostFunction = new AbsoluteConcurrencyCostFunction.Creator<>(allocationContext -> allocationContext.getWorkProjectSeriesCache().getAssetSnapshot()).createWith(allocationData, workProjectSeriesFactory, taskRequest);
        CycleSubspanGroupCostFunction partyCycleSubspanConcurrencyFunction = new PartyCycleSubspanConcurrencyFunction.Creator(allocationContext -> allocationContext.getWorkProjectSeriesCache().getPartySnapshot()).createWith(allocationData, workProjectSeriesFactory, taskRequest);
        CycleSubspanGroupCostFunction captiveTimeCostFunction = new CaptiveTimeCostFunction.Creator(allocationContext -> allocationContext.getWorkProjectSeriesCache().getPartySnapshot()).createWith(allocationData, workProjectSeriesFactory, taskRequest);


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
