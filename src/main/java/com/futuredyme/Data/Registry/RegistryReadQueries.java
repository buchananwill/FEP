package com.futuredyme.Data.Registry;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.CanTessellate;

import java.util.Set;

// Stores a registry of entries type T. Responsible for basic content queries.
public interface RegistryReadQueries<T> {
    Set<T> getAllEntries();

    boolean contains(T entry);
}
