package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.EducationScheduling.AllocationData;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.AllocationCostFunctions.AllocationCostFunction;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.AllocationCostFunctions.SubjectConcurrencyLimitFunction;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.AllocationCostFunctions.DeltaOverlapCostFunction;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.AllocationCostFunctions.PhaseCostFunction;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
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
public class CycleAllocationCalculator implements AllocationCostCalculator{

    private final AllocationData allocationData;

    public CycleAllocationCalculator(AllocationData registriesWithAllocationData) {
        this.allocationData = registriesWithAllocationData;
    }

    /** Adds the CycleFactory to the CostFunctions and instantiates them so that they can calculate instance cost data.
     * */
    @Override
    @SchedulingLogic.SchedulingConstraint("Combines active constraints.")
    public List<AllocationCostFunction> apply(CycleFactory cycleFactory) {
        KnowledgeDomain knowledgeDomain = cycleFactory.getCourse().getKnowledgeDomain();

        int teachersPerSubject = allocationData.getCoursePresets().getTeachersPerSubject(knowledgeDomain);


        PhaseCostFunction phaseCostFunction = new PhaseCostFunction(cycleFactory, this.allocationData.getTimetableQuery());
        DeltaOverlapCostFunction deltaOverlapCostFunction = new DeltaOverlapCostFunction(cycleFactory.serviceProductCycle, allocationData.getLessonCycles().getRegistrySnapshot(), teachersPerSubject,1000D );
        SubjectConcurrencyLimitFunction subjectConcurrencyLimitFunction = new SubjectConcurrencyLimitFunction(
                allocationData.getLessonCycles().getRegistrySnapshot(),
                cycleFactory.serviceProductCycle.getSubject(),
                allocationData.getCoursePresets().getBandwidthLimit(cycleFactory.getServiceProductCycleSchema()),
                cycleFactory.getTotalTaskBandwidth()
                );

        return List.of(
                phaseCostFunction
                ,deltaOverlapCostFunction
                ,subjectConcurrencyLimitFunction
        );
    }
}
