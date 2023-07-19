package com.futuredyme.Data.EducationScheduling;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBoxSolver;

public class SubjectBoxTessellator extends TessellationBoxSolver<TimetablePeriod> {

    private final AcademicSubject academicSubject;

    private final int periodCapacityPerBox;

    private final TimetableQuery queryEngine;

    public SubjectBoxTessellator(AcademicSubject academicSubject, int periodCapacityPerBox, TimetableQuery queryEngine) {
        this.academicSubject = academicSubject;
        this.periodCapacityPerBox = periodCapacityPerBox;
        this.queryEngine = queryEngine;
    }

    @Override
    protected void createBox(CanTessellate<TimetablePeriod> iCanTessellate) {
        if (iCanTessellate instanceof LessonCycle) {
            LessonCycle lessonCycle = (LessonCycle) iCanTessellate;

            SubjectCycleBox createdBox = new SubjectCycleBox(
                    academicSubject, new PeriodCapacity(
                            periodCapacityPerBox, queryEngine.getAllPeriods()
                    )
            );
            createdBox.add(lessonCycle);
            tessellationBoxTreeSet.add(createdBox);
        }
    }
}
