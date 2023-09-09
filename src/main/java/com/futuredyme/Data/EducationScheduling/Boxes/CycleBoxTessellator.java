package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.DomainDivisionViaHourDurations;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Scheduling.TimetablePeriodDomainFactory;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Data.Tessellation.Domain;
import com.futuredyme.Data.Tessellation.TessellationBoxSolver;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Set;

public class CycleBoxTessellator extends TessellationBoxSolver<Worker<CycleFactory>> {

    private final AcademicSubject academicSubject;

    private final TimetableQuery queryEngine;

    private final TimetablePeriodDomainFactory domainFactory;

    private final Set<Domain<Worker<CycleFactory>>> domainSet;

    public CycleBoxTessellator(AcademicSubject academicSubject, TimetableQuery queryEngine) {
        this.academicSubject = academicSubject;
        this.queryEngine = queryEngine;
        domainFactory = new TimetablePeriodDomainFactory(queryEngine);
        domainSet = domainFactory.createDomains(Duration.of(12, ChronoUnit.HOURS));
    }

    @Override
    protected void createBox(CanTessellate<Worker<CycleFactory>> iCanTessellate) {
        if (iCanTessellate instanceof LessonCycle lessonCycle) {

            SingleLayerCycleBox<Person> createdBox = new SingleLayerCycleBox<>(domainSet, null);
            createdBox.add(lessonCycle);
            tessellationBoxTreeSet.add(createdBox);
        }
    }
}
