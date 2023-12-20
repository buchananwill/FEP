package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.Generic.ServiceScheduling.Schedule;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.AllocationData;
import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxRegistryReadOnly;
import com.futuredyme.Data.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselCycleFactory;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.ServiceProductCycleCache;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.EducationScheduling.School.CourseCache;
import com.futuredyme.Data.EducationScheduling.School.FixedCycles;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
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
        Set<ServiceProductCycleSchema> cours = getObligatoryCourses(knowledgeLevel, aType);
        List<CycleFactory> factoryList = convertCoursesToCycleFactories(cours);
        factoryList.forEach(factory -> {
                    factory.setBoxToConstrainCycle(box);
                }
        );
        cycleFactoryRegistry.putBoxWithCycleFactories(box, factoryList);
        return factoryList;
    }

    @NotNull
    private Set<ServiceProductCycleSchema> getObligatoryCourses(KnowledgeLevel knowledgeLevel, AllocationType allocationType) {
        Set<ServiceProductCycleSchema> obligatoryCourses = courseCache.getObligatoryCourses(knowledgeLevel);
        if (obligatoryCourses !=null)
                        return obligatoryCourses.stream().filter(course -> course.getAllocationType().equals(allocationType)).collect(Collectors.toSet());
        else
            return new HashSet<>();
    }

    @NotNull
    private List<CycleFactory> convertCoursesToCycleFactories(Set<ServiceProductCycleSchema> cours) {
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


    public void inputFixedCycles(KnowledgeLevel serviceProductGroup, TessellationBox<CycleFactory, CycleFactoryWorkerGrouping> academicLevelBox) {
        Set<ServiceProductCycle> fixedServiceProductCycles = fixedCycles.getFixedCycles(serviceProductGroup);
        fixedServiceProductCycles.forEach(lessonCycle -> {
            academicLevelBox.add(lessonCycle);
            lessonCycle.getServiceProducts().forEach(lessonTime -> {
                academicLevelBox.assignWorkerGrouping(new CycleFactoryWorkerGrouping(lessonTime.getCycleSubspanGroup()), lessonCycle);
            });
        });

    }

/**
 * Parameter 'carousels' must not be empty. All carousels must currently be of the same ServiceProductGroup.
 * */
    public void initCarouselFactories(@NotNull List<Carousel> carousels) {

        if (carousels.isEmpty()) throw new IllegalArgumentException("No carousels in list.");


        KnowledgeLevel knowledgeLevel = carousels.get(0).getKnowledgeLevel();

        List<CarouselCycleFactory> carouselCycleFactoryList = carousels.stream().filter(Objects::nonNull).map(this::createCarouselFactory).filter(Objects::nonNull).toList();

        if (carouselCycleFactoryList.isEmpty()) return;

        MultiLayerCycleBox academicLevelBox = cycleBoxRegistryReadOnly.getYearGroupBox(knowledgeLevel);

        carouselCycleFactoryList.forEach(carouselFactory -> carouselFactory.setBoxToConstrainCycle(academicLevelBox));

        cycleFactoryRegistry.putBoxWithCycleFactories(academicLevelBox,  carouselCycleFactoryList.stream().map(carouselFactory -> (CycleFactory) carouselFactory).toList());

        carouselCycleFactoryList.forEach(cycleFactoryRegistry::putCyclesOnCarousel);

    }

    private CarouselCycleFactory createCarouselFactory(Carousel carousel) {

        KnowledgeLevel knowledgeLevel = carousel.getKnowledgeLevel();

        ServiceProductCycleSchema carouselServiceProductCycleSchema = courseCache.getCourse(knowledgeLevel, CAROUSEL_SERVICE_PRODUCT_TYPE);

        if (carouselServiceProductCycleSchema == null) return null;

        CarouselCycleFactory carouselCycleFactory = new CarouselCycleFactory(carouselServiceProductCycleSchema, carousel, cycleRegistry, queryEngine);
        carouselCycleFactory.setAllocationCostCalculator(this.allocationCalculator);
        this.setConstraintsActive(carouselCycleFactory);
        return carouselCycleFactory;
    }

    public int computeNumberOfIntersectingBoxes(KnowledgeLevel serviceProductGroup, List<MultiLayerCycleBox> formGroupBoxes) {
        // Check if there are any intersecting courses.
        HashMap<MultiLayerCycleBox, List<CycleFactory>> boxToFactoriesMap = new HashMap<>();
        Set<ServiceProductCycleSchema> intersectingCours = getObligatoryCourses(serviceProductGroup, AllocationType.INTERSECTING_COURSES);
        if (intersectingCours.isEmpty()) return 0;

        // Calculate how many boxes are needed at this level.
        int numberOfIndependentBoxes = formGroupBoxes.size();
        List<Integer> permittedIntersectionFactors = courseCache.getPermittedIntersectionFactors(serviceProductGroup);
        int highestIntersectionFactor = permittedIntersectionFactors.stream()
                .filter(integer -> (numberOfIndependentBoxes % integer == 0))
                .max(Comparator.naturalOrder())
                .orElse(1);
        return numberOfIndependentBoxes / highestIntersectionFactor;
    }


    public void createIntersectingFactories(KnowledgeLevel serviceProductGroup, List<MultiLayerCycleBox> intersectedCycleBoxList) {
        Set<ServiceProductCycleSchema> intersectingCours = getObligatoryCourses(serviceProductGroup, AllocationType.INTERSECTING_COURSES);
        intersectedCycleBoxList.forEach(intersectingCycleBox -> {
        List<CycleFactory> cycleFactories = convertCoursesToCycleFactories(intersectingCours);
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




