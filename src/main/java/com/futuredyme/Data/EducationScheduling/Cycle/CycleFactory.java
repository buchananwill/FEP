package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.LessonCycleBox;
import com.futuredyme.Data.HungarianAuction.*;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Scheduling.TimetableQuery;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

public class CycleFactory implements TaskSource<CycleFactory> {

    private final LessonCycles cyclesRegistry;

    private LessonCycleBox<Person> boxToContainCycle;
    Map<LessonTime, Set<LessonCycle>> exclusionCache = new HashMap<>();

    private String buildLog = "";
    private final Course course;
    private final LessonCycle lessonCycle;
    private final List<Integer> lessonAllocationTokens = new LinkedList<>();
    private final List<Integer> pendingAllocationTokens = new LinkedList<>();
    private final List<Integer> completedAllocationTokens = new LinkedList<>();
    private TimetableQuery timetableQuery;
    private SubjectConcurrency registrySnapshot;
    private int auctionEntryCounter = 0 ;
    private int logCounter = 0;

    public void setMinInterLessonDelta(Duration minInterLessonDelta) {
        this.minInterLessonDelta = minInterLessonDelta;
    }

    public Duration getMinInterLessonDelta() {
        return minInterLessonDelta;
    }

    private Duration minInterLessonDelta;
    private List<Integer> seedList;

    private final static SubjectSpecificCounters subjectCounters = SubjectSpecificCounters.getInstance();

    private final Map<Integer, WorkerPool<CycleFactory>> mapTokensToWorkerPools = new HashMap<>();

    private TimetablePeriod idealPeriod; // Changes in every round of the auction.

    public CycleFactory(Course course, LessonCycles cyclesRegistry, TimetableQuery queryEngine) {
        this.course = course;
        this.cyclesRegistry = cyclesRegistry;
        addToLog(course.toString());
        this.timetableQuery = queryEngine;
        this.lessonCycle = new LessonCycle(course);
        cyclesRegistry.addCycle(this.lessonCycle);
        registrySnapshot = cyclesRegistry.getRegistrySnapshot();
        this.minInterLessonDelta = Duration.ofHours(12);

        // Initialise seed and rotate to dis-align cycles in the same subject.
        this.seedList = generateSeedList();
        addToLog("Lesson Cycle ID: " + lessonCycle.id);
        setRequiredLessons();

    }

    private List<Integer> generateSeedList() {
        int countLessons = course.getLessonsTokens().size();
        return subjectCounters.allocateNextSubjectSeeds(
                course.getCurriculum().academicSubject(),
                countLessons);
    }

    private void addToLog(String string) {
        logCounter++;
        buildLog = buildLog.concat("Log #" + logCounter + " -- " + string + "\n");
    }

    private void setRequiredLessons() {
        List<Integer> lessonsTokens = course.getLessonsTokens();

        lessonAllocationTokens.addAll(lessonsTokens);

        if (lessonAllocationTokens.isEmpty()) {
            throw new IllegalArgumentException("Required lessons must be at least 1");
        }

        int totalAuctionTokenValue = lessonAllocationTokens.stream().mapToInt(Integer::intValue).sum();
        if (totalAuctionTokenValue != course.getPeriodsPerCycle())
            throw new IllegalStateException("Not enough tokens were generated to begin with!");

        addToLog("Auction tokens: " + lessonAllocationTokens);
        addToLog("Total periods needed: " + lessonAllocationTokens.stream().mapToInt(Integer::intValue).sum());

    }

//    public void rotateSeed(int numberOfTimes) {
////            addToLog("Number of rotations: " + numberOfTimes);
//        for (int rotation = 0; rotation < numberOfTimes; rotation++) {
//            this.currentSeed++;
//            if (currentSeed > 1000) currentSeed = 0;
//        }
//        idealPeriod = timetableQuery.getIdealPeriod(currentSeed);
//
////            addToLog("Current seed " + currentSeed + " gives phase " + currentPhase + " and ideal period: " + idealPeriod);
//    }

    private void checkPreBuildParameters() {
        if (this.lessonAllocationTokens.size() == 0) {
            throw new IllegalArgumentException("No period requirement established. Duration of lesson cycle would be 0");
        }
        if (this.timetableQuery == null) {
            throw new IllegalArgumentException("No timetable set - LessonCycle requires timetable context for generation.");
        }
    }

    private boolean proximityFilter(TimetablePeriod candidatePeriod) {
//        TODO figure out why this is not applying correctly - we landed with 2 english lessons on one day...

        for (TimetablePeriod allocatedPeriod : lessonCycle.allPeriods
        ) {
            if (timetableQuery.proximityViolation(allocatedPeriod, candidatePeriod, minInterLessonDelta))
                return false;
        }
        return true;
    }

    private Set<WorkerGrouping<CycleFactory>> getFeasibleWorkerGroupings(List<WorkerGrouping<CycleFactory>> workerPool) {
        return workerPool
                .stream()
                .filter(this::workerGroupingIsFeasible)
                .collect(Collectors.toSet());
    }

