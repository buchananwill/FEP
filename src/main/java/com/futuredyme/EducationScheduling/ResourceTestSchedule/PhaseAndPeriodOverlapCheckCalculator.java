package com.futuredyme.EducationScheduling.ResourceTestSchedule;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.AllocationCostFunctions.AllocationCostFunction;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.AllocationCostFunctions.PhaseCostFunction;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.AllocationCostFunctions.SelfOverlapCostFunction;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.Interfaces.AllocationCostFunctionGenerator;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.CycleWorkerGrouping;
import com.futuredyme.EducationScheduling.Cache.WorkProjectSeriesCache;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.WorkProjectSeriesFactory;
import com.futuredyme.EducationScheduling.Cache.TimetableQuery;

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
public class PhaseAndPeriodOverlapCheckCalculator implements AllocationCostFunctionGenerator {

    private final TimetableQuery timetableQuery;
    private final WorkProjectSeriesCache workProjectSeriesCache;

    public PhaseAndPeriodOverlapCheckCalculator(TimetableQuery timetableQuery, WorkProjectSeriesCache workProjectSeriesCache) {
        this.timetableQuery = timetableQuery;
        this.workProjectSeriesCache = workProjectSeriesCache;
    }

    /** Adds the CycleFactory to the CostFunctions and instantiates them so that they can calculate instance cost data.
     * */
    @Override
    @SchedulingLogic.SchedulingConstraint("Combines active constraints.")
    public List<AllocationCostFunction> apply(WorkProjectSeriesFactory workProjectSeriesFactory, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {

        PhaseCostFunction phaseCostFunction = new PhaseCostFunction(() -> workProjectSeriesFactory.getIdealCycleSubspanManager().peekIdealPeriod(), timetableQuery);
        SelfOverlapCostFunction selfOverlapCostFunction = new SelfOverlapCostFunction(workProjectSeriesFactory);

        return List.of(
                selfOverlapCostFunction,
                phaseCostFunction
        );
    }
}
