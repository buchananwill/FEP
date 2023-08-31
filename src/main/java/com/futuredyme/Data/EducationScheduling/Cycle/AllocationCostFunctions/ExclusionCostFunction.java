package com.futuredyme.Data.EducationScheduling.Cycle.AllocationCostFunctions;

import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.EducationScheduling.Cycle.SubjectConcurrency;
import com.futuredyme.Data.Scheduling.LessonTime;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/** Compiles a list of the lessonCycles that already share the same subject and at least one TimetablePeriod.
 * Compiles a second list for the same criteria with respect to a candidate lessonTime for the owning CycleFactory.
 * Returns the number of LessonCycles in the second list but not the first.
 * */
public class ExclusionCostFunction extends AllocationCostFunction {

    private final LessonCycle lessonCycle;
    private final SubjectConcurrency subjectConcurrency;

    public ExclusionCostFunction(LessonCycle lessonCycle, SubjectConcurrency subjectConcurrency) {
        this.lessonCycle = lessonCycle;
        this.subjectConcurrency = subjectConcurrency;
    }

    private double calculateExclusionIncrease(LessonTime prospectiveLessonTime) {

        Set<LessonCycle> prospectiveExclusions = subjectConcurrency.getExclusions(
                lessonCycle.getSubject(),
                prospectiveLessonTime
        );

        prospectiveExclusions.removeAll(getExistingExclusions(lessonCycle, subjectConcurrency));
        return prospectiveExclusions.size();
    }

    private Collection<LessonCycle> getExistingExclusions(LessonCycle lessonCycle, SubjectConcurrency registrySnapshot) {

        Collection<LessonCycle> existingExclusions = new HashSet<>();
        lessonCycle.getAllLessons().forEach(lessonTime -> {
            Set<LessonCycle> exclusions = registrySnapshot.getExclusions(lessonCycle.getSubject(), lessonTime);
            existingExclusions.addAll(exclusions);
        });
        return existingExclusions;
    }

    @Override
    public Double apply(LessonTime lessonTime) {

        return calculateExclusionIncrease(lessonTime);
    }
}