    private boolean workerGroupingIsFeasible(WorkerGrouping<CycleFactory> cycleFactoryWorkerGrouping) {
            LessonTime candidateTime = this.castToLessonTime(cycleFactoryWorkerGrouping);
            return lessonTimeIsFeasible(candidateTime);
    }

    private boolean lessonTimeIsFeasible(LessonTime candidateTime) {
        return candidateTime.streamPeriods().allMatch(this::proximityFilter);
    }

    public TimetablePeriod getIdealPeriod(){
        int lessonsAllocated = lessonCycle.getNumLessons();
        int nextSeed = seedList.get(lessonsAllocated); // For one allocation gets the second list item, etc.
        return timetableQuery.getIdealPeriod(nextSeed);
    }

    /**
     *  The current algorithm used by the token entry auction Buyer interface.
     * **/

    /*
     *
     // Temporarily disabled method.

    private double avoidTakingTheLastPeriodOnThatDay(LessonTime lessonTime) {
        int cycleDay = lessonTime.getCycleDay();
        int tokenSize = lessonTime.length();
        long numberOfWorkersLeftThatDay = getFeasibleWorkerGroupings(tokenSize)
                .stream()
                .map(this::castToLessonTime)
                .filter(availableWorker -> availableWorker.getCycleDay()==cycleDay)
                .count();
        if (numberOfWorkersLeftThatDay == 1) return 0.5;
        return 0;
    }
    */


    private LessonTime castToLessonTime(WorkerGrouping<CycleFactory> factoryWorker) {
        if (factoryWorker instanceof LessonTime)
            return (LessonTime) factoryWorker;
        throw new IllegalArgumentException("Cannot handle workers not of type LessonTime");
    }

    private int modifyValueWithExclusionIncrease(LessonTime prospectiveLessonTime) {

//            int increase = concurrencyQuery.getExclusionIncrease(lessonCycle, lessonTimeBiddable.getElement());

        Set<LessonCycle> prospectiveExclusions = registrySnapshot.getExclusions(
                this.lessonCycle.getSubject(),
                prospectiveLessonTime
        );

        prospectiveExclusions.removeAll(getExistingExclusions());
        return prospectiveExclusions.size();
    }

    private Collection<LessonCycle> getExistingExclusions() {
        return exclusionCache.values().stream().flatMap(Set::stream).collect(Collectors.toSet());
    }

    private double phaseFromIdealPeriod(LessonTime lessonTime) {

        return timetableQuery.getPhaseDifference(
                lessonTime.getTimetablePeriods().get(0),
                getIdealPeriod());
    }




    @Override
    public boolean joinAuction(int tokenSize, WorkerPool<CycleFactory> workerPool) {
        for (int token = 0; token < lessonAllocationTokens.size(); token++) {
            int currentToken = lessonAllocationTokens.get(token);
            if (currentToken==tokenSize) {
                lessonAllocationTokens.remove(Integer.valueOf(currentToken));
                auctionEntryCounter++;
                registrySnapshot = cyclesRegistry.getRegistrySnapshot();
                mapTokensToWorkerPools.put(tokenSize, workerPool);
                return true;
            }
        }
        return false;
    }

    @Override
    public void receiveWorkerGrouping(WorkerGrouping<CycleFactory> workerGrouping) {
        LessonTime lessonTime = this.castToLessonTime(workerGrouping);
        if (boxToContainCycle != null && !lessonTime.fits(boxToContainCycle.getResidual().getShape())) throw new IllegalStateException("Incorrect allocation has occurred.");

        cyclesRegistry.addLessonToCycle(lessonTime, lessonCycle);
//        TODO Remove the exclusion cache for the CycleFactory??
        exclusionCache.put(
                lessonTime,
                registrySnapshot.getExclusions(this.lessonCycle.getSubject(), lessonTime)
        );
        // TODO SORT OUT FIXED CYCLE CREATION TO AVOID BACK DOOR BUGS.
        if (pendingAllocationTokens.contains(lessonTime.getSize())) {
            pendingAllocationTokens.remove((Integer) lessonTime.getSize());
            completedAllocationTokens.add(lessonTime.getSize());
        }
        addToLog("Lesson acquired: " + lessonTime);
//            addToLog("Next ideal period: " + idealPeriod);
    }

    @Override
    public List<Integer> getRemainingTokens() {
        return new LinkedList<>(lessonAllocationTokens);
    }

    @Override
    public void resetTokens(int tokenSize) {
//            Get the original quota of tokens this size.
        List<Integer> list = course.getLessonsTokens().stream().filter(integer -> integer == tokenSize).toList();

//            Remove any other tokens of this size currently held.
        lessonAllocationTokens.removeIf(integer -> integer==tokenSize);

//            Restore the original quota.
        lessonAllocationTokens.addAll(list);

        addToLog("Tokens reset: " + tokenSize);
    }

