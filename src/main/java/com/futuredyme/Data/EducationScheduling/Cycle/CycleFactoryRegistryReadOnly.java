package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Sandbox.YearGroup;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface CycleFactoryRegistryReadOnly {
    Set<CycleFactory> getAllEntries();

    boolean contains(CycleFactory entry);

    Map<LessonCycle, CycleFactory> getCycleToFactoryMap();

    List<? extends CycleFactory> getFactoriesForBox(AbstractCycleBox<? extends Person> box);

    List<LessonCycle> getCyclesFromCarousel(YearGroup currentYearGroup, Set<Course> electives);
}
