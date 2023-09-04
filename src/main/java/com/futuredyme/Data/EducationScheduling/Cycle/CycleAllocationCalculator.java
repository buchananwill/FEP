package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.EducationScheduling.AllocationData;
import com.futuredyme.Data.EducationScheduling.Cycle.AllocationCostFunctions.AllocationCostFunction;
import com.futuredyme.Data.EducationScheduling.Cycle.AllocationCostFunctions.DomainDeficitCost;
import com.futuredyme.Data.EducationScheduling.Cycle.AllocationCostFunctions.ExclusionCostFunction;
import com.futuredyme.Data.EducationScheduling.Cycle.AllocationCostFunctions.PhaseCostFunction;

import java.util.HashMap;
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
public class CycleAllocationCalculator implements AllocationCostCalculator{

    private final AllocationData allocationData;

    public CycleAllocationCalculator(AllocationData registriesWithAllocationData) {
        this.allocationData = registriesWithAllocationData;
    }

    /** Adds the CycleFactory to the CostFunctions and instantiates them so that they can calculate instance cost data.
     * */
    @Override
    public List<AllocationCostFunction> apply(CycleFactory cycleFactory) {
        Map<LessonCycle, CycleFactory> cycleToFactoryMap = allocationData.getFactoryRegistry().getCycleToFactoryMap();

        PhaseCostFunction phaseCostFunction = new PhaseCostFunction(cycleFactory, this.allocationData.getTimetableQuery());
        ExclusionCostFunction exclusionPenaltyCalculator = new ExclusionCostFunction(cycleFactory.lessonCycle, allocationData.getLessonCycles().getRegistrySnapshot());
        DomainDeficitCost domainDeficitCost = new DomainDeficitCost(cycleToFactoryMap, cycleFactory);

        return List.of(phaseCostFunction
                ,exclusionPenaltyCalculator
                ,domainDeficitCost
        );
    }
}
