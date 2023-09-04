package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.Registry.RegistryReadQueries;
import com.futuredyme.Data.Registry.RegistryWriteQueries;

import java.util.*;

public class FactoryRegistry implements RegistryReadQueries<CycleFactory>, RegistryWriteQueries<CycleFactory> {
    private final Set<CycleFactory> activeFactories = new HashSet<>();
    private final Set<CycleFactory> completedFactories = new HashSet<>();
    private final Map<LessonCycle, CycleFactory> lessonCycleCycleFactoryMap= new HashMap<>();

    @Override
    public Set<CycleFactory> getAllEntries() {
        return new HashSet<>(activeFactories);
    }

    @Override
    public boolean contains(CycleFactory entry) {
        return activeFactories.contains(entry) || completedFactories.contains(entry);
    }

    @Override
    public boolean addEntry(CycleFactory entry) {
        if (activeFactories.add(entry)) {
            lessonCycleCycleFactoryMap.put(entry.lessonCycle, entry);
        return true;
        }
        else return false;
    }

    @Override
    public boolean removeEntry(CycleFactory entry) {
        return activeFactories.remove(entry);
    }

    public Map<LessonCycle, CycleFactory> getCycleToFactoryMap() {
        return Collections.unmodifiableMap(lessonCycleCycleFactoryMap);
    }
}
