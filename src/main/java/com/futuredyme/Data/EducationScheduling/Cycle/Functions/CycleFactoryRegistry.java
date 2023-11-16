package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselCycleFactory;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.Services.ServiceProductType;


import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class CycleFactoryRegistry implements CycleFactoryRegistryReadOnly {
    private final Map<AbstractCycleBox, Set<CycleFactory>> cycleBoxFactoryMap = new ConcurrentHashMap<>();
    private final Map<ServiceProductCategory, Map<Set<ServiceProductCycleSchema>, List<CycleFactory>>> yearGroupElectiveFactoryMap = new ConcurrentHashMap<ServiceProductCategory, Map<Set<ServiceProductCycleSchema>, List<CycleFactory>>>();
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
    public Set<CycleFactory> getFactories(ServiceProductType serviceProductCategory) {
        return getFactories().stream()
                .filter(cycleFactory -> cycleFactory.getCourse().getServiceProductType().getProductCategory().equals(serviceProductCategory))
                .collect(Collectors.toSet());
    }

    @Override
    public List<ServiceProductCycle> getCyclesFromCarousel(ServiceProductType currentServiceProductGroup, Set<ServiceProductCycleSchema> electives) {
        return yearGroupElectiveFactoryMap.get(currentServiceProductGroup).get(electives).stream().map(CycleFactory::build).toList();
    }

    public void putAcademicLevelWithElectiveFactoryMap(ServiceProductCategory yearGroup, Map<Set<ServiceProductCycleSchema>, List<CycleFactory>> courseSetToFactoryMap) {
        yearGroupElectiveFactoryMap.put(yearGroup, courseSetToFactoryMap);
    }

    public void putCyclesOnCarousel(CarouselCycleFactory carouselCycleFactory) {
        this.carouselFactorySetMap.put(carouselCycleFactory, carouselCycleFactory.getFactories());
    }
}
