package com.futuredyme.Data.Domain.EducationScheduling.Cycle;

import com.futuredyme.Data.Generic.CarouselScheduling.Carousel;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Domain.EducationScheduling.AllocationData;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.BoxTools.CycleBoxRegistryReadOnly;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import com.futuredyme.Data.Domain.EducationScheduling.Carousel.CarouselCycleFactory;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Data.Domain.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.Domain.EducationScheduling.School.CourseCache;
import com.futuredyme.Data.Domain.EducationScheduling.School.FixedCycles;
import com.futuredyme.Data.Domain.EducationScheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.CAROUSEL_WORK_TASK_TYPE;

/**
 * Currently responsible for the order in which auctions are added to the stack, on the basis on the token size.
 */

public class CycleFactoryBuilder implements SchemaToFactoryConvertor {
    private final TimetableQuery queryEngine;
    private final ServiceProductCycleCache cycleRegistry;
    private final CourseCache courseCache;
    private final FixedCycles fixedCycles;
    private final CycleFactoryRegistry cycleFactoryRegistry = new CycleFactoryRegistry();
    private final CycleAllocationCalculator allocationCalculator;
    private final CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly;
    private boolean defaultConstraintSetting;

    private Map<String, Boolean> specificConstraintSettings = new HashMap<>();


    public CycleFactoryBuilder(TimetableQuery schoolTimetableModel, ServiceProductCycleCache cycleRegistry, CourseCache courseCache, FixedCycles fixedCycles, CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly) {
        this.queryEngine = schoolTimetableModel;
        this.cycleRegistry = cycleRegistry;
        this.courseCache = courseCache;
        this.fixedCycles = fixedCycles;
        AllocationData allocationData = new AllocationData(cycleRegistry, queryEngine);
        this.cycleBoxRegistryReadOnly = cycleBoxRegistryReadOnly;
        allocationData.setFactoryRegistry(cycleFactoryRegistry)
                .setCoursePresets(courseCache);
        allocationCalculator = new CycleAllocationCalculator(allocationData);
    }

    public List<CycleFactory> initObligatoryFactories(KnowledgeLevel knowledgeLevel, AbstractCycleBox box, AllocationType aType) {
        Set<WorkProjectSeriesSchema> courses = getObligatoryCourses(knowledgeLevel, aType);
        List<CycleFactory> factoryList = convertCoursesToCycleFactories(courses);
        factoryList.forEach(factory -> {
                    factory.setBoxToConstrainCycle(box);
                }
        );
        cycleFactoryRegistry.putBoxWithCycleFactories(box, factoryList);
        return factoryList;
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
    private Set<WorkProjectSeriesSchema> getObligatoryCourses(KnowledgeLevel knowledgeLevel, AllocationType allocationType) {
        Set<WorkProjectSeriesSchema> obligatoryCourses = courseCache.getObligatoryCourses(knowledgeLevel);
        if (obligatoryCourses !=null)
                        return obligatoryCourses.stream().filter(course -> course.getAllocationType().equals(allocationType)).collect(Collectors.toSet());
        else
            return new HashSet<>();
    }

    @NotNull
    private List<CycleFactory> convertCoursesToCycleFactories(Set<WorkProjectSeriesSchema> cours) {
        List<CycleFactory> cycleFactoryList = cours.stream().filter(Objects::nonNull).map(course -> new CycleFactory(course, cycleRegistry, queryEngine)).toList();
        cycleFactoryList.forEach(cycleFactory -> {
            cycleFactory.setAllocationCostCalculator(allocationCalculator);
            setConstraintsActive(cycleFactory);
        });
        return cycleFactoryList;
    }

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


    public void inputFixedCycles(KnowledgeLevel knowledgeLevel, TessellationBox<CycleFactory, CycleWorkerGrouping> tessellationBox) {
        Set<WorkProjectSeries> fixedWorkProjectSeries = fixedCycles.getFixedCycles(knowledgeLevel);
        fixedWorkProjectSeries.forEach(lessonCycle -> {
            tessellationBox.add(new CycleTessellatable(lessonCycle));
            lessonCycle.getServiceProducts().forEach(lessonTime -> {
                tessellationBox.assignWorkerGrouping(new CycleWorkerGrouping(lessonTime.getCycleSubspanGroup()), new CycleTessellatable(lessonCycle));
            });
        });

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

        KnowledgeLevel knowledgeLevel = carousel.getKnowledgeLevel();

        WorkProjectSeriesSchema carouselWorkProjectSeriesSchema = courseCache.getCourse(knowledgeLevel, CAROUSEL_WORK_TASK_TYPE);

        if (carouselWorkProjectSeriesSchema == null) return null;

        CarouselCycleFactory carouselCycleFactory = new CarouselCycleFactory(carouselWorkProjectSeriesSchema, carousel, cycleRegistry, queryEngine);
        carouselCycleFactory.setAllocationCostCalculator(this.allocationCalculator);
        this.setConstraintsActive(carouselCycleFactory);
        return carouselCycleFactory;
    }


    public void createIntersectingFactories(KnowledgeLevel serviceProductGroup, List<MultiLayerCycleBox> intersectedCycleBoxList) {
        Set<WorkProjectSeriesSchema> intersectingCourses = getObligatoryCourses(serviceProductGroup, AllocationType.INTERSECTING_COURSES);
        intersectedCycleBoxList.forEach(intersectingCycleBox -> {
        List<CycleFactory> cycleFactories = convertCoursesToCycleFactories(intersectingCourses);
        cycleFactories.forEach(cycleFactory -> cycleFactory.setBoxToConstrainCycle(intersectingCycleBox));
            cycleFactoryRegistry.putBoxWithCycleFactories(intersectingCycleBox, cycleFactories);
        });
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
}




