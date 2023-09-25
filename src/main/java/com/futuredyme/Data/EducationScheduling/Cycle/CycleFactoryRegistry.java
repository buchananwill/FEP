package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselFactory;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Registry.RegistryReadQueries;
import com.futuredyme.Sandbox.YearGroup;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class CycleFactoryRegistry implements RegistryReadQueries<CycleFactory>, CycleFactoryRegistryReadOnly {
    private final Map<AbstractCycleBox<? extends Person>, Set<CycleFactory>> cycleBoxFactoryMap = new ConcurrentHashMap<>();
    private final Map<YearGroup, Map<Set<Course>, List<CycleFactory>>> yearGroupElectiveFactoryMap = new ConcurrentHashMap<>();
    private final Map<CarouselFactory, Set<CycleFactory>> carouselFactorySetMap = new ConcurrentHashMap<>();

    @Override
    public Set<CycleFactory> getFactories() {
        Set<CycleFactory> cycleFactorySetFromBoxes = cycleBoxFactoryMap.values().stream().flatMap(Set::stream).collect(Collectors.toUnmodifiableSet());
        Set<CycleFactory> cycleFactorySetFromCarousels = carouselFactorySetMap.values().stream().flatMap(Set::stream).collect(Collectors.toSet());
        Set<CycleFactory> cycleFactories = new HashSet<>(cycleFactorySetFromCarousels);
        cycleFactories.addAll(cycleFactorySetFromBoxes);
        return Set.copyOf(cycleFactories);
    }

    public void putBoxWithCycleFactories(AbstractCycleBox<? extends Person> cycleBox, List<CycleFactory> cycleFactories) {
        cycleBoxFactoryMap.computeIfAbsent(cycleBox, k -> new HashSet<>()).addAll(cycleFactories);
    }

    @Override
    public List<? extends CycleFactory> getFactories(AbstractCycleBox<? extends Person> box) {
        if (box==null) return new ArrayList<>();
        Set<CycleFactory> cycleFactoryList = cycleBoxFactoryMap.get(box);
        if (cycleFactoryList==null) return new ArrayList<>();
        return cycleFactoryList.stream().toList();
    }

    @Override
    public Set<CycleFactory> getFactories(AcademicSubject academicSubject) {
        return getFactories().stream()
                .filter(cycleFactory -> cycleFactory.getCourse().getCurriculum().academicSubject().equals(academicSubject))
                .collect(Collectors.toSet());
    }

    @Override
    public List<LessonCycle> getCyclesFromCarousel(YearGroup currentYearGroup, Set<Course> electives) {
        return yearGroupElectiveFactoryMap.get(currentYearGroup).get(electives).stream().map(CycleFactory::build).toList();
    }

    public void putYearGroupWithElectiveFactoryMap(YearGroup yearGroup, Map<Set<Course>, List<CycleFactory>> courseSetToFactoryMap) {
        yearGroupElectiveFactoryMap.put(yearGroup, courseSetToFactoryMap);
    }

    public void putCyclesOnCarousel(CarouselFactory carouselFactory) {
        this.carouselFactorySetMap.put(carouselFactory, carouselFactory.getFactories());
    }
}
