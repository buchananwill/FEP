package com.futuredyme.EducationScheduling.Cycle;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.EducationScheduling.Cache.AllocationData;
import com.futuredyme.EducationScheduling.Cycle.AllocationCostFunctions.AllocationCostFunction;
import com.futuredyme.EducationScheduling.Cycle.AllocationCostFunctions.DeltaOverlapCostFunction;
import com.futuredyme.EducationScheduling.Cycle.AllocationCostFunctions.PhaseCostFunction;
import com.futuredyme.EducationScheduling.Cycle.AllocationCostFunctions.WorkTaskTypeConcurrencyLimitFunction;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Development.Annotations.SchedulingLogic;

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
        KnowledgeDomain knowledgeDomain = workProjectSeriesFactory.getWorkProjectSeriesSchema().getKnowledgeDomain();

        int teachersPerSubject = allocationData.getCoursePresets().getTeachersPerSubject(knowledgeDomain);


        PhaseCostFunction phaseCostFunction = new PhaseCostFunction(() -> workProjectSeriesFactory.getIdealCycleSubspanManager().peekIdealPeriod(), this.allocationData.getTimetableQuery());
        DeltaOverlapCostFunction deltaOverlapCostFunction = new DeltaOverlapCostFunction(workProjectSeriesFactory.workProjectSeries, allocationData.getWorkProjectSeriesCache().getRegistrySnapshot(), teachersPerSubject,10D );
        WorkTaskTypeConcurrencyLimitFunction workTaskTypeConcurrencyLimitFunction = allocationData.getWorkProjectSeriesCache().getRegistrySnapshot().getWorkTaskTypeConcurrencyLimitFunction(
                workProjectSeriesFactory.getWorkProjectSeriesSchema().getKnowledgeDomain(),
                allocationData.getAbsoluteBandwidthLimit(workProjectSeriesFactory.getWorkProjectSeriesSchema().getWorkTaskType()),
                workProjectSeriesFactory.getTotalTaskBandwidth());


        return List.of(
                workTaskTypeConcurrencyLimitFunction,
                deltaOverlapCostFunction,
                phaseCostFunction
        );
    }
}
