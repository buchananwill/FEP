package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Education.AcademicLevel;
import com.futuredyme.Data.EducationScheduling.AllocationData;
import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxRegistryReadOnly;
import com.futuredyme.Data.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselCourseBuilder;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselElement;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselFactory;
import com.futuredyme.Data.EducationScheduling.Carousel.ElectiveCarouselMatrix;
import com.futuredyme.Data.EducationScheduling.Cycle.*;
import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.HungarianAuction.Elements.TaskPool;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerPool;
import com.futuredyme.Data.HungarianAuction.Process.TaskAuctionHouse;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Data.Scheduling.*;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Development.TimerLogger;
import com.futuredyme.Sandbox.YearGroup;
import org.jetbrains.annotations.NotNull;

import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Currently responsible for the order in which auctions are added to the stack, on the basis on the token size.
 */

public class CycleFactoryBuilder {
    private final TimetableQuery queryEngine;
    private final LessonCycleRegistry cycleRegistry;
    private final CoursePresets coursePresets;
    private final TaskAuctionHouse<CycleFactory> taskAuctionHouse = new TaskAuctionHouse<>();
    private final Map<TessellationBox<TimetablePeriod>, WorkerPool<CycleFactory>> lessonCycleBoxWorkerPoolMap = new HashMap<>();
    private final FixedCycles fixedCycles;
    private final Map<YearGroup, Map<Set<Course>, List<CycleFactory>>> yearGroupElectiveFactoryMap = new HashMap<>();
    private final CycleFactoryRegistry cycleFactoryRegistry = new CycleFactoryRegistry();
    private final AllocationData allocationData;
    private final CycleAllocationCalculator allocationCalculator;
    private final CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly;


    public CycleFactoryBuilder(ITimetable schoolTimetableModel, LessonCycleRegistry cycleRegistry, CoursePresets coursePresets, FixedCycles fixedCycles, CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly) {
        this.queryEngine = new TimetableQuery(schoolTimetableModel);
        this.cycleRegistry = cycleRegistry;
        this.coursePresets = coursePresets;
        this.fixedCycles = fixedCycles;
        allocationData = new AllocationData(cycleRegistry, queryEngine);
        this.cycleBoxRegistryReadOnly = cycleBoxRegistryReadOnly;
        allocationData.setFactoryRegistry(cycleFactoryRegistry);
        allocationCalculator = new CycleAllocationCalculator(allocationData);
    }

    public List<CycleFactory> initObligatoryFactories(YearGroup yearGroup, AbstractCycleBox<Student> box, AllocationType aType) {
        Set<Course> courses = getObligatoryCourses(yearGroup, aType);
        List<CycleFactory> factoryList = convertCoursesToCycleFactories(courses);
        factoryList.forEach(factory -> {
                    factory.setBoxToConstrainCycle(box);
                    cycleFactoryRegistry.putBoxWithCycleFactories(box, factoryList);
                }
        );
        return factoryList;
    }

    @NotNull
    private Set<Course> getObligatoryCourses(YearGroup yearGroup, AllocationType allocationType) {
        return coursePresets.getObligatoryCourses(yearGroup).stream().filter(course -> course.getAllocationType().equals(allocationType)).collect(Collectors.toSet());
    }

    @NotNull
    private List<CycleFactory> convertCoursesToCycleFactories(Set<Course> courses) {
        List<CycleFactory> cycleFactoryList = courses.stream().map(course -> new CycleFactory(course, cycleRegistry, queryEngine)).toList();
        cycleFactoryList.forEach(cycleFactory -> {
            cycleFactory.setAllocationCostCalculator(allocationCalculator);
        });
        return cycleFactoryList;
    }

    public void addAllocationsToQueue(TessellationBox<TimetablePeriod> boxForCycles, TaskPool<CycleFactory> taskPool) {
        Set<Integer> taskSizesSet = taskPool.getTaskSizesSet();
//        Set<TimetablePeriod> unMappedUnits = boxForCycles.getResidual().getShape();
        Set<TimetablePeriod> unMappedUnits = boxForCycles.getUnMappedUnitsIncludingParents();

        // Set the WorkerPool one time. Add valid WorkerGroupings as you need them.
        WorkerPool<CycleFactory> workerPool = lessonCycleBoxWorkerPoolMap.computeIfAbsent(boxForCycles, k -> new WorkerPool<>(unMappedUnits));

        for (Integer taskSize : taskSizesSet) {
            Set<WorkerGrouping<CycleFactory>> validWorkerGroupings = queryEngine.getLessons(taskSize).filter(lessonTime -> lessonTime.fits(unMappedUnits)).filter(this::filterExceptionLessonTimes).map(lessonTime -> (WorkerGrouping<CycleFactory>) lessonTime).collect(Collectors.toSet());
            workerPool.addValidWorkerGroupings(validWorkerGroupings);
        }
        taskAuctionHouse.openAuctionSeries(workerPool, taskPool);
    }

