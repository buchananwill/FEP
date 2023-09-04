package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Education.AcademicLevel;
import com.futuredyme.Data.EducationScheduling.AllocationData;
import com.futuredyme.Data.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselCourseBuilder;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselElement;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselFactory;
import com.futuredyme.Data.EducationScheduling.Carousel.ElectiveCarouselMatrix;
import com.futuredyme.Data.EducationScheduling.Cycle.*;
import com.futuredyme.Data.EducationScheduling.Boxes.SingleLayerCycleBox;
import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.HungarianAuction.Elements.TaskPool;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerPool;
import com.futuredyme.Data.HungarianAuction.Process.TaskAuctionHouse;
import com.futuredyme.Data.Scheduling.*;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Sandbox.YearGroup;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Currently responsible for the order in which auctions are added to the stack, on the basis on the token size.
 * */

public class SchoolBuilder {
    private final TimetableQuery queryEngine;
    private final LessonCycleRegistry cycleRegistry;
    private final CoursePresets coursePresets;
    private final TaskAuctionHouse<CycleFactory> taskAuctionHouse = new TaskAuctionHouse<>();
    private final Map<TessellationBox<TimetablePeriod>, WorkerPool<CycleFactory>> lessonCycleBoxWorkerPoolMap = new HashMap<>();
    private final FixedCycles fixedCycles;
    private final Map<YearGroup, Map<Set<Course>, List<CycleFactory>>> yearGroupElectiveFactoryMap = new HashMap<>();
    private final FactoryRegistry factoryRegistry = new FactoryRegistry();
    private final AllocationData allocationData;
    private final CycleAllocationCalculator allocationCalculator;
    private final TimetablePeriodDomainFactory domainFactory;
    public static final Duration STANDARD_DOMAIN_SIZE = Duration.of(12, ChronoUnit.HOURS);;

    public SchoolBuilder(ITimetable schoolTimetableModel,
                         LessonCycleRegistry cycleRegistry,
                         CoursePresets coursePresets,
                         FixedCycles fixedCycles) {
        this.queryEngine = new TimetableQuery(schoolTimetableModel);
        this.cycleRegistry = cycleRegistry;
        this.coursePresets = coursePresets;
        this.fixedCycles = fixedCycles;
        allocationData = new AllocationData(cycleRegistry, queryEngine);
        allocationData.setFactoryRegistry(factoryRegistry);
        allocationCalculator = new CycleAllocationCalculator(allocationData);
        domainFactory = new TimetablePeriodDomainFactory(queryEngine);
    }

    public List<CycleFactory> initObligFactories(YearGroup yearGroup, TessellationBox<TimetablePeriod> box, AllocationType aType){

        Set<Course> courses = getObligatoryCourses(yearGroup, aType);

        List<CycleFactory> factoryList = convertCoursesToCycleFactories(courses);

        factoryList.forEach(factory -> factory.setBoxToConstrainCycle(box));
        factoryList.forEach(factoryRegistry::addEntry);

        return factoryList;
    }

    @NotNull
    private Set<Course> getObligatoryCourses(YearGroup yearGroup, AllocationType allocationType) {
        return coursePresets.getObligatoryCourses(yearGroup)
                .stream()
                .filter(course -> course.getAllocationType().equals(allocationType))
                .collect(Collectors.toSet());
    }

    public SingleLayerCycleBox<Student> initSingleLayerCycleBox(){
        return new SingleLayerCycleBox<>(queryEngine.getStartingCapacity());
//        return new SingleLayerCycleBox<>(queryEngine.getStartingCapacity());
    }

