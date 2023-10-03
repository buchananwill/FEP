package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Sandbox.YearGroup;

import java.util.List;
import java.util.Set;

public interface CycleFactoryRegistryReadOnly {
    Set<CycleFactory> getFactories();

    List<? extends CycleFactory> getFactories(AbstractCycleBox box);

    Set<CycleFactory> getFactories(AcademicSubject academicSubject);

    List<LessonCycle> getCyclesFromCarousel(YearGroup currentYearGroup, Set<Course> electives);
}
