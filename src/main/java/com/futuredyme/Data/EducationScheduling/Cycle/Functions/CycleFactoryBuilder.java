package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductGroup;
import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.AllocationData;
import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxRegistryReadOnly;
import com.futuredyme.Data.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselCourseBuilder;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselElement;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselCycleFactory;
import com.futuredyme.Data.EducationScheduling.Carousel.LeanElectiveCarouselMatrix;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycle;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycleCache;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.EducationScheduling.School.CoursePresets;
import com.futuredyme.Data.EducationScheduling.School.FixedCycles;
import com.futuredyme.Data.Generic.Scheduling.Functions.CycleModel;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Sandbox.JuddCoursePresets;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Currently responsible for the order in which auctions are added to the stack, on the basis on the token size.
 */

public class CycleFactoryBuilder {
    private final TimetableQuery queryEngine;
    private final LessonCycleCache cycleRegistry;
    private final CoursePresets coursePresets;
    private final FixedCycles fixedCycles;
    private final CycleFactoryRegistry cycleFactoryRegistry = new CycleFactoryRegistry();
    private final CycleAllocationCalculator allocationCalculator;
    private final CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly;
    private boolean defaultConstraintSetting;
    private Map<String, Boolean> specificConstraintSettings = new HashMap<>();


    public CycleFactoryBuilder(CycleModel schoolTimetableModel, LessonCycleCache cycleRegistry, CoursePresets coursePresets, FixedCycles fixedCycles, CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly) {
        this.queryEngine = new TimetableQuery(schoolTimetableModel);
        this.cycleRegistry = cycleRegistry;
        this.coursePresets = coursePresets;
        this.fixedCycles = fixedCycles;
        AllocationData allocationData = new AllocationData(cycleRegistry, queryEngine);
        this.cycleBoxRegistryReadOnly = cycleBoxRegistryReadOnly;
        allocationData.setFactoryRegistry(cycleFactoryRegistry)
                .setCoursePresets(coursePresets);
        allocationCalculator = new CycleAllocationCalculator(allocationData);
    }