    public void addAllocationsToQueue(TessellationBox<TimetablePeriod> boxForCycles, TaskPool<CycleFactory> taskPool) {
        Set<Integer> taskSizesSet = taskPool.getTaskSizesSet();
//        Set<TimetablePeriod> unMappedUnits = boxForCycles.getResidual().getShape();
        Set<TimetablePeriod> unMappedUnits = boxForCycles.getUnMappedUnitsIncludingParents();

        // Set the WorkerPool one time. Add valid WorkerGroupings as you need them.
        WorkerPool<CycleFactory> workerPool = lessonCycleBoxWorkerPoolMap.computeIfAbsent(boxForCycles, k -> new WorkerPool<>(unMappedUnits));

        for (Integer taskSize:taskSizesSet) {

            Set<WorkerGrouping<CycleFactory>> validWorkerGroupings = queryEngine.getLessons(taskSize)
                    .filter(lessonTime -> lessonTime.fits(unMappedUnits))
                    .filter(this::filterExceptionLessonTimes)
                    .map(lessonTime -> (WorkerGrouping<CycleFactory>) lessonTime)
                    .collect(Collectors.toSet());


            workerPool.addValidWorkerGroupings(validWorkerGroupings);
        }

            taskAuctionHouse.openAuctionSeries(workerPool, taskPool);
    }

    private boolean filterExceptionLessonTimes(LessonTime lessonTime) {
        return lessonTime.getSize() != 2
                || !lessonTime.getStartTime().equals(LocalTime.of(10, 25));
    }

    public void callAuctions() {
        Map<LocalTime, String> timerMap = new HashMap<>();
        int runningAuctions = taskAuctionHouse.countRunningAuctions();
        timerMap.put(LocalTime.now(), "Start Auctions: " + runningAuctions);
        while (runningAuctions > 0 ) {
            taskAuctionHouse.callNextAuction();


            runningAuctions--;
            timerMap.put(LocalTime.now(), "Auctions left: " + runningAuctions);
//            taskAuctionHouse.getTaskSourcesFromLastAuction().stream().map(taskSource -> (CycleFactory) taskSource).forEach(CycleFactory::updateDomainAvailability);
//            checkFactoriesHaveDomainSurplus();
            timerMap.put(LocalTime.now(), "Domains updated.");
        }

        StringBuilder callAuctionLog = new StringBuilder();
        List<LocalTime> timesInOrder = timerMap.keySet().stream().sorted(Comparator.naturalOrder()).toList();
        LocalTime previousTimeMarker = timesInOrder.get(0);
        callAuctionLog.append(timerMap.get(previousTimeMarker)).append("\n");
        for (int nextTime = 1; nextTime < timesInOrder.size(); nextTime++) {
            LocalTime nextTimeMarker = timesInOrder.get(nextTime);
            long millis = Duration.between(previousTimeMarker, nextTimeMarker).toMillis();
            callAuctionLog.append(millis).append("ms : ").append(timerMap.get(nextTimeMarker)).append("\n");
            previousTimeMarker = nextTimeMarker;
        }

        System.out.println(callAuctionLog);

    }

    private void checkFactoriesHaveDomainSurplus() {
//        factoryRegistry.getAllEntries().forEach(CycleFactory::updateDomainAvailability);
        factoryRegistry.getAllEntries().stream()
                .filter(factory -> factory.countAvailableDomainSurplus() == 0)
                .toList(); // TODO Needs an action plan eventually.
    }

    @NotNull
    private List<CycleFactory> convertCoursesToCycleFactories(Set<Course> courses) {
        List<CycleFactory> cycleFactoryList = courses.stream()
                .map(course -> new CycleFactory(course, cycleRegistry, queryEngine))
                .toList();
        cycleFactoryList.forEach(cycleFactory -> cycleFactory.setAllocationCostCalculator(allocationCalculator));
        return cycleFactoryList;
    }

    public Set<LessonCycle> getFixedCycles(YearGroup yearGroup) {
        return fixedCycles.getFixedCycles(yearGroup);
    }

    public List<MultiLayerCycleBox<Student>> createFormGroupCycleBoxes(YearGroup key, List<Student> students) {
        int boxCapacity = coursePresets.getIndependentTutorGroupSize(key);
        int numberOfIndependentBoxes = computeNumberOfBoxesNeeded(boxCapacity, students);

        return Stream.generate(this::getMultiLayerCycleBox)
                .limit(numberOfIndependentBoxes)
                .toList();
    }