    @Override
    public boolean hasTokensOfSize(int tokenSize) {
        return lessonAllocationTokens.stream().anyMatch(integer -> integer.equals(tokenSize));
    }

    @Override
    public int getFeasibilitySurplus(List<WorkerGrouping<CycleFactory>> availableGroupings, int tokenSize) {
        // Check number of unallocated lessons.
        int remainingLessonsNeeded = countUnallocatedLessons(tokenSize);

        if (remainingLessonsNeeded > 0) {
            Set<LessonTime> lessonTimeSet = availableGroupings
                    .stream()
                    .map(this::castToLessonTime)
                    .collect(Collectors.toSet());
            Set<WorkerGrouping<CycleFactory>> feasibleWorkers = getFeasibleWorkerGroupings(availableGroupings);
            //
            return feasibleWorkers.size() - remainingLessonsNeeded;
        }
        else return 1;
    }

    private int countUnallocatedLessons(int tokenSize) {
        int workersNeededTotal = (int) course.getLessonsTokens().stream().filter(integer -> integer.equals(tokenSize)).count();
        int workersHiredThisSize = (int) lessonCycle.getAllLessons().stream().filter(lessonTime -> lessonTime.streamPeriods().count() == tokenSize).count();
        return workersNeededTotal - workersHiredThisSize;
    }

    @Override
    public List<Worker<CycleFactory>> getEssentialWorkers(int tokenSize) {
        return null;
    }

    @Override
    public void recallWorkerGrouping(WorkerGrouping<CycleFactory> workerGrouping) {
        LessonTime lessonTime = this.castToLessonTime(workerGrouping);
        lessonCycle.removeLesson(lessonTime);
        exclusionCache.remove(lessonTime);
//            auctionTokens.add(tokenSize);
    }

    @Override
    public boolean hasEnoughWorkersOfSize(int tokenSize) {
        int lessonsAllocatedThisSize = (int) lessonCycle.getAllLessons().stream().filter(lessonTime -> lessonTime.streamPeriods().count() == tokenSize).count();
        int lessonsNeeded;
        lessonsNeeded = (int) course.getLessonsTokens().stream().filter(integer -> integer.equals(tokenSize)).count();
        return lessonsNeeded == lessonsAllocatedThisSize;
    }

    @Override
    public TaskOffering<CycleFactory> getTask() {
        CycleFactory cycleFactoryTask = this;
        int nextAllocationToken = getNextUnallocatedLessonSize();
        return new TaskOffering<>(cycleFactoryTask, nextAllocationToken);
    }

    private int getNextUnallocatedLessonSize() {
        // TODO replace this verbose code with a PriorityQueue of AllocationTokens.
        OptionalInt asInt = lessonAllocationTokens.stream().mapToInt(Integer::intValue).max();
        if (asInt.isEmpty()) throw new IllegalArgumentException("No more lesson allocation tasks needed!");
        int nextLessonToken = asInt.getAsInt();
        lessonAllocationTokens.remove((Integer) nextLessonToken);
        pendingAllocationTokens.add(nextLessonToken);
        return nextLessonToken;
    }

    private int getNextAuctionTokenSize() {
        return lessonAllocationTokens.stream().mapToInt(Integer::intValue).max().getAsInt();
    }


    public LessonCycle build() {
        addToLog("Number of periods in this cycle: " + lessonCycle.stream().count());
        if (course.getPeriodsPerCycle() != lessonCycle.allPeriods.size())
            throw new IllegalStateException(
                    "Cannot build " +
                            this.lessonCycle +
                            " insufficient periods have been allocated."
            );
////            System.out.println(buildLog);

        return this.lessonCycle;
    }

    public List<TimetablePeriod> getAllocatedPeriods() {
        return lessonCycle.getPeriodsList();
    }

    private Comparator<LessonTime> sortConcurrency() {
        return (LessonTime time1, LessonTime time2) -> {
            int time1concurrency = registrySnapshot.getMaxConcurrency(lessonCycle.getSubject(), time1);
            int time2concurrency = registrySnapshot.getMaxConcurrency(lessonCycle.getSubject(), time2);
            return time1concurrency-time2concurrency;
        };
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleFactory cycleFactory)) return false;
        return Objects.equals(lessonCycle, cycleFactory.lessonCycle);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lessonCycle);
    }

    public LessonCycleBox<Person> getBoxToContainCycle() {
        return boxToContainCycle;
    }

    public void setBoxToContainCycle(LessonCycleBox<Person> boxToContainCycle) {
        this.boxToContainCycle = boxToContainCycle;
    }


    public double offerFee(LessonTime lessonTime) {


        if (!lessonTimeIsFeasible(lessonTime)) return Double.POSITIVE_INFINITY;

        double fee = 0;

        registrySnapshot = cyclesRegistry.getRegistrySnapshot();

        fee += phaseFromIdealPeriod(lessonTime);
        fee += modifyValueWithExclusionIncrease(lessonTime);
//        fee += avoidTakingTheLastPeriodOnThatDay(lessonTime);

        return fee;
    }
}