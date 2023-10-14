package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.Specific.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselCycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycle;


import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class CycleFactoryRegistry implements CycleFactoryRegistryReadOnly {
    private final Map<AbstractCycleBox, Set<CycleFactory>> cycleBoxFactoryMap = new ConcurrentHashMap<>();
    private final Map<AcademicLevel, Map<Set<Course>, List<CycleFactory>>> yearGroupElectiveFactoryMap = new ConcurrentHashMap<>();
    private final Map<CarouselCycleFactory, Set<CycleFactory>> carouselFactorySetMap = new ConcurrentHashMap<>();

    @Override
    public Set<CycleFactory> getFactories() {
        Set<CycleFactory> cycleFactorySetFromBoxes = cycleBoxFactoryMap.values().stream().flatMap(Set::stream).collect(Collectors.toUnmodifiableSet());
        Set<CycleFactory> cycleFactorySetFromCarousels = carouselFactorySetMap.values().stream().flatMap(Set::stream).collect(Collectors.toSet());
        Set<CycleFactory> cycleFactories = new HashSet<>(cycleFactorySetFromCarousels);
        cycleFactories.addAll(cycleFactorySetFromBoxes);
        return Set.copyOf(cycleFactories);
    }

    public void putBoxWithCycleFactories(AbstractCycleBox cycleBox, List<CycleFactory> cycleFactories) {
        cycleBoxFactoryMap.computeIfAbsent(cycleBox, k -> new HashSet<>()).addAll(cycleFactories);
    }

    @Override
    public List<? extends CycleFactory> getFactories(AbstractCycleBox box) {
        if (box==null) return new ArrayList<>();
        Set<CycleFactory> cycleFactoryList = cycleBoxFactoryMap.get(box);
        if (cycleFactoryList==null) return new ArrayList<>();
        return cycleFactoryList.stream().toList();
    }

    @Override
    public Set<CycleFactory> getFactories(AcademicSubject academicSubject) {
        return getFactories().stream()
                .filter(cycleFactory -> cycleFactory.getCourse().getCurriculum().getAcademicSubject().equals(academicSubject))
                .collect(Collectors.toSet());
    }

    @Override
    public List<LessonCycle> getCyclesFromCarousel(AcademicLevel currentAcademicLevel, Set<Course> electives) {
        return yearGroupElectiveFactoryMap.get(currentAcademicLevel).get(electives).stream().map(CycleFactory::build).toList();
    }

    public void putAcademicLevelWithElectiveFactoryMap(AcademicLevel yearGroup, Map<Set<Course>, List<CycleFactory>> courseSetToFactoryMap) {
        yearGroupElectiveFactoryMap.put(yearGroup, courseSetToFactoryMap);
    }

    public void putCyclesOnCarousel(CarouselCycleFactory carouselCycleFactory) {
        this.carouselFactorySetMap.put(carouselCycleFactory, carouselCycleFactory.getFactories());
    }
}
