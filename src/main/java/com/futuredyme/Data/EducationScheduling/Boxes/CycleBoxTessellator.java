package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerDomain;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.CycleDomainFactory;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Data.Tessellation.TessellationBoxSolver;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Set;

public class CycleBoxTessellator extends TessellationBoxSolver<CycleFactory> {

    private final AcademicSubject academicSubject;

    private final TimetableQuery queryEngine;

    private final CycleDomainFactory domainFactory;

    private final Set<WorkerDomain<CycleFactory>> workerDomainSet;

    public CycleBoxTessellator(AcademicSubject academicSubject, TimetableQuery queryEngine) {
        this.academicSubject = academicSubject;
        this.queryEngine = queryEngine;
        domainFactory = new CycleDomainFactory(queryEngine);
        workerDomainSet = domainFactory.createDomains(Duration.of(12, ChronoUnit.HOURS));
    }

    @Override
    protected void createBox(CanTessellate<CycleFactory> iCanTessellate) {
        if (iCanTessellate instanceof LessonCycle lessonCycle) {

            SingleLayerCycleBox<Person> createdBox = new SingleLayerCycleBox<>(workerDomainSet, null);
            createdBox.add(lessonCycle);
            tessellationBoxTreeSet.add(createdBox);
        }
    }
}
