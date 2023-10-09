package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.Specific.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycle;

import java.util.List;
import java.util.Set;

public interface CycleFactoryRegistryReadOnly {
    Set<CycleFactory> getFactories();

    List<? extends CycleFactory> getFactories(AbstractCycleBox box);

    Set<CycleFactory> getFactories(AcademicSubject academicSubject);

    List<LessonCycle> getCyclesFromCarousel(AcademicLevel currentAcademicLevel, Set<Course> electives);
}