    private int computeNumberOfBoxesNeeded(int boxCapacity, Collection<Student> students) {
        int numberOfStudents = students.size();
        int integerDivision = numberOfStudents / boxCapacity;
        return numberOfStudents % boxCapacity == 0 ?
                integerDivision : integerDivision +1;
    }

    public Map<MultiLayerCycleBox<Student>, List<CycleFactory>> makeIntersectingCyclesBoxes(YearGroup key, Collection<MultiLayerCycleBox<Student>> lowerLevelBoxes, MultiLayerCycleBox<Student> yearGroupBox) {
        if (lowerLevelBoxes.isEmpty()) throw new IllegalArgumentException("Cannot make intersecting boxes without lower level ones: " + lowerLevelBoxes);

        // Check if there are any intersecting courses.
        HashMap<MultiLayerCycleBox<Student>, List<CycleFactory>> boxToFactoriesMap = new HashMap<>();
        Set<Course> partiallyIntersectingCourses = getObligatoryCourses(key, AllocationType.PARTIAL_INTERSECTION);
        if (partiallyIntersectingCourses.isEmpty()) return boxToFactoriesMap;

        // Calculate how many boxes are needed at this level.
        int numberOfIndependentBoxes = lowerLevelBoxes.size();
        List<Integer> permittedIntersectionFactors = coursePresets.getPermittedIntersectionFactors(key);
        int highestIntersectionFactor = permittedIntersectionFactors.stream()
                .filter(integer -> (numberOfIndependentBoxes % integer == 0))
                .max(Comparator.naturalOrder())
                .orElse(1);
        int numberOfPartIntersectBoxes = numberOfIndependentBoxes / highestIntersectionFactor;
        LinkedList<MultiLayerCycleBox<Student>> formGroupBoxes = new LinkedList<>(lowerLevelBoxes);

        // Divide the form group boxes amongst the intersecting ones.
        for (int i = 0; i < numberOfPartIntersectBoxes; i++) {
            MultiLayerCycleBox<Student> intersectingYearGroupBox = new MultiLayerCycleBox<>(domainFactory.createDomains(STANDARD_DOMAIN_SIZE));
            yearGroupBox.alignBox(intersectingYearGroupBox);
            List<CycleFactory> cycleFactories = convertCoursesToCycleFactories(partiallyIntersectingCourses);
            for (int j = 0; j < highestIntersectionFactor; j++) {
                if (formGroupBoxes.isEmpty()) break;
                boolean aligned = intersectingYearGroupBox.alignBox(formGroupBoxes.poll());
            }
            cycleFactories.forEach(cycleFactory -> cycleFactory.setBoxToConstrainCycle(intersectingYearGroupBox));
            boxToFactoriesMap.put(intersectingYearGroupBox, cycleFactories);
        }
        return boxToFactoriesMap;

    }

    public List<CarouselFactory> initCarouselFactories(YearGroup yearGroup, List<Set<Course>> electiveChoices) {
        Set<Course> optionalCourses = coursePresets.getOptionalCourses(yearGroup);
        int electivesPerStudent = coursePresets.getElectivesPerStudent(yearGroup);

        Map<Course, CarouselElement<Course>> courseCarouselElementMap = optionalCourses.stream()
                .collect(Collectors.toMap(
                        course -> course,
                        CarouselElement::new
                ));

        List<Set<CarouselElement<Course>>> list = electiveChoices.stream().map(
                courses -> courses.stream().map(courseCarouselElementMap::get).collect(Collectors.toSet())
        ).toList();

        ElectiveCarouselMatrix<Course> courseElectiveCarouselMatrix = new ElectiveCarouselMatrix<>(
                new HashSet<>(courseCarouselElementMap.values()),
                electivesPerStudent,
                list);

        List<Set<CarouselElement<Course>>> carouselGroupings = courseElectiveCarouselMatrix.getCarouselGroupings();

        List<Set<Course>> courseGroupingList = carouselGroupings.stream().map(
                grouping -> grouping.stream().map(CarouselElement::getMappedElement).collect(Collectors.toSet())
        ).toList();

        Map<Set<CarouselElement<Course>>, List<CarouselElement<Course>>> carouselSequenceMap = courseElectiveCarouselMatrix.getCarouselSequenceMap();

        List<CarouselFactory> cycleFactoryList = courseGroupingList.stream().map(courses -> getCarouselFactory(courses, yearGroup)).toList();

        coordinateCarouselFactoriesAndCourseSets(carouselSequenceMap, cycleFactoryList, yearGroup);

        return cycleFactoryList;
    }

