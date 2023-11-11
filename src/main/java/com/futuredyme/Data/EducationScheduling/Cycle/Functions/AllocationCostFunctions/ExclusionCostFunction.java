package com.futuredyme.Data.EducationScheduling.Cycle.Functions.AllocationCostFunctions;

import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.SubjectConcurrencySnapshot;
import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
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
    private double calculateExclusionIncrease(CombinedCycleSubSpan prospectiveCombinedCycleSubSpan) {

        Set<ServiceProductCycle> prospectiveExclusions = subjectConcurrencySnapshot.getCycleOverlaps(
                serviceProductCycle.getSubject(),
                prospectiveCombinedCycleSubSpan
        );

        prospectiveExclusions.removeAll(existingExclusionCache);
        return prospectiveExclusions.size();
    }

    private Collection<ServiceProductCycle> getExistingExclusions(ServiceProductCycle serviceProductCycle, SubjectConcurrencySnapshot registrySnapshot) {

        Collection<ServiceProductCycle> existingExclusions = new HashSet<>();
        serviceProductCycle.getAllParts().forEach(lessonTime -> {
            Set<ServiceProductCycle> exclusions = registrySnapshot.getCycleOverlaps(serviceProductCycle.getSubject(), lessonTime.getCombinedCycleSubSpan());
            existingExclusions.addAll(exclusions);
        });
        return existingExclusions;
    }

    @Override
    public Double apply(CombinedCycleSubSpan combinedCycleSubSpan) {

        return calculateExclusionIncrease(combinedCycleSubSpan);
    }
}
