package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.EducationScheduling.AllocationData;
import com.futuredyme.Data.EducationScheduling.Cycle.AllocationCostFunctions.AllocationCostFunction;
import com.futuredyme.Data.EducationScheduling.Cycle.AllocationCostFunctions.ExclusionCostFunction;
import com.futuredyme.Data.EducationScheduling.Cycle.AllocationCostFunctions.PhaseCostFunction;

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
 * 4. Immutability:
 *    - The AllocationData object is set in the constructor, and there's no way to change it later. This is good for immutability and thread-safety.
 *
 * 5. Method Names:
 *    - The apply method adheres to the Function interface's contract, but the actual work it does is related to creating cost functions.
 *      A comment or Javadoc would help clarify this, considering "apply" is a somewhat generic term.
 *
 * 6. Documentation:
 *    - The class and methods lack comments or Javadoc. Adding these would help in understanding the purpose and function of this class.
 *
 * 7. Imports:
 *    - There are a number of imports for types that don't seem to be used (e.g., Collection, HashSet, Set, Function).
 *      Cleaning these up can improve code readability.
 *
 * 8. Parameter Names:
 *    - The constructor parameter 'registries' could be more descriptively named to indicate it is expected to be an AllocationData object.
 */

/** Requires constructing with a concrete data source to supply to the cost functions.
 * Applies the specific CycleFactory injected to the active set of CostFunctions and returns the list.
 * */
public class CycleAllocationCalculator implements AllocationCostCalculator{

    private final AllocationData allocationData;

    public CycleAllocationCalculator(AllocationData registries) {
        this.allocationData = registries;
    }

    @Override
    public List<AllocationCostFunction> apply(CycleFactory cycleFactory) {
        PhaseCostFunction phaseCostFunction = new PhaseCostFunction(cycleFactory, this.allocationData.getTimetableQuery());
        ExclusionCostFunction exclusionPenaltyCalculator = new ExclusionCostFunction(cycleFactory.lessonCycle, allocationData.getLessonCycles().getRegistrySnapshot());

        return List.of(phaseCostFunction, exclusionPenaltyCalculator);
    }
}