    public List<CycleFactory> initObligatoryFactories(ServiceProductGroup serviceProductGroup, AbstractCycleBox box, AllocationType aType) {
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
    private Set<ServiceProductCycleSchema> getObligatoryCourses(ServiceProductGroup serviceProductGroup, AllocationType allocationType) {
        Set<ServiceProductCycleSchema> obligatoryCours = coursePresets.getObligatoryCourses(serviceProductGroup);
        if (obligatoryCours !=null)
                        return obligatoryCours.stream().filter(course -> course.getAllocationType().equals(allocationType)).collect(Collectors.toSet());
        else
            return new HashSet<>();
    }

    @NotNull
    private List<CycleFactory> convertCoursesToCycleFactories(Set<ServiceProductCycleSchema> cours) {
        List<CycleFactory> cycleFactoryList = cours.stream().map(course -> new CycleFactory(course, cycleRegistry, queryEngine)).toList();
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


    public void inputFixedCycles(ServiceProductGroup serviceProductGroup, TessellationBox<CycleFactory> academicLevelBox) {
        Set<LessonCycle> fixedLessonCycles = fixedCycles.getFixedCycles(serviceProductGroup);
        fixedLessonCycles.forEach(lessonCycle -> {
            academicLevelBox.add(lessonCycle);
            lessonCycle.getAllLessons().forEach(lessonTime -> {
                academicLevelBox.assignWorkerGrouping(lessonTime, lessonCycle);
            });
        });

    }


    public List<CarouselCycleFactory> initCarouselFactories(ServiceProductGroup serviceProductGroup, List<List<ServiceProductCycleSchema>> electiveChoices) {
        Set<ServiceProductCycleSchema> optionalCours = coursePresets.getOptionalCourses(serviceProductGroup);
        int electivesPerStudent = coursePresets.getElectivesPerStudent(serviceProductGroup);
        electivesPerStudent = Math.min(electivesPerStudent, optionalCours.size());

        Map<ServiceProductCycleSchema, CarouselElement<ServiceProductCycleSchema>> courseCarouselElementMap =
                optionalCours.stream().collect(Collectors.toMap(course -> course, CarouselElement::new));

        List<Set<CarouselElement<ServiceProductCycleSchema>>> listOfStudentChoices =
                electiveChoices.stream().map(courses -> courses.stream().map(courseCarouselElementMap::get).collect(Collectors.toSet())).toList();



        LeanElectiveCarouselMatrix<ServiceProductCycleSchema> courseElectiveCarouselMatrix =
                new LeanElectiveCarouselMatrix<>(new HashSet<>(courseCarouselElementMap.values()), electivesPerStudent, listOfStudentChoices);

        List<Set<CarouselElement<ServiceProductCycleSchema>>> carouselGroupings =
                courseElectiveCarouselMatrix.getCarouselGroupings();

        List<Set<ServiceProductCycleSchema>> courseGroupingList =
                carouselGroupings.stream().map(grouping -> grouping.stream().map(CarouselElement::getMappedElement).collect(Collectors.toSet())).toList();

        Map<Set<CarouselElement<ServiceProductCycleSchema>>, List<CarouselElement<ServiceProductCycleSchema>>> carouselSequenceMap =
                courseElectiveCarouselMatrix.getCarouselSequenceMap();

        List<CarouselCycleFactory> carouselCycleFactoryList =
                courseGroupingList.stream().map(courses -> createCarouselFactory(courses, serviceProductGroup)).toList();

        MultiLayerCycleBox academicLevelBox = cycleBoxRegistryReadOnly.getYearGroupBox(serviceProductGroup);

        carouselCycleFactoryList.forEach(carouselFactory -> carouselFactory.setBoxToConstrainCycle(academicLevelBox));

        cycleFactoryRegistry.putBoxWithCycleFactories(academicLevelBox,  carouselCycleFactoryList.stream().map(carouselFactory -> (CycleFactory) carouselFactory).toList());

        coordinateCarouselFactoriesAndCourseSets(carouselSequenceMap, carouselCycleFactoryList, serviceProductGroup);

        carouselCycleFactoryList.forEach(cycleFactoryRegistry::putCyclesOnCarousel);

        return carouselCycleFactoryList;
    }

    private CarouselCycleFactory createCarouselFactory(Set<ServiceProductCycleSchema> cours, ServiceProductGroup serviceProductGroup) {
        // TODO MAKE THIS PROPERLY DATABASE-LED
        JuddCoursePresets juddCoursePresets = new JuddCoursePresets();

        ServiceProductCycleSchema carouselServiceProductCycleSchema = new CarouselCourseBuilder(serviceProductGroup)
                .setStudentTeacherRatio(juddCoursePresets.getIndependentTutorGroupSize(serviceProductGroup))
                .setLessonTokens(juddCoursePresets.getCarouselLessonAllocation(serviceProductGroup))
                .getCourse();
        Set<CycleFactory> cycleFactorySet = cours.stream()
                .map(course -> new CycleFactory(course, cycleRegistry, queryEngine))
                .collect(Collectors.toSet());
        cycleFactorySet.forEach(this::setConstraintsActive);
        CarouselCycleFactory carouselCycleFactory = new CarouselCycleFactory(carouselServiceProductCycleSchema, cycleFactorySet, cycleRegistry, queryEngine);
        carouselCycleFactory.setAllocationCostCalculator(this.allocationCalculator);
        return carouselCycleFactory;
    }

    private void coordinateCarouselFactoriesAndCourseSets(Map<Set<CarouselElement<ServiceProductCycleSchema>>, List<CarouselElement<ServiceProductCycleSchema>>> carouselSequenceMap, List<CarouselCycleFactory> cycleFactoryList, ServiceProductGroup serviceProductGroup) {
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

    private List<CycleFactory> replaceCoursesWithCycleFactories(List<ServiceProductCycleSchema> cours, List<CarouselCycleFactory> carouselCycleFactoryList) {
        List<CycleFactory> factories = new ArrayList<>();
        for (int i = 0; i < cours.size(); i++) {
            ServiceProductCycleSchema serviceProductCycleSchema = cours.get(i);
            CarouselCycleFactory carouselCycleFactory = carouselCycleFactoryList.get(i);
            CycleFactory factory = carouselCycleFactory.getFactory(serviceProductCycleSchema);
            factories.add(factory);
        }
        return factories;
    }

    public int computeNumberOfIntersectingBoxes(ServiceProductGroup serviceProductGroup, List<MultiLayerCycleBox> formGroupBoxes) {
        // Check if there are any intersecting courses.
        HashMap<MultiLayerCycleBox, List<CycleFactory>> boxToFactoriesMap = new HashMap<>();
        Set<ServiceProductCycleSchema> intersectingCours = getObligatoryCourses(serviceProductGroup, AllocationType.INTERSECTING_COURSES);
        if (intersectingCours.isEmpty()) return 0;

        // Calculate how many boxes are needed at this level.
        int numberOfIndependentBoxes = formGroupBoxes.size();
        List<Integer> permittedIntersectionFactors = coursePresets.getPermittedIntersectionFactors(serviceProductGroup);
        int highestIntersectionFactor = permittedIntersectionFactors.stream()
                .filter(integer -> (numberOfIndependentBoxes % integer == 0))
                .max(Comparator.naturalOrder())
                .orElse(1);
        return numberOfIndependentBoxes / highestIntersectionFactor;
    }


    public void createIntersectingFactories(ServiceProductGroup serviceProductGroup, List<MultiLayerCycleBox> intersectedCycleBoxList) {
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




