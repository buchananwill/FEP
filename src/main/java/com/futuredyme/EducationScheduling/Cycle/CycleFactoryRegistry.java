package com.futuredyme.EducationScheduling.Cycle;

import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.EducationScheduling.Carousel.CarouselWorkProjectSeriesFactory;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;


import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class CycleFactoryRegistry implements CycleFactoryRegistryReadOnly {
    private final Map<NoOverlapDomainBox, Set<WorkProjectSeriesFactory>> cycleBoxFactoryMap = new ConcurrentHashMap<>();
    private final Map<CarouselWorkProjectSeriesFactory, Set<WorkProjectSeriesFactory>> carouselFactorySetMap = new ConcurrentHashMap<>();

    @Override
    public Map<CarouselOption, WorkProjectSeriesFactory> getCarouselOptionCycleFactoryMap() {
        return carouselOptionCycleFactoryMap;
    }

    private final Map<CarouselOption, WorkProjectSeriesFactory> carouselOptionCycleFactoryMap = new HashMap<>();



    @Override
    public Set<WorkProjectSeriesFactory> getFactories() {
        Set<WorkProjectSeriesFactory> workProjectSeriesFactorySetFromBoxes = cycleBoxFactoryMap.values().stream().flatMap(Set::stream).collect(Collectors.toUnmodifiableSet());
        Set<WorkProjectSeriesFactory> workProjectSeriesFactorySetFromCarousels = carouselFactorySetMap.values().stream().flatMap(Set::stream).collect(Collectors.toSet());
        Set<WorkProjectSeriesFactory> cycleFactories = new HashSet<>(workProjectSeriesFactorySetFromCarousels);
        cycleFactories.addAll(workProjectSeriesFactorySetFromBoxes);
        return Set.copyOf(cycleFactories);
    }

    public void putBoxWithCycleFactories(NoOverlapDomainBox cycleBox, List<WorkProjectSeriesFactory> cycleFactories) {
        cycleBoxFactoryMap.computeIfAbsent(cycleBox, k -> new HashSet<>()).addAll(cycleFactories);
    }

    @Override
    public List<? extends WorkProjectSeriesFactory> getFactories(NoOverlapDomainBox box) {
        if (box==null) return new ArrayList<>();
        Set<WorkProjectSeriesFactory> workProjectSeriesFactoryList = cycleBoxFactoryMap.get(box);
        if (workProjectSeriesFactoryList ==null) return new ArrayList<>();
        return workProjectSeriesFactoryList.stream().toList();
    }

    @Override
    public Set<WorkProjectSeriesFactory> getFactories(KnowledgeDomain knowledgeDomain) {
        return getFactories().stream()
                .filter(cycleFactory -> cycleFactory.getWorkProjectSeriesSchema().getWorkTaskType().getKnowledgeDomain().equals(knowledgeDomain))
                .collect(Collectors.toSet());
    }

    // TODO Fix this method which won't actually work but isn't being called at the moment.
    @Override
    public List<WorkProjectSeries> getCyclesFromCarousel(KnowledgeLevel knowledgeLevel, Set<WorkProjectSeriesSchema> electives) {
        return getFactories().stream()
                .filter(cycleFactory -> cycleFactory.getWorkProjectSeriesSchema().getKnowledgeLevel().equals(knowledgeLevel))
                .filter(cycleFactory -> electives.contains(cycleFactory.getWorkProjectSeriesSchema()))
                .map(WorkProjectSeriesFactory::build)
                .toList();
    }

    public void putCyclesOnCarousel(CarouselWorkProjectSeriesFactory carouselCycleFactory) {
        Set<WorkProjectSeriesFactory> factories = carouselCycleFactory.getFactories();
        this.carouselFactorySetMap.put(carouselCycleFactory, factories);
        Map<WorkProjectSeriesSchema, CarouselOption> serviceProductSeriesSchemaCarouselOptionMap = carouselCycleFactory.getCarousel().getCarouselOptions().stream().collect(Collectors.toMap(
                CarouselOption::getWorkProjectSeriesSchema,
                option -> option
        ));
        for (WorkProjectSeriesFactory factory : factories) {
            WorkProjectSeriesSchema workProjectSeriesSchema = factory.getWorkProjectSeriesSchema();
            CarouselOption carouselOption = serviceProductSeriesSchemaCarouselOptionMap.get(workProjectSeriesSchema);
            carouselOptionCycleFactoryMap.put(carouselOption, factory);
        }
    }
}
