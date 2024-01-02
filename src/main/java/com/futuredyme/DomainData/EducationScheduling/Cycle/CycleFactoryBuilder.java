package com.futuredyme.DomainData.EducationScheduling.Cycle;

import com.futuredyme.GenericData.CarouselScheduling.Carousel;
import com.futuredyme.GenericData.ServiceScheduling.Schedule;
import com.futuredyme.GenericData.Schema.ServiceProductSeriesSchema;
import com.futuredyme.DomainData.EducationScheduling.AllocationData;
import com.futuredyme.DomainData.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.DomainData.EducationScheduling.Boxes.CycleBoxRegistryReadOnly;
import com.futuredyme.DomainData.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import com.futuredyme.DomainData.EducationScheduling.Carousel.CarouselCycleFactory;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.DomainData.EducationScheduling.School.AllocationType;
import com.futuredyme.DomainData.EducationScheduling.School.CourseCache;
import com.futuredyme.DomainData.EducationScheduling.School.FixedCycles;
import com.futuredyme.GenericData.Scheduling.Functions.TimetableQuery;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.CAROUSEL_SERVICE_PRODUCT_TYPE;

/**
 * Currently responsible for the order in which auctions are added to the stack, on the basis on the token size.
 */

public class CycleFactoryBuilder {
    private final TimetableQuery queryEngine;
    private final ServiceProductCycleCache cycleRegistry;
    private final CourseCache courseCache;
    private final FixedCycles fixedCycles;
    private final CycleFactoryRegistry cycleFactoryRegistry = new CycleFactoryRegistry();
    private final CycleAllocationCalculator allocationCalculator;
    private final CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly;
    private boolean defaultConstraintSetting;

    private Schedule schedule = new Schedule();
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
        Set<ServiceProductSeriesSchema> courses = getObligatoryCourses(knowledgeLevel, aType);
        List<CycleFactory> factoryList = convertCoursesToCycleFactories(courses);
        factoryList.forEach(factory -> {
                    factory.setBoxToConstrainCycle(box);
                }
        );
        cycleFactoryRegistry.putBoxWithCycleFactories(box, factoryList);
        return factoryList;
    }

    @NotNull
    private Set<ServiceProductSeriesSchema> getObligatoryCourses(KnowledgeLevel knowledgeLevel, AllocationType allocationType) {
        Set<ServiceProductSeriesSchema> obligatoryCourses = courseCache.getObligatoryCourses(knowledgeLevel);
        if (obligatoryCourses !=null)
                        return obligatoryCourses.stream().filter(course -> course.getAllocationType().equals(allocationType)).collect(Collectors.toSet());
        else
            return new HashSet<>();
    }

    @NotNull
    private List<CycleFactory> convertCoursesToCycleFactories(Set<ServiceProductSeriesSchema> cours) {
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
        Set<ServiceProductSeries> fixedServiceProductSeries = fixedCycles.getFixedCycles(knowledgeLevel);
        fixedServiceProductSeries.forEach(lessonCycle -> {
            tessellationBox.add(new CycleTessellatable(lessonCycle));
            lessonCycle.getServiceProducts().forEach(lessonTime -> {
                tessellationBox.assignWorkerGrouping(new CycleWorkerGrouping(lessonTime.getCycleSubspanGroup()), new CycleTessellatable(lessonCycle));
            });
        });

    }

/**
 * Parameter 'carousels' must not be empty. All carousels must currently be of the same ServiceProductGroup.
 * */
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

        ServiceProductSeriesSchema carouselServiceProductSeriesSchema = courseCache.getCourse(knowledgeLevel, CAROUSEL_SERVICE_PRODUCT_TYPE);

        if (carouselServiceProductSeriesSchema == null) return null;

        CarouselCycleFactory carouselCycleFactory = new CarouselCycleFactory(carouselServiceProductSeriesSchema, carousel, cycleRegistry, queryEngine);
        carouselCycleFactory.setAllocationCostCalculator(this.allocationCalculator);
        this.setConstraintsActive(carouselCycleFactory);
        return carouselCycleFactory;
    }


    public void createIntersectingFactories(KnowledgeLevel serviceProductGroup, List<MultiLayerCycleBox> intersectedCycleBoxList) {
        Set<ServiceProductSeriesSchema> intersectingCourses = getObligatoryCourses(serviceProductGroup, AllocationType.INTERSECTING_COURSES);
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




