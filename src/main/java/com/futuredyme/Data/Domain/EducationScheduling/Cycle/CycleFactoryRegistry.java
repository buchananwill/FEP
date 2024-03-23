package com.futuredyme.Data.Domain.EducationScheduling.Cycle;

import com.futuredyme.Data.Generic.CarouselScheduling.CarouselOption;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.Domain.EducationScheduling.Carousel.CarouselCycleFactory;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;


import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class CycleFactoryRegistry implements CycleFactoryRegistryReadOnly {
    private final Map<AbstractCycleBox, Set<CycleFactory>> cycleBoxFactoryMap = new ConcurrentHashMap<>();
    private final Map<CarouselCycleFactory, Set<CycleFactory>> carouselFactorySetMap = new ConcurrentHashMap<>();

    @Override
    public Map<CarouselOption, CycleFactory> getCarouselOptionCycleFactoryMap() {
        return carouselOptionCycleFactoryMap;
    }

    private final Map<CarouselOption, CycleFactory> carouselOptionCycleFactoryMap = new HashMap<>();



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
    public Set<CycleFactory> getFactories(KnowledgeDomain knowledgeDomain) {
        return getFactories().stream()
                .filter(cycleFactory -> cycleFactory.getCourse().getWorkTaskType().getKnowledgeDomain().equals(knowledgeDomain))
                .collect(Collectors.toSet());
    }

    // TODO Fix this method which won't actually work but isn't being called at the moment.
    @Override
    public List<WorkProjectSeries> getCyclesFromCarousel(KnowledgeLevel knowledgeLevel, Set<WorkProjectSeriesSchema> electives) {
        return getFactories().stream()
                .filter(cycleFactory -> cycleFactory.getServiceProductCycleSchema().getKnowledgeLevel().equals(knowledgeLevel))
                .filter(cycleFactory -> electives.contains(cycleFactory.getServiceProductCycleSchema()))
                .map(CycleFactory::build)
                .toList();
    }

    public void putCyclesOnCarousel(CarouselCycleFactory carouselCycleFactory) {
        Set<CycleFactory> factories = carouselCycleFactory.getFactories();
        this.carouselFactorySetMap.put(carouselCycleFactory, factories);
        Map<WorkProjectSeriesSchema, CarouselOption> serviceProductSeriesSchemaCarouselOptionMap = carouselCycleFactory.getCarousel().getOptions().stream().collect(Collectors.toMap(
                CarouselOption::getServiceProductCycleSchema,
                option -> option
        ));
        for (CycleFactory factory : factories) {
            WorkProjectSeriesSchema workProjectSeriesSchema = factory.getServiceProductCycleSchema();
            CarouselOption carouselOption = serviceProductSeriesSchemaCarouselOptionMap.get(workProjectSeriesSchema);
            carouselOptionCycleFactoryMap.put(carouselOption, factory);
        }
    }
}
