package com.futuredyme.Data.EducationScheduling.Cycle.Functions.AllocationCostFunctions;

import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.SubjectConcurrencySnapshot;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Development.Annotations.SchedulingLogic;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/** Compiles a list of the lessonCycles that already share the same subject and at least one TimetablePeriod.
 * Compiles a second list for the same criteria with respect to a candidate lessonTime for the owning CycleFactory.
 * Returns the number of LessonCycles in the second list but not the first.
 * */
public class ExclusionCostFunction extends AllocationCostFunction {

    private final ServiceProductCycle serviceProductCycle;
    private final SubjectConcurrencySnapshot subjectConcurrencySnapshot;
    private final Set<ServiceProductCycle> existingExclusionCache;

    public ExclusionCostFunction(ServiceProductCycle serviceProductCycle, SubjectConcurrencySnapshot subjectConcurrencySnapshot) {
        this.serviceProductCycle = serviceProductCycle;
        this.subjectConcurrencySnapshot = subjectConcurrencySnapshot;
        existingExclusionCache = Set.copyOf(getExistingExclusions(serviceProductCycle, subjectConcurrencySnapshot));
    }

    @SchedulingLogic.SchedulingConstraint("Delta for {overlaps with other cycles in this subject}.")
    private double calculateExclusionIncrease(CycleSubspanGroup prospectiveCycleSubspanGroup) {

        Set<ServiceProductCycle> prospectiveExclusions = subjectConcurrencySnapshot.getCycleOverlaps(
                serviceProductCycle.getSubject(),
                prospectiveCycleSubspanGroup
        );

        prospectiveExclusions.removeAll(existingExclusionCache);
        return prospectiveExclusions.size();
    }

    private Collection<ServiceProductCycle> getExistingExclusions(ServiceProductCycle serviceProductCycle, SubjectConcurrencySnapshot registrySnapshot) {

        Collection<ServiceProductCycle> existingExclusions = new HashSet<>();
        serviceProductCycle.getAllProducts().forEach(lessonTime -> {
            Set<ServiceProductCycle> exclusions = registrySnapshot.getCycleOverlaps(serviceProductCycle.getSubject(), lessonTime.getCycleSubspanGroup());
            existingExclusions.addAll(exclusions);
        });
        return existingExclusions;
    }

    @Override
    public Double apply(CycleSubspanGroup cycleSubSpanGroup) {

        return calculateExclusionIncrease(cycleSubSpanGroup);
    }
}
