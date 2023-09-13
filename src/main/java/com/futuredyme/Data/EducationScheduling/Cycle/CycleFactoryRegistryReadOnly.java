package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface CycleFactoryRegistryReadOnly {
    Set<CycleFactory> getAllEntries();

    boolean contains(CycleFactory entry);

    Map<LessonCycle, CycleFactory> getCycleToFactoryMap();

    List<? extends CycleFactory> getFactoriesForBox(TessellationBox<CycleFactory> box);
}
