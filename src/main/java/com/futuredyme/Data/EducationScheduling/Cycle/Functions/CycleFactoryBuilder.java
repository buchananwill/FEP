package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.EducationScheduling.Course.Course;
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

    public List<CycleFactory> initObligatoryFactories(AcademicLevel academicLevel, AbstractCycleBox box, AllocationType aType) {
        Set<Course> courses = getObligatoryCourses(academicLevel, aType);
        List<CycleFactory> factoryList = convertCoursesToCycleFactories(courses);
        factoryList.forEach(factory -> {
                    factory.setBoxToConstrainCycle(box);
                }
        );
        cycleFactoryRegistry.putBoxWithCycleFactories(box, factoryList);
        return factoryList;
    }

    @NotNull
    private Set<Course> getObligatoryCourses(AcademicLevel academicLevel, AllocationType allocationType) {
        Set<Course> obligatoryCourses = coursePresets.getObligatoryCourses(academicLevel);
        if (obligatoryCourses!=null)
                        return obligatoryCourses.stream().filter(course -> course.getAllocationType().equals(allocationType)).collect(Collectors.toSet());
        else
            return new HashSet<>();
    }

    @NotNull
    private List<CycleFactory> convertCoursesToCycleFactories(Set<Course> courses) {
        List<CycleFactory> cycleFactoryList = courses.stream().map(course -> new CycleFactory(course, cycleRegistry, queryEngine)).toList();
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


    public void inputFixedCycles(AcademicLevel academicLevel, TessellationBox<CycleFactory> academicLevelBox) {
        Set<LessonCycle> fixedLessonCycles = fixedCycles.getFixedCycles(academicLevel);
        fixedLessonCycles.forEach(lessonCycle -> {
            academicLevelBox.add(lessonCycle);
            lessonCycle.getAllLessons().forEach(lessonTime -> {
                academicLevelBox.assignWorkerGrouping(lessonTime, lessonCycle);
            });
        });

    }


    public List<CarouselCycleFactory> initCarouselFactories(AcademicLevel academicLevel, List<List<Course>> electiveChoices) {
        Set<Course> optionalCourses = coursePresets.getOptionalCourses(academicLevel);
        int electivesPerStudent = coursePresets.getElectivesPerStudent(academicLevel);
        electivesPerStudent = Math.min(electivesPerStudent, optionalCourses.size());

        Map<Course, CarouselElement<Course>> courseCarouselElementMap =
                optionalCourses.stream().collect(Collectors.toMap(course -> course, CarouselElement::new));

        List<Set<CarouselElement<Course>>> listOfStudentChoices =
                electiveChoices.stream().map(courses -> courses.stream().map(courseCarouselElementMap::get).collect(Collectors.toSet())).toList();



        LeanElectiveCarouselMatrix<Course> courseElectiveCarouselMatrix =
                new LeanElectiveCarouselMatrix<>(new HashSet<>(courseCarouselElementMap.values()), electivesPerStudent, listOfStudentChoices);

        List<Set<CarouselElement<Course>>> carouselGroupings =
                courseElectiveCarouselMatrix.getCarouselGroupings();

        List<Set<Course>> courseGroupingList =
                carouselGroupings.stream().map(grouping -> grouping.stream().map(CarouselElement::getMappedElement).collect(Collectors.toSet())).toList();

        Map<Set<CarouselElement<Course>>, List<CarouselElement<Course>>> carouselSequenceMap =
                courseElectiveCarouselMatrix.getCarouselSequenceMap();

        List<CarouselCycleFactory> carouselCycleFactoryList =
                courseGroupingList.stream().map(courses -> createCarouselFactory(courses, academicLevel)).toList();

        MultiLayerCycleBox academicLevelBox = cycleBoxRegistryReadOnly.getYearGroupBox(academicLevel);

        carouselCycleFactoryList.forEach(carouselFactory -> carouselFactory.setBoxToConstrainCycle(academicLevelBox));

        cycleFactoryRegistry.putBoxWithCycleFactories(academicLevelBox,  carouselCycleFactoryList.stream().map(carouselFactory -> (CycleFactory) carouselFactory).toList());

        coordinateCarouselFactoriesAndCourseSets(carouselSequenceMap, carouselCycleFactoryList, academicLevel);

        carouselCycleFactoryList.forEach(cycleFactoryRegistry::putCyclesOnCarousel);

        return carouselCycleFactoryList;
    }

    private CarouselCycleFactory createCarouselFactory(Set<Course> courses, AcademicLevel academicLevel) {
        // TODO MAKE THIS PROPERLY DATABASE-LED
        JuddCoursePresets juddCoursePresets = new JuddCoursePresets();

        Course carouselCourse = new CarouselCourseBuilder(academicLevel)
                .setStudentTeacherRatio(juddCoursePresets.getIndependentTutorGroupSize(academicLevel))
                .setLessonTokens(juddCoursePresets.getCarouselLessonAllocation(academicLevel))
                .getCourse();
        Set<CycleFactory> cycleFactorySet = courses.stream()
                .map(course -> new CycleFactory(course, cycleRegistry, queryEngine))
                .collect(Collectors.toSet());
        cycleFactorySet.forEach(this::setConstraintsActive);
        CarouselCycleFactory carouselCycleFactory = new CarouselCycleFactory(carouselCourse, cycleFactorySet, cycleRegistry, queryEngine);
        carouselCycleFactory.setAllocationCostCalculator(this.allocationCalculator);
        return carouselCycleFactory;
    }

    private void coordinateCarouselFactoriesAndCourseSets(Map<Set<CarouselElement<Course>>, List<CarouselElement<Course>>> carouselSequenceMap, List<CarouselCycleFactory> cycleFactoryList, AcademicLevel academicLevel) {
        Map<Set<Course>, List<Course>> courseSetToCanonicalOrderListMap = carouselSequenceMap.entrySet().stream().collect(Collectors.toMap(CycleFactoryBuilder::unpackCarouselSet, CycleFactoryBuilder::unPackCarouselList));

        Map<Set<Course>, List<CycleFactory>> courseSetToFactoryMap = courseSetToCanonicalOrderListMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, setListEntry -> this.replaceCoursesWithCycleFactories(setListEntry.getValue(), cycleFactoryList)

        ));
        cycleFactoryRegistry.putAcademicLevelWithElectiveFactoryMap(academicLevel, courseSetToFactoryMap);
    }

    @NotNull
    private static Set<Course> unpackCarouselSet(Map.Entry<Set<CarouselElement<Course>>, List<CarouselElement<Course>>> setListEntry) {
        return setListEntry.getKey().stream().map(CarouselElement::getMappedElement).collect(Collectors.toSet());
    }

    @NotNull
    private static List<Course> unPackCarouselList(Map.Entry<Set<CarouselElement<Course>>, List<CarouselElement<Course>>> setListEntry) {
        return setListEntry.getValue().stream().map(CarouselElement::getMappedElement).toList();
    }

    private List<CycleFactory> replaceCoursesWithCycleFactories(List<Course> courses, List<CarouselCycleFactory> carouselCycleFactoryList) {
        List<CycleFactory> factories = new ArrayList<>();
        for (int i = 0; i < courses.size(); i++) {
            Course course = courses.get(i);
            CarouselCycleFactory carouselCycleFactory = carouselCycleFactoryList.get(i);
            CycleFactory factory = carouselCycleFactory.getFactory(course);
            factories.add(factory);
        }
        return factories;
    }

    public int computeNumberOfIntersectingBoxes(AcademicLevel academicLevel, List<MultiLayerCycleBox> formGroupBoxes) {
        // Check if there are any intersecting courses.
        HashMap<MultiLayerCycleBox, List<CycleFactory>> boxToFactoriesMap = new HashMap<>();
        Set<Course> intersectingCourses = getObligatoryCourses(academicLevel, AllocationType.INTERSECTING_COURSES);
        if (intersectingCourses.isEmpty()) return 0;

        // Calculate how many boxes are needed at this level.
        int numberOfIndependentBoxes = formGroupBoxes.size();
        List<Integer> permittedIntersectionFactors = coursePresets.getPermittedIntersectionFactors(academicLevel);
        int highestIntersectionFactor = permittedIntersectionFactors.stream()
                .filter(integer -> (numberOfIndependentBoxes % integer == 0))
                .max(Comparator.naturalOrder())
                .orElse(1);
        return numberOfIndependentBoxes / highestIntersectionFactor;
    }


    public void createIntersectingFactories(AcademicLevel academicLevel, List<MultiLayerCycleBox> intersectedCycleBoxList) {
        Set<Course> intersectingCourses = getObligatoryCourses(academicLevel, AllocationType.INTERSECTING_COURSES);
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




