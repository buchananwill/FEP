package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Registry.RegistryReadQueries;
import com.futuredyme.Sandbox.YearGroup;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CycleFactoryRegistry implements RegistryReadQueries<CycleFactory>, CycleFactoryRegistryReadOnly {
    private final Set<CycleFactory> activeFactories = new HashSet<>();
    private final Set<CycleFactory> completedFactories = new HashSet<>();
    private final Map<LessonCycle, CycleFactory> lessonCycleCycleFactoryMap= new ConcurrentHashMap<>();
    private final Map<AbstractCycleBox<? extends Person>, Set<CycleFactory>> cycleBoxFactoryMap = new ConcurrentHashMap<>();
    private final Map<YearGroup, Map<Set<Course>, List<CycleFactory>>> yearGroupElectiveFactoryMap = new ConcurrentHashMap<>();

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
        if (box==null) return new ArrayList<>();
        Set<CycleFactory> cycleFactoryList = cycleBoxFactoryMap.get(box);
        if (cycleFactoryList==null) return new ArrayList<>();
        return cycleFactoryList.stream().toList();
    }

    @Override
    public List<LessonCycle> getCyclesFromCarousel(YearGroup currentYearGroup, Set<Course> electives) {
        return yearGroupElectiveFactoryMap.get(currentYearGroup).get(electives).stream().map(CycleFactory::build).toList();
    }

    public void putYearGroupWithElectiveFactoryMap(YearGroup yearGroup, Map<Set<Course>, List<CycleFactory>> courseSetToFactoryMap) {
        yearGroupElectiveFactoryMap.put(yearGroup, courseSetToFactoryMap);
    }
}
