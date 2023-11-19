package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.AllocationData;
import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxRegistryReadOnly;
import com.futuredyme.Data.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Data.EducationScheduling.Carousel.Optimisation.CarouselElement;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselCycleFactory;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.ServiceProductCycleCache;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.EducationScheduling.School.CourseCache;
import com.futuredyme.Data.EducationScheduling.School.FixedCycles;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CoreTypes.AcademicTypes.CAROUSEL_SERVICE_PRODUCT_TYPE;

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

    public List<CycleFactory> initObligatoryFactories(ServiceCategory serviceProductGroup, AbstractCycleBox box, AllocationType aType) {
        Set<ServiceProductCycleSchema> cours = getObligatoryCourses(serviceProductGroup, aType);
        List<CycleFactory> factoryList = convertCoursesToCycleFactories(cours);
        factoryList.forEach(factory -> {
                    factory.setBoxToConstrainCycle(box);
                }
        );
        cycleFactoryRegistry.putBoxWithCycleFactories(box, factoryList);
        return factoryList;
    }

    @NotNull
    private Set<ServiceProductCycleSchema> getObligatoryCourses(ServiceCategory serviceProductGroup, AllocationType allocationType) {
        Set<ServiceProductCycleSchema> obligatoryCours = courseCache.getObligatoryCourses(serviceProductGroup);
        if (obligatoryCours !=null)
                        return obligatoryCours.stream().filter(course -> course.getAllocationType().equals(allocationType)).collect(Collectors.toSet());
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


    public void inputFixedCycles(ServiceCategory serviceProductGroup, TessellationBox<CycleFactory> academicLevelBox) {
        Set<ServiceProductCycle> fixedServiceProductCycles = fixedCycles.getFixedCycles(serviceProductGroup);
        fixedServiceProductCycles.forEach(lessonCycle -> {
            academicLevelBox.add(lessonCycle);
            lessonCycle.getAllParts().forEach(lessonTime -> {
                academicLevelBox.assignWorkerGrouping(new CycleFactoryWorkerGrouping(lessonTime.getCycleSubpanGroup()), lessonCycle);
            });
        });

    }

/**
 * Parameter 'carousels' must not be empty. All carousels must currently be of the same ServiceProductGroup.
 * */
    public void initCarouselFactories(@NotNull List<Carousel> carousels) {

        if (carousels.isEmpty()) throw new IllegalArgumentException("No carousels in list.");


        ServiceCategory serviceProductGroup = carousels.get(0).getYearGroupProductCategory();

        List<CarouselCycleFactory> carouselCycleFactoryList = carousels.stream().filter(Objects::nonNull).map(this::createCarouselFactory).filter(Objects::nonNull).toList();

        if (carouselCycleFactoryList.isEmpty()) return;

        MultiLayerCycleBox academicLevelBox = cycleBoxRegistryReadOnly.getYearGroupBox(serviceProductGroup);

        carouselCycleFactoryList.forEach(carouselFactory -> carouselFactory.setBoxToConstrainCycle(academicLevelBox));

        cycleFactoryRegistry.putBoxWithCycleFactories(academicLevelBox,  carouselCycleFactoryList.stream().map(carouselFactory -> (CycleFactory) carouselFactory).toList());

        carouselCycleFactoryList.forEach(cycleFactoryRegistry::putCyclesOnCarousel);

    }

    private CarouselCycleFactory createCarouselFactory(Carousel carousel) {

        ServiceCategory serviceProductGroup = carousel.getYearGroupProductCategory();

        ServiceProductCycleSchema carouselServiceProductCycleSchema = courseCache.getCourse(serviceProductGroup, CAROUSEL_SERVICE_PRODUCT_TYPE);

        if (carouselServiceProductCycleSchema == null) return null;

        CarouselCycleFactory carouselCycleFactory = new CarouselCycleFactory(carouselServiceProductCycleSchema, carousel, cycleRegistry, queryEngine);
        carouselCycleFactory.setAllocationCostCalculator(this.allocationCalculator);
        this.setConstraintsActive(carouselCycleFactory);
        return carouselCycleFactory;
    }

    private void coordinateCarouselFactoriesAndCourseSets(Map<Set<CarouselElement<ServiceProductCycleSchema>>, List<CarouselElement<ServiceProductCycleSchema>>> carouselSequenceMap, List<CarouselCycleFactory> cycleFactoryList, ServiceCategory serviceProductGroup) {
        Map<Set<ServiceProductCycleSchema>, List<ServiceProductCycleSchema>> courseSetToCanonicalOrderListMap = carouselSequenceMap.entrySet().stream().collect(Collectors.toMap(CycleFactoryBuilder::unpackCarouselSet, CycleFactoryBuilder::unPackCarouselList));

        Map<Set<ServiceProductCycleSchema>, List<CycleFactory>> courseSetToFactoryMap = courseSetToCanonicalOrderListMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, setListEntry -> this.replaceCoursesWithCycleFactories(setListEntry.getValue(), cycleFactoryList)

        ));
        cycleFactoryRegistry.putAcademicLevelWithElectiveFactoryMap(serviceProductGroup, courseSetToFactoryMap);
    }

    @NotNull
    private static Set<ServiceProductCycleSchema> unpackCarouselSet(Map.Entry<Set<CarouselElement<ServiceProductCycleSchema>>, List<CarouselElement<ServiceProductCycleSchema>>> setListEntry) {
        return setListEntry.getKey().stream().map(CarouselElement::getMappedElement).collect(Collectors.toSet());
    }

    @NotNull
    private static List<ServiceProductCycleSchema> unPackCarouselList(Map.Entry<Set<CarouselElement<ServiceProductCycleSchema>>, List<CarouselElement<ServiceProductCycleSchema>>> setListEntry) {
        return setListEntry.getValue().stream().map(CarouselElement::getMappedElement).toList();
    }

    private List<CycleFactory> replaceCoursesWithCycleFactories(List<ServiceProductCycleSchema> course, List<CarouselCycleFactory> carouselCycleFactoryList) {
        List<CycleFactory> factories = new ArrayList<>();
        for (int i = 0; i < course.size(); i++) {
            ServiceProductCycleSchema serviceProductCycleSchema = course.get(i);
            CarouselCycleFactory carouselCycleFactory = carouselCycleFactoryList.get(i);
            CycleFactory factory = carouselCycleFactory.getFactory(serviceProductCycleSchema);
            factories.add(factory);
        }
        return factories;
    }

    public int computeNumberOfIntersectingBoxes(ServiceCategory serviceProductGroup, List<MultiLayerCycleBox> formGroupBoxes) {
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


    public void createIntersectingFactories(ServiceCategory serviceProductGroup, List<MultiLayerCycleBox> intersectedCycleBoxList) {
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