    public void callAuctions() {
        TimerLogger timerLogger = new TimerLogger();
        int runningAuctions = taskAuctionHouse.countRunningAuctions();

        timerLogger.log("Start Auctions: " + runningAuctions);

        while (runningAuctions > 0) {
            taskAuctionHouse.callNextAuction();
            runningAuctions--;
            timerLogger.log("Auctions left: " + runningAuctions);
            timerLogger.log("Domains updated.");
        }

        timerLogger.printLog();
    }

    private boolean filterExceptionLessonTimes(LessonTime lessonTime) {
        return lessonTime.getSize() != 2 || !lessonTime.getStartTime().equals(LocalTime.of(10, 25));
    }



    public void inputFixedCycles(YearGroup yearGroup, TessellationBox<TimetablePeriod> yearGroupBox) {
        Set<LessonCycle> fixedLessonCycles = fixedCycles.getFixedCycles(yearGroup);
        fixedLessonCycles.forEach(lessonCycle -> {
            yearGroupBox.add(lessonCycle);
            lessonCycle.getAllLessons().forEach(lessonTime -> {
                yearGroupBox.assignSubDomain(lessonTime, lessonCycle);
            });
        });

    }


    public List<CarouselFactory> initCarouselFactories(YearGroup yearGroup, List<Set<Course>> electiveChoices) {
        Set<Course> optionalCourses = coursePresets.getOptionalCourses(yearGroup);
        int electivesPerStudent = coursePresets.getElectivesPerStudent(yearGroup);

        Map<Course, CarouselElement<Course>> courseCarouselElementMap =
                optionalCourses.stream().collect(Collectors.toMap(course -> course, CarouselElement::new));

        List<Set<CarouselElement<Course>>> list =
                electiveChoices.stream().map(courses -> courses.stream().map(courseCarouselElementMap::get).collect(Collectors.toSet())).toList();

        ElectiveCarouselMatrix<Course> courseElectiveCarouselMatrix =
                new ElectiveCarouselMatrix<>(new HashSet<>(courseCarouselElementMap.values()), electivesPerStudent, list);

        List<Set<CarouselElement<Course>>> carouselGroupings =
                courseElectiveCarouselMatrix.getCarouselGroupings();

        List<Set<Course>> courseGroupingList =
                carouselGroupings.stream().map(grouping -> grouping.stream().map(CarouselElement::getMappedElement).collect(Collectors.toSet())).toList();

        Map<Set<CarouselElement<Course>>, List<CarouselElement<Course>>> carouselSequenceMap =
                courseElectiveCarouselMatrix.getCarouselSequenceMap();

        List<CarouselFactory> carouselFactoryList =
                courseGroupingList.stream().map(courses -> createCarouselFactory(courses, yearGroup)).toList();

        MultiLayerCycleBox<Student> yearGroupBox = cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup);

        cycleFactoryRegistry.putBoxWithCycleFactories(yearGroupBox,  carouselFactoryList);

        coordinateCarouselFactoriesAndCourseSets(carouselSequenceMap, carouselFactoryList, yearGroup);

        return carouselFactoryList;
    }

    private CarouselFactory createCarouselFactory(Set<Course> courses, YearGroup yearGroup) {
        AcademicLevel academicLevel = coursePresets.getAcademicLevel(yearGroup);
        Course carouselCourse = new CarouselCourseBuilder(academicLevel)
                .setStudentTeacherRatio(coursePresets.getIndependentTutorGroupSize(yearGroup))
                .setLessonTokens(coursePresets.getElectiveLessonAllocation(yearGroup))
                .getCourse();
        Set<CycleFactory> cycleFactorySet = courses.stream()
                .map(course -> new CycleFactory(course, cycleRegistry, queryEngine))
                .collect(Collectors.toSet());
        CarouselFactory carouselFactory = new CarouselFactory(carouselCourse, cycleFactorySet, cycleRegistry, queryEngine);
        carouselFactory.setAllocationCostCalculator(this.allocationCalculator);
        return carouselFactory;
    }

    private void coordinateCarouselFactoriesAndCourseSets(Map<Set<CarouselElement<Course>>, List<CarouselElement<Course>>> carouselSequenceMap, List<CarouselFactory> cycleFactoryList, YearGroup yearGroup) {
        Map<Set<Course>, List<Course>> collect = carouselSequenceMap.entrySet().stream().collect(Collectors.toMap(CycleFactoryBuilder::unpackCarouselSet, CycleFactoryBuilder::unPackCarouselList));

        Map<Set<Course>, List<CycleFactory>> courseSetToFactoryMap = collect.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, setListEntry -> this.replaceCoursesWithCycleFactories(setListEntry.getValue(), cycleFactoryList)

        ));
        yearGroupElectiveFactoryMap.put(yearGroup, courseSetToFactoryMap);
    }

    @NotNull
    private static Set<Course> unpackCarouselSet(Map.Entry<Set<CarouselElement<Course>>, List<CarouselElement<Course>>> setListEntry) {
        return setListEntry.getKey().stream().map(CarouselElement::getMappedElement).collect(Collectors.toSet());
    }

    @NotNull
    private static List<Course> unPackCarouselList(Map.Entry<Set<CarouselElement<Course>>, List<CarouselElement<Course>>> setListEntry) {
        return setListEntry.getValue().stream().map(CarouselElement::getMappedElement).toList();
    }

    private List<CycleFactory> replaceCoursesWithCycleFactories(List<Course> courses, List<CarouselFactory> carouselFactoryList) {
        List<CycleFactory> factories = new ArrayList<>();
        for (int i = 0; i < courses.size(); i++) {
            Course course = courses.get(i);
            CarouselFactory carouselFactory = carouselFactoryList.get(i);
            CycleFactory factory = carouselFactory.getFactory(course);
            factories.add(factory);
        }
        return factories;
    }
    public List<LessonCycle> getCyclesFromCarousel(YearGroup currentYearGroup, Set<Course> electives) {
        return yearGroupElectiveFactoryMap.get(currentYearGroup).get(electives).stream().map(CycleFactory::build).toList();

    }

    public int computeNumberOfIntersectingBoxes(YearGroup yearGroup, List<MultiLayerCycleBox<Student>> formGroupBoxes) {
        // Check if there are any intersecting courses.
        HashMap<MultiLayerCycleBox<Student>, List<CycleFactory>> boxToFactoriesMap = new HashMap<>();
        Set<Course> intersectingCourses = getObligatoryCourses(yearGroup, AllocationType.INTERSECTING_COURSES);
        if (intersectingCourses.isEmpty()) return 0;

        // Calculate how many boxes are needed at this level.
        int numberOfIndependentBoxes = formGroupBoxes.size();
        List<Integer> permittedIntersectionFactors = coursePresets.getPermittedIntersectionFactors(yearGroup);
        int highestIntersectionFactor = permittedIntersectionFactors.stream()
                .filter(integer -> (numberOfIndependentBoxes % integer == 0))
                .max(Comparator.naturalOrder())
                .orElse(1);
        return numberOfIndependentBoxes / highestIntersectionFactor;
    }


    public void createIntersectingFactories(YearGroup yearGroup, List<MultiLayerCycleBox<Student>> intersectedCycleBoxList) {
        Set<Course> intersectingCourses = getObligatoryCourses(yearGroup, AllocationType.INTERSECTING_COURSES);
        intersectedCycleBoxList.forEach(intersectingCycleBox -> {
        List<CycleFactory> cycleFactories = convertCoursesToCycleFactories(intersectingCourses);
        cycleFactories.forEach(cycleFactory -> cycleFactory.setBoxToConstrainCycle(intersectingCycleBox));
            cycleFactoryRegistry.putBoxWithCycleFactories(intersectingCycleBox, cycleFactories);
        });
    }

    public CycleFactoryRegistryReadOnly getCycleFactoryRegistry() {
        return this.cycleFactoryRegistry;
    }


}