    private void coordinateCarouselFactoriesAndCourseSets(Map<Set<CarouselElement<Course>>, List<CarouselElement<Course>>> carouselSequenceMap, List<CarouselFactory> cycleFactoryList, YearGroup yearGroup) {
        Map<Set<Course>, List<Course>> collect = carouselSequenceMap.entrySet()
                .stream()
                .collect(Collectors.toMap(SchoolBuilder::unpackCarouselSet, SchoolBuilder::unPackCarouselList));

        Map<Set<Course>, List<CycleFactory>> courseSetToFactoryMap = collect.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                setListEntry -> this.replaceCoursesWithCycleFactories(setListEntry.getValue(), cycleFactoryList)

        ));
        yearGroupElectiveFactoryMap.put(yearGroup, courseSetToFactoryMap);
    }

    private List<CycleFactory> replaceCoursesWithCycleFactories(List<Course> courses, List<CarouselFactory> carouselFactoryList) {
        List<CycleFactory> factories = new ArrayList<>();
        for (int i = 0; i < courses.size(); i++) {
            Course course = courses.get(i);
            CarouselFactory carouselFactory = carouselFactoryList.get(i);
            CycleFactory factory = carouselFactory.getFactory(course);
            factories.add(factory);
        }
        factories.forEach(factoryRegistry::addEntry);

        return factories;
    }

    @NotNull
    private static List<Course> unPackCarouselList(Map.Entry<Set<CarouselElement<Course>>, List<CarouselElement<Course>>> setListEntry) {
        return setListEntry.getValue().stream().map(CarouselElement::getMappedElement).toList();
    }

    @NotNull
    private static Set<Course> unpackCarouselSet(Map.Entry<Set<CarouselElement<Course>>, List<CarouselElement<Course>>> setListEntry) {
        return setListEntry.getKey().stream().map(CarouselElement::getMappedElement).collect(Collectors.toSet());
    }

    private CarouselFactory getCarouselFactory(Set<Course> courses, YearGroup yearGroup) {

        AcademicLevel academicLevel = coursePresets.getAcademicLevel(yearGroup);
        Course carouselCourse = new CarouselCourseBuilder(academicLevel)
                .setStudentTeacherRatio(coursePresets.getIndependentTutorGroupSize(yearGroup))
                .setLessonTokens(coursePresets.getElectiveLessonAllocation(yearGroup))
                .getCourse();

        Set<CycleFactory> cycleFactorySet = courses.stream().map(course -> new CycleFactory(course, cycleRegistry, queryEngine)).collect(Collectors.toSet());

        return new CarouselFactory(carouselCourse, cycleFactorySet, cycleRegistry, queryEngine);
    }

    public List<LessonCycle> getCyclesFromCarousel(YearGroup currentYearGroup, Set<Course> electives) {
        return yearGroupElectiveFactoryMap.get(currentYearGroup).get(electives).stream().map(CycleFactory::build).toList();

    }

    public MultiLayerCycleBox<Student> getMultiLayerCycleBox() {
        return new MultiLayerCycleBox<Student>(domainFactory.createDomains(STANDARD_DOMAIN_SIZE));
    }
}




