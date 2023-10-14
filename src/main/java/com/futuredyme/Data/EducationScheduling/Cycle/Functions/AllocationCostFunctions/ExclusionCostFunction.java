package com.futuredyme.Data.EducationScheduling.Cycle.Functions.AllocationCostFunctions;

import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycle;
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

    private final LessonCycle lessonCycle;
    private final SubjectConcurrencySnapshot subjectConcurrencySnapshot;
    private final Set<LessonCycle> existingExclusionCache;

    public ExclusionCostFunction(LessonCycle lessonCycle, SubjectConcurrencySnapshot subjectConcurrencySnapshot) {
        this.lessonCycle = lessonCycle;
        this.subjectConcurrencySnapshot = subjectConcurrencySnapshot;
        existingExclusionCache = Set.copyOf(getExistingExclusions(lessonCycle, subjectConcurrencySnapshot));
    }

    @SchedulingLogic.SchedulingConstraint("Delta for {overlaps with other cycles in this subject}.")
    private double calculateExclusionIncrease(CombinedCycleSubSpan prospectiveCombinedCycleSubSpan) {

        Set<LessonCycle> prospectiveExclusions = subjectConcurrencySnapshot.getCycleOverlaps(
                lessonCycle.getSubject(),
                prospectiveCombinedCycleSubSpan
        );

        prospectiveExclusions.removeAll(existingExclusionCache);
        return prospectiveExclusions.size();
    }

    private Collection<LessonCycle> getExistingExclusions(LessonCycle lessonCycle, SubjectConcurrencySnapshot registrySnapshot) {

        Collection<LessonCycle> existingExclusions = new HashSet<>();
        lessonCycle.getAllLessons().forEach(lessonTime -> {
            Set<LessonCycle> exclusions = registrySnapshot.getCycleOverlaps(lessonCycle.getSubject(), lessonTime);
            existingExclusions.addAll(exclusions);
        });
        return existingExclusions;
    }

    @Override
    public Double apply(CombinedCycleSubSpan combinedCycleSubSpan) {

        return calculateExclusionIncrease(combinedCycleSubSpan);
    }
}
