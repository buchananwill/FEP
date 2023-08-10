package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.LessonCycleBox;
import com.futuredyme.Data.HungarianAuction.TaskOffering;
import com.futuredyme.Data.HungarianAuction.TaskSource;
import com.futuredyme.Data.HungarianAuction.Worker;
import com.futuredyme.Data.HungarianAuction.WorkerPool;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Utils.Collatz;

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
    private final List<Integer> auctionTokens = new LinkedList<>();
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
    private int currentSeed;

    private Set<LessonTime> feasibleLessons;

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
        this.currentSeed = Collatz.PRINCIPAL_SEED;
        addToLog("Starting seed: " + this.currentSeed);
        rotateSeed((lessonCycle.id-1));
        addToLog("Lesson Cycle ID: " + lessonCycle.id);
        setRequiredLessons();

    }

    private void addToLog(String string) {
        logCounter++;
        buildLog = buildLog.concat("Log #" + logCounter + " -- " + string + "\n");
    }

    private void setRequiredLessons() {
        List<Integer> lessonsTokens = course.getLessonsTokens();

        auctionTokens.addAll(lessonsTokens);

        if (auctionTokens.isEmpty()) {
            throw new IllegalArgumentException("Required lessons must be at least 1");
        }

        int totalAuctionTokenValue = auctionTokens.stream().mapToInt(Integer::intValue).sum();
        if (totalAuctionTokenValue != course.getPeriodsPerCycle())
            throw new IllegalStateException("Not enough tokens were generated to begin with!");

        addToLog("Auction tokens: " + auctionTokens);
        addToLog("Total periods needed: " + auctionTokens.stream().mapToInt(Integer::intValue).sum());

    }

    public void rotateSeed(int numberOfTimes) {
//            addToLog("Number of rotations: " + numberOfTimes);
        for (int rotation = 0; rotation < numberOfTimes; rotation++) {
            this.currentSeed++;
            if (currentSeed > 1000) currentSeed = 0;
        }
        idealPeriod = timetableQuery.getIdealPeriod(currentSeed);

//            addToLog("Current seed " + currentSeed + " gives phase " + currentPhase + " and ideal period: " + idealPeriod);
    }

    private void checkPreBuildParameters() {
        if (this.auctionTokens.size() == 0) {
            throw new IllegalArgumentException("No period requirement established. Duration of lesson cycle would be 0");
        }
        if (this.timetableQuery == null) {
            throw new IllegalArgumentException("No timetable set - LessonCycle requires timetable context for generation.");
        }
    }

    private boolean proximityFilter(TimetablePeriod candidatePeriod) {
        for (TimetablePeriod allocatedPeriod : lessonCycle.allPeriods
        ) {
            if (timetableQuery.proximityViolation(allocatedPeriod, candidatePeriod, minInterLessonDelta))
                return false;
        }
        return true;
    }

    private void updateFeasibleLessons(Set<LessonTime> availableLessons) {

        feasibleLessons = availableLessons.stream()
                .filter(lessonTime ->
                        lessonTime.streamPeriods().allMatch(this::proximityFilter))
                .collect(Collectors.toSet());

    }

    public TimetablePeriod getIdealPeriod(){
        return idealPeriod;
    }

    /**
     *  The current algorithm used by the token entry auction Buyer interface.
     * **/

    private double avoidTakingTheLastPeriodOnThatDay(LessonTime lessonTime, Set<LessonTime> availableLessons) {
        int cycleDay = lessonTime.getCycleDay();
        long numberOfWorkersLeftThatDay = availableLessons
                .stream()
                .filter(availableWorker -> availableWorker.getCycleDay()==cycleDay)
                .count();
        if (numberOfWorkersLeftThatDay == 1) return 0.1;
        return 0;
    }

    private LessonTime castToLessonTime(Worker<CycleFactory> factoryWorker) {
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
                idealPeriod);
    }




    @Override
    public boolean joinAuction(int tokenSize, WorkerPool<CycleFactory> inventory) {
        for (int token = 0; token < auctionTokens.size(); token++) {
            int currentToken = auctionTokens.get(token);
            if (currentToken==tokenSize) {
                auctionTokens.remove(Integer.valueOf(currentToken));
                auctionEntryCounter++;
                registrySnapshot = cyclesRegistry.getRegistrySnapshot();
                return true;
            }
        }
        return false;
    }

    @Override
    public void receiveWorker(Worker<CycleFactory> worker) {
        LessonTime lessonTime = this.castToLessonTime(worker);
        cyclesRegistry.addLessonToCycle(lessonTime, lessonCycle);
//        TODO Remove the exclusion cache for the CycleFactory??
        exclusionCache.put(
                lessonTime,
                registrySnapshot.getExclusions(this.lessonCycle.getSubject(), lessonTime)
        );

        rotateSeed(1);
        addToLog("Lesson purchased: " + worker);
//            addToLog("Next ideal period: " + idealPeriod);
    }

    @Override
    public List<Integer> getRemainingTokens() {
        return new LinkedList<>(auctionTokens);
    }

    @Override
    public void resetTokens(int tokenSize) {
//            Get the original quota of tokens this size.
        List<Integer> list = course.getLessonsTokens().stream().filter(integer -> integer == tokenSize).toList();

//            Remove any other tokens of this size currently held.
        auctionTokens.removeIf(integer -> integer==tokenSize);

//            Restore the original quota.
        auctionTokens.addAll(list);

        addToLog("Tokens reset: " + tokenSize);
    }

    @Override
    public boolean hasTokensOfSize(int tokenSize) {
        return auctionTokens.stream().anyMatch(integer -> integer.equals(tokenSize));
    }

    @Override
    public int checkFeasibilityCount(WorkerPool<CycleFactory> workerPool, int tokenSize) {
        int lessonsNeededTotal = (int) course.getLessonsTokens().stream().filter(integer -> integer.equals(tokenSize)).count();
        int lessonsPurchasedThisSize = (int) lessonCycle.getAllLessons().stream().filter(lessonTime -> lessonTime.streamPeriods().count() == tokenSize).count();
        int remainingLessonsNeeded = lessonsNeededTotal - lessonsPurchasedThisSize;
        if (remainingLessonsNeeded > 0) {
            Set<LessonTime> lessonTimeSet = workerPool.getAvailableWorkers()
                    .stream()
                    .map(this::castToLessonTime)
                    .collect(Collectors.toSet());
            updateFeasibleLessons(lessonTimeSet);
            return feasibleLessons.size() - remainingLessonsNeeded;
        }
        else return 1;
    }

    @Override
    public List<Worker<CycleFactory>> getEssentialWorkers() {
        return new ArrayList<>(feasibleLessons);
    }

    @Override
    public void recallWorker(Worker<CycleFactory> worker) {
        LessonTime lessonTime = this.castToLessonTime(worker);
        lessonCycle.removeLesson(lessonTime);
        exclusionCache.remove(lessonTime);
        rotateSeed(1);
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
        return new TaskOffering<>(cycleFactoryTask);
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

        if (!feasibleLessons.contains(lessonTime)) return Double.POSITIVE_INFINITY;

        double fee = 0;

        registrySnapshot = cyclesRegistry.getRegistrySnapshot();

        fee += phaseFromIdealPeriod(lessonTime);
        fee += modifyValueWithExclusionIncrease(lessonTime);
        fee += avoidTakingTheLastPeriodOnThatDay(lessonTime, this.feasibleLessons);

        return fee;
    }
}