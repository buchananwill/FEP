package com.futuredyme.Data.Domain.EducationScheduling.Cycle;

import com.futuredyme.Data.Domain.EducationScheduling.BuildManager.WorkProjectSeriesSchemaBandwidthLimitSource;
import com.futuredyme.Data.Generic.Calendar.Schedule;
import com.futuredyme.Data.Generic.CarouselScheduling.Carousel;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeriesRepository;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Domain.EducationScheduling.Cache.AllocationData;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.Domain.EducationScheduling.Carousel.CarouselCycleFactory;
import com.futuredyme.Data.Domain.EducationScheduling.BuildManager.CourseCache;
import com.futuredyme.Data.Domain.EducationScheduling.Functions.TimetableQuery;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * Currently responsible for the order in which auctions are added to the stack, on the basis on the token size.
 */

public class CycleFactoryBuilder implements SchemaToFactoryConvertor {
    private final TimetableQuery queryEngine;
    private final ServiceProductCycleCache cycleRegistry;
    private final CycleFactoryRegistry cycleFactoryRegistry = new CycleFactoryRegistry();
    private final CachedAllocationDataAggregator allocationCalculator;
    private boolean defaultConstraintSetting;

    private final Schedule schedule;

    private Map<String, Boolean> specificConstraintSettings = new HashMap<>();


    public CycleFactoryBuilder(TimetableQuery schoolTimetableModel, ServiceProductCycleCache cycleRegistry, CourseCache courseCache, @NotNull Schedule schedule,@NotNull WorkProjectSeriesSchemaBandwidthLimitSource bandwidthLimitSource) {
        this.queryEngine = schoolTimetableModel;
        this.cycleRegistry = cycleRegistry;
        this.schedule = schedule;
        AllocationData allocationData = new AllocationData(cycleRegistry, queryEngine, bandwidthLimitSource);
        allocationData.setFactoryRegistry(cycleFactoryRegistry)
                .setCoursePresets(courseCache);
        allocationCalculator = new CachedAllocationDataAggregator(allocationData);
    }

    @Override
    public void convertNonCarouselSchemasToFactories(List<WorkProjectSeriesSchema> schemas, MultiLayerCycleBox box) {
        List<CycleFactory> factoryList = convertCoursesToCycleFactories(new HashSet<>(schemas));
        factoryList.forEach(factory -> {
                    factory.setBoxToConstrainCycle(box);
                }
        );
        cycleFactoryRegistry.putBoxWithCycleFactories(box, factoryList);
    }

    @NotNull
    private List<CycleFactory> convertCoursesToCycleFactories(Set<WorkProjectSeriesSchema> schemaSet) {
        List<CycleFactory> cycleFactoryList = schemaSet.stream().filter(Objects::nonNull).map(course -> new CycleFactory(course, cycleRegistry, queryEngine, schedule)).toList();
        cycleFactoryList.forEach(cycleFactory -> {
            cycleFactory.setAllocationCostCalculator(allocationCalculator);
            setConstraintsActive(cycleFactory);
        });
        return cycleFactoryList;
    }

    // TODO SWITCHING OFF COST CONSTRAINTS TEMPORARILY
    private void setConstraintsActive(CycleFactory cycleFactory) {
        if (specificConstraintSettings.containsKey(cycleFactory.getSubjectName().toLowerCase())) {
            Boolean specificConstraintSetting = specificConstraintSettings.get(cycleFactory.getSubjectName().toLowerCase());
            cycleFactory.setCostConstraintsActive(specificConstraintSetting);
            cycleFactory.setDomainConstraintActive(specificConstraintSetting);
        } else {
            cycleFactory.setDomainConstraintActive(defaultConstraintSetting);
            cycleFactory.setCostConstraintsActive(defaultConstraintSetting);
        }
    }


    /**
 * Parameter 'carousels' must not be empty.
 * */
    @Override
    public void initCarouselFactories(@NotNull List<Carousel> carousels, MultiLayerCycleBox boxForCarousels) {

        if (carousels.isEmpty()) throw new IllegalArgumentException("No carousels in list.");

        List<CarouselCycleFactory> carouselCycleFactoryList = carousels.stream().filter(Objects::nonNull).map(this::createCarouselFactory).filter(Objects::nonNull).toList();

        if (carouselCycleFactoryList.isEmpty()) return;

        carouselCycleFactoryList.forEach(carouselFactory -> carouselFactory.setBoxToConstrainCycle(boxForCarousels));

        cycleFactoryRegistry.putBoxWithCycleFactories(boxForCarousels,  carouselCycleFactoryList.stream().map(carouselFactory -> (CycleFactory) carouselFactory).toList());

        carouselCycleFactoryList.forEach(cycleFactoryRegistry::putCyclesOnCarousel);

    }

    private CarouselCycleFactory createCarouselFactory(Carousel carousel) {

        WorkProjectSeriesSchema carouselWorkProjectSeriesSchema = carousel.getWorkProjectSeriesSchema();

        if (carouselWorkProjectSeriesSchema == null) return null;

        CarouselCycleFactory carouselCycleFactory = new CarouselCycleFactory(carouselWorkProjectSeriesSchema, carousel, cycleRegistry, queryEngine, schedule);
        carouselCycleFactory.setAllocationCostCalculator(this.allocationCalculator);
        this.setConstraintsActive(carouselCycleFactory);
        return carouselCycleFactory;
    }


    public CycleFactoryRegistryReadOnly getCycleFactoryRegistry() {
        return this.cycleFactoryRegistry;
    }


    public void setSubjectConstraintsActive(String subjectName, boolean constraintsActive) {
        this.specificConstraintSettings.put(subjectName, constraintsActive);
    }

    public boolean isDefaultConstraintSetting() {
        return defaultConstraintSetting;
    }

    public void setDefaultConstraintSetting(boolean defaultConstraintSetting) {
        this.defaultConstraintSetting = defaultConstraintSetting;
    }

    public void saveCycles(WorkProjectSeriesRepository workProjectSeriesRepository) {
        workProjectSeriesRepository.saveAll(cycleRegistry.getWorkProjectSeriesSet());
    }
}




