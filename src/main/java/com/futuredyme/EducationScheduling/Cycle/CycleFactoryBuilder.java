package com.futuredyme.EducationScheduling.Cycle;

import com.futuredyme.EducationScheduling.BuildManager.WorkTaskTypeBandwidthLimitSource;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesRepository;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.EducationScheduling.Cache.AllocationData;
import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.EducationScheduling.Carousel.CarouselSchemaNodeFactory;
import com.futuredyme.EducationScheduling.BuildManager.CourseCache;
import com.futuredyme.EducationScheduling.Functions.TimetableQuery;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Currently responsible for the order in which auctions are added to the stack, on the basis on the token size.
 */

public class CycleFactoryBuilder implements SchemaToFactoryConvertor {
    private final TimetableQuery queryEngine;
    private final WorkProjectSeriesCache cycleRegistry;
    private final CycleFactoryRegistry cycleFactoryRegistry = new CycleFactoryRegistry();
    private final CachedAllocationDataAggregatorFunction allocationCalculator;
    private boolean defaultConstraintSetting;

    private final Schedule schedule;

    private Map<String, Boolean> specificConstraintSettings = new HashMap<>();


    public CycleFactoryBuilder(TimetableQuery schoolTimetableModel, WorkProjectSeriesCache cycleRegistry, CourseCache courseCache, @NotNull Schedule schedule, @NotNull WorkTaskTypeBandwidthLimitSource bandwidthLimitSource) {
        this.queryEngine = schoolTimetableModel;
        this.cycleRegistry = cycleRegistry;
        this.schedule = schedule;
        AllocationData allocationData = new AllocationData(cycleRegistry, queryEngine, bandwidthLimitSource);
        allocationData.setFactoryRegistry(cycleFactoryRegistry)
                .setCoursePresets(courseCache);
        allocationCalculator = new CachedAllocationDataAggregatorFunction(allocationData);
    }

    @Override
    public void convertNonCarouselSchemasToFactories(List<WorkProjectSeriesSchema> schemas, NoOverlapDomainBox box) {
        List<WorkSchemaNodeTaskSource> factoryList = convertCoursesToCycleFactories(new HashSet<>(schemas));
        factoryList.forEach(factory -> {
                    factory.setBoxToConstrainCycle(box);
                }
        );
        registerBoxWithTaskSources(box, factoryList);
    }

    @Override
    public void registerBoxWithTaskSources(NoOverlapDomainBox box, List<WorkSchemaNodeTaskSource> taskSourceList) {
        cycleFactoryRegistry.putBoxWithCycleFactories(box, taskSourceList);
    }

    private List<WorkSchemaNodeTaskSource> convertCoursesToCycleFactories(Set<WorkProjectSeriesSchema> schemaSet) {
        List<WorkProjectSeriesFactory> workProjectSeriesFactoryList = schemaSet.stream().filter(Objects::nonNull).map(this::convert).toList();
        return new ArrayList<>(workProjectSeriesFactoryList);
    }

    @Override
    @NotNull
    public WorkProjectSeriesFactory convert(WorkProjectSeriesSchema workProjectSeriesSchema) {
        WorkProjectSeriesFactory workProjectSeriesFactory = new WorkProjectSeriesFactory(workProjectSeriesSchema, cycleRegistry, queryEngine, schedule);
        workProjectSeriesFactory.setAllocationCostFunctionGenerator(allocationCalculator);
        setConstraintsActive(workProjectSeriesFactory);
        return workProjectSeriesFactory;
    }

    private void setConstraintsActive(WorkProjectSeriesFactory workProjectSeriesFactory) {
        String lowerCase = workProjectSeriesFactory.getWorkProjectSeriesSchema().getWorkTaskType().getKnowledgeDomain().getName().toLowerCase();
        if (specificConstraintSettings.containsKey(lowerCase)) {
            Boolean specificConstraintSetting = specificConstraintSettings.get(lowerCase);
            workProjectSeriesFactory.setCostConstraints(specificConstraintSetting);
            workProjectSeriesFactory.setDomainConstraint(specificConstraintSetting);
        } else {
            workProjectSeriesFactory.setDomainConstraint(defaultConstraintSetting);
            workProjectSeriesFactory.setCostConstraints(defaultConstraintSetting);
        }
    }


    /**
 * Parameter 'carousels' must not be empty.
 * */
    @Override
    public void initCarouselFactories(@NotNull List<Carousel> carousels, NoOverlapDomainBox boxForCarousels) {

        if (carousels.isEmpty()) throw new IllegalArgumentException("No carousels in list.");

        List<CarouselSchemaNodeFactory> carouselCycleFactoryList = carousels.stream().filter(Objects::nonNull).map(this::createCarouselFactory).filter(Objects::nonNull).toList();

        if (carouselCycleFactoryList.isEmpty()) return;

        carouselCycleFactoryList.forEach(carouselFactory -> carouselFactory.setBoxToConstrainCycle(boxForCarousels));

//        cycleFactoryRegistry.putBoxWithCycleFactories(boxForCarousels,  carouselCycleFactoryList.stream().map(carouselFactory -> (WorkProjectSeriesFactory) carouselFactory).toList()); // TODO fix

        carouselCycleFactoryList.forEach(cycleFactoryRegistry::putCyclesOnCarousel);

    }

    private CarouselSchemaNodeFactory createCarouselFactory(Carousel carousel) {

        Set<WorkSchemaNodeTaskSource> list = carousel.getWorkSchemaNode().getClosureManager()
                .getChildren(1)
                .stream()
                .map(wsn ->
                        wsn.resolve(
                                (this::convert)
                                , false)
                )
                .flatMap(List::stream)
                .collect(Collectors.toSet());

        CarouselSchemaNodeFactory carouselCycleFactory = new CarouselSchemaNodeFactory(list, carousel);
        carouselCycleFactory.setAllocationCostFunctionGenerator(this.allocationCalculator);
//        this.setConstraintsActive(carouselCycleFactory); // TODO fix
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




