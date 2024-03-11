package com.futuredyme.Data.Domain.EducationScheduling.Cycle;

import com.futuredyme.Data.Domain.EducationScheduling.Cache.AllocationData;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.AllocationCostFunctions.AllocationCostFunction;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.AllocationCostFunctions.DeltaOverlapCostFunction;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.AllocationCostFunctions.PhaseCostFunction;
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
public class CachedAllocationDataAggregator implements CycleFactoryToAllocationCostFunctionListConvertor {

    private final AllocationData allocationData;

    public CachedAllocationDataAggregator(AllocationData registriesWithAllocationData) {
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
        DeltaOverlapCostFunction deltaOverlapCostFunction = new DeltaOverlapCostFunction(cycleFactory.workProjectSeries, allocationData.getWorkProjectSeriesCache().getRegistrySnapshot(), teachersPerSubject,10D );
        AllocationCostFunction subjectConcurrencyLimitFunction = allocationData.getWorkProjectSeriesCache().getRegistrySnapshot().getKnowledgeDomainConcurrencyLimitFunction(
                cycleFactory.getServiceProductCycleSchema().getKnowledgeDomain(),
                allocationData.getCoursePresets().getBandwidthLimit(cycleFactory.getServiceProductCycleSchema()),
                cycleFactory.getTotalTaskBandwidth());
//        SubjectConcurrencyLimitFunction subjectConcurrencyLimitFunction = new SubjectConcurrencyLimitFunction(
//                allocationData.getLessonCycles().getRegistrySnapshot(),
//                cycleFactory.workProjectSeries.getKnowledgeDomain(),
//                allocationData.getCoursePresets().getBandwidthLimit(cycleFactory.getServiceProductCycleSchema()),
//                cycleFactory.getTotalTaskBandwidth()
//                );

        return List.of(
                subjectConcurrencyLimitFunction,
                deltaOverlapCostFunction,
                phaseCostFunction
        );
    }
}
