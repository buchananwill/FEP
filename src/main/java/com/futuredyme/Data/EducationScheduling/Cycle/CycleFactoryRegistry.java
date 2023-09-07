package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Data.Registry.RegistryReadQueries;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CycleFactoryRegistry implements RegistryReadQueries<CycleFactory>, CycleFactoryRegistryReadOnly {
    private final Set<CycleFactory> activeFactories = new HashSet<>();
    private final Set<CycleFactory> completedFactories = new HashSet<>();
    private final Map<LessonCycle, CycleFactory> lessonCycleCycleFactoryMap= new ConcurrentHashMap<>();
    private final Map<AbstractCycleBox<? extends Person>, Set<CycleFactory>> cycleBoxFactoryMap = new ConcurrentHashMap<>();

    @Override
    public Set<CycleFactory> getAllEntries() {
        return Collections.unmodifiableSet(activeFactories);
    }

    @Override
    public boolean contains(CycleFactory entry) {
        return activeFactories.contains(entry) || completedFactories.contains(entry);
    }

    @Override
    public Map<LessonCycle, CycleFactory> getCycleToFactoryMap() {
        return Collections.unmodifiableMap(lessonCycleCycleFactoryMap);
    }

    public void putBoxWithCycleFactories(AbstractCycleBox<? extends Person> cycleBox, List<CycleFactory> cycleFactories) {
        cycleBoxFactoryMap.computeIfAbsent(cycleBox, k -> new HashSet<>()).addAll(cycleFactories);

    }

    @Override
    public List<? extends CycleFactory> getFactoriesForBox(AbstractCycleBox<? extends Person> box) {
        return cycleBoxFactoryMap.get(box).stream().toList();
    }
}
