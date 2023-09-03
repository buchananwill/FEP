package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Data.Tessellation.TessellationBoxSolver;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

public class CycleBoxTessellator extends TessellationBoxSolver<TimetablePeriod> {

    private final AcademicSubject academicSubject;

    private final int periodCapacityPerBox;

    private final TimetableQuery queryEngine;

    public CycleBoxTessellator(AcademicSubject academicSubject, int periodCapacityPerBox, TimetableQuery queryEngine) {
        this.academicSubject = academicSubject;
        this.periodCapacityPerBox = periodCapacityPerBox;
        this.queryEngine = queryEngine;
    }

    @Override
    protected void createBox(CanTessellate<TimetablePeriod> iCanTessellate) {
        if (iCanTessellate instanceof LessonCycle lessonCycle) {

            SingleLayerCycleBox<Person> createdBox = new SingleLayerCycleBox<>(
                    new PeriodCapacity(
                            queryEngine.getAllPeriods()
                    )
            );
            createdBox.add(lessonCycle);
            tessellationBoxTreeSet.add(createdBox);
        }
    }
}
