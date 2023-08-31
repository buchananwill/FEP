package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.AllocationData;
import com.futuredyme.Data.EducationScheduling.Cycle.AllocationCostFunctions.AllocationCostFunction;
import com.futuredyme.Data.HungarianAuction.*;
import com.futuredyme.Data.Scheduling.*;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBox;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

public class CycleFactory implements TaskSource<CycleFactory> {

    private final LessonCycleRegistry cyclesRegistry;

    private TessellationBox<TimetablePeriod> boxToConstrainCycle;
//    Map<LessonTime, Set<LessonCycle>> exclusionCache = new HashMap<>();

    private final StringBuilder buildLog = new StringBuilder();
    private final Course course;
    protected final LessonCycle lessonCycle;
    private final List<EntryToken<CycleFactory>> lessonAllocationTokens = new LinkedList<>();
    private final List<EntryToken<CycleFactory>> pendingAllocationTokens = new LinkedList<>();
    private final List<EntryToken<CycleFactory>> completedAllocationTokens = new LinkedList<>();
    private final List<TimetablePeriod> idealPeriods = new LinkedList<>();
    private final List<TimetablePeriod> allocatedIdealPeriods = new LinkedList<>();
    private TimetableQuery timetableQuery;

    private int logCounter = 0;
    private final Set<Domain> allDomains;
    private final Set<Domain> availableDomains = new HashSet<>();
    private final Set<Domain> filledDomains = new HashSet<>();

    public void setMinInterLessonDelta(Duration minInterLessonDelta) {
        this.minInterLessonDelta = minInterLessonDelta;
    }

    public Duration getMinInterLessonDelta() {
        return minInterLessonDelta;
    }

    private Duration minInterLessonDelta;
    private List<Integer> seedList;

    private final static SubjectSpecificCounters subjectCounters = SubjectSpecificCounters.getInstance();

    private final Map<EntryToken, WorkerPool<CycleFactory>> mapTokensToWorkerPools = new HashMap<>();

    @Override
    public String toString() {
        return "CycleFactory{" +
                "lessonCycle=" + lessonCycle.course.getCurriculum() +
                '}';
    }

    public CycleFactory(Course course, LessonCycleRegistry cyclesRegistry, TimetableQuery queryEngine) {
        this.course = course;
        this.cyclesRegistry = cyclesRegistry;
        addToLog(course.toString());
        this.timetableQuery = queryEngine;
        this.lessonCycle = new LessonCycle(course);
        cyclesRegistry.addEntry(this.lessonCycle);

        this.minInterLessonDelta = Duration.ofHours(12);

        // Initialise seed and rotate to dis-align cycles in the same subject.
        setRequiredLessons();
        this.seedList = generateSeedList();
        addToLog("Lesson Cycle ID: " + lessonCycle.id);


        allDomains = DomainDivision.calculateDomains(timetableQuery, queryEngine.getAllPeriods(), minInterLessonDelta);
        availableDomains.addAll(allDomains);
    }

    private List<Integer> generateSeedList() {
        int countLessons =this.lessonAllocationTokens.size();
        return subjectCounters.allocateNextSubjectSeeds(
                course.getCurriculum().academicSubject(),
                countLessons);
    }

    public Course getCourse() {
        return course;
    }

    private void addToLog(String string) {
        logCounter++;
        buildLog.append("Log #")
                .append(logCounter)
                .append(" -- ")
                .append(string)
                .append("\n");
    }

    private void setRequiredLessons() {
        List<EntryToken<CycleFactory>> lessonsTokens = course.getLessonsTokens(this);

        lessonAllocationTokens.addAll(lessonsTokens);

        if (lessonAllocationTokens.isEmpty()) {
            throw new IllegalArgumentException("Required lessons must be at least 1");
        }

        setIdealPeriods(lessonAllocationTokens.stream().map(EntryToken::size).toList());

        int totalAuctionTokenValue = lessonAllocationTokens.stream().mapToInt(EntryToken::size).sum();
        if (totalAuctionTokenValue != course.getPeriodsPerCycle())
            throw new IllegalStateException("Not enough tokens were generated to begin with!");

        addToLog("Auction tokens: " + lessonAllocationTokens);
        addToLog("Total periods needed: " + lessonAllocationTokens.stream().mapToInt(EntryToken::size).sum());


        // increaseSpacingBetweenLessonCyclesWithTwoLessons(lessonsTokens);

    }

    private void setIdealPeriods(List<Integer> lessonAllocationTokens) {
        for (int idealLessonIndex = 0; idealLessonIndex < lessonAllocationTokens.size(); idealLessonIndex++) {
            idealPeriods.add(timetableQuery.getIdealPeriod(idealLessonIndex+this.lessonCycle.id));
        }
    }

    private void increaseSpacingBetweenLessonCyclesWithTwoLessons(List<EntryToken> lessonsTokens) {
        // TODO prevent this from causing impossible allocation searches.
        if (lessonsTokens.size() == 2) {
            long cycleLengthInSeconds = timetableQuery.getCycleLengthInSeconds();
            long minimumDeltaInSeconds = cycleLengthInSeconds/4;
            setMinInterLessonDelta(Duration.ofSeconds(minimumDeltaInSeconds));

        }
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
        return candidateTime.streamPeriods().allMatch(tP ->
                availableDomains.stream().anyMatch(domain -> domain.periodsInThisDomain().contains(tP)));
    }

    public int projectDomainSurplusWithout(LessonTime lessonTime) {
        if (!lessonTimeIsFeasible(lessonTime)) return countAvailableDomainSurplus();
        HashSet<Domain> domains = new HashSet<>(availableDomains);
        Set<TimetablePeriod> prospectiveLostPeriods = lessonTime.streamPeriods().collect(Collectors.toSet());
        domains.removeIf(domain ->
            domain.periodsInThisDomain().containsAll(prospectiveLostPeriods)
        );
        return domains.size() - lessonAllocationTokens.size() - pendingAllocationTokens.size();
        }

    public TimetablePeriod getIdealPeriod(){
        return idealPeriods.get(0);
    }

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

    @Override
    public void receiveWorkerGrouping(WorkerGrouping<CycleFactory> workerGrouping) {
        LessonTime lessonTime = this.castToLessonTime(workerGrouping);
        Set<TimetablePeriod> availablePeriods;
        if (boxToConstrainCycle!=null) {
            availablePeriods = boxToConstrainCycle.getResidual().getShape();
            if (!lessonTime.fits(availablePeriods))
                throw new IllegalStateException("Incorrect allocation has occurred.");
        }
        cyclesRegistry.addLessonToCycle(lessonTime, lessonCycle);

        List<Domain> list = lessonTime.streamPeriods().flatMap(
                        timetablePeriod -> availableDomains.stream().filter(domain -> domain.periodsInThisDomain().contains(timetablePeriod)))
                .toList();
        list.forEach(domain -> {
            availableDomains.remove(domain);
            filledDomains.add(domain);
        });

        // TODO SORT OUT FIXED CYCLE CREATION TO AVOID BACK DOOR BUGS.
        if (pendingAllocationTokens.stream().anyMatch(token -> token.size()==lessonTime.getSize())) {
            EntryToken<CycleFactory> entryToken = pendingAllocationTokens.stream().filter(token -> token.size() == lessonTime.getSize()).findFirst().orElseThrow();
            completedAllocationTokens.add(entryToken);
        }
        addToLog("Lesson acquired: " + lessonTime);
//            addToLog("Next ideal period: " + idealPeriod);

        if (idealPeriods.isEmpty()) throw new IllegalStateException("Run out of ideal periods");
        TimetablePeriod timetablePeriod = idealPeriods.remove(0);
        allocatedIdealPeriods.add(timetablePeriod);


    }

    @Override
    public List<EntryToken<CycleFactory>> getRemainingTokens() {
        return new LinkedList<>(lessonAllocationTokens);
    }

    @Override
    public void resetTokens(int tokenSize) {
//            Get the original quota of tokens this size.
        List<EntryToken<CycleFactory>> list = course.getLessonsTokens(this).stream().filter(token -> token.size() == tokenSize).toList();

//            Remove any other tokens of this size currently held.
        lessonAllocationTokens.removeIf(token -> token.size()==tokenSize);

//            Restore the original quota.
        lessonAllocationTokens.addAll(list);

        addToLog("Tokens reset: " + tokenSize);
    }

    @Override
    public boolean hasTokensOfSize(int tokenSize) {
        return lessonAllocationTokens.stream().anyMatch(token -> token.size()==tokenSize);
    }

    @Override
    public int getRemainingFeasibleWorkers(List<WorkerGrouping<CycleFactory>> availableGroupings, int tokenSize) {
        // Check number of unallocated lessons.
        int remainingLessonsNeeded = countUnallocatedLessons(tokenSize);

        if (remainingLessonsNeeded > 0) {
            Set<WorkerGrouping<CycleFactory>> feasibleWorkers = getFeasibleWorkerGroupings(availableGroupings);
            //
            return feasibleWorkers.size() - remainingLessonsNeeded;
        }
        else return 1;
    }

    public int countAvailableDomainSurplus() {
        return availableDomains.size() - (lessonAllocationTokens.size() + pendingAllocationTokens.size());
    }

    private int countUnallocatedLessons(int tokenSize) {
        int workersNeededTotal = (int) lessonAllocationTokens.stream().filter(token -> token.size() ==tokenSize).count()
                + (int) pendingAllocationTokens.stream().filter(token -> token.size() ==tokenSize).count();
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
        int size = workerGrouping.getSize();
        EntryToken<CycleFactory> cycleFactoryEntryToken = completedAllocationTokens.stream().filter(toke -> toke.size() == size).findFirst().orElseThrow();
        completedAllocationTokens.remove(cycleFactoryEntryToken);
        lessonAllocationTokens.add(cycleFactoryEntryToken);
    }

    @Override
    public boolean hasEnoughWorkersOfSize(int tokenSize) {

        return countUnallocatedLessons(tokenSize) == 0;
    }

    @Override
    public TaskOffering<CycleFactory> getTask() {
        CycleFactory cycleFactoryTask = this;
        EntryToken nextAllocationToken = getNextUnallocatedLessonToken();
        return new TaskOffering<>(cycleFactoryTask, nextAllocationToken);
    }

    @Override
    public int getTaskBandwidth() {
        if (boxToConstrainCycle == null) return 1;
        return boxToConstrainCycle.countBoxIntersections();
    }

    private EntryToken<CycleFactory> getNextUnallocatedLessonToken() {
        // TODO replace this verbose code with a PriorityQueue of AllocationTokens.
        Optional<EntryToken<CycleFactory>> optionalEntryToken = lessonAllocationTokens.stream().max((token1, token2) -> token2.size()-token1.size());
        if (optionalEntryToken.isEmpty()) throw new IllegalArgumentException("No more lesson allocation tasks needed!");
        EntryToken<CycleFactory> nextLessonToken = optionalEntryToken.get();
        lessonAllocationTokens.remove(nextLessonToken);
        pendingAllocationTokens.add(nextLessonToken);
        return nextLessonToken;
    }


    public LessonCycle build() {
        if (this.lessonCycle.isNotBuilt()) {
            addToLog("Number of periods in this cycle: " + lessonCycle.stream().count());
            if (course.getPeriodsPerCycle() != lessonCycle.allPeriods.size())
                throw new IllegalStateException(
                        "Cannot build " +
                                this.lessonCycle +
                                " insufficient periods have been allocated."
                );
////            System.out.println(buildLog);
            this.lessonCycle.setBuildStatus(true);
        }
        return this.lessonCycle;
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

    @Nullable
    public TessellationBox<TimetablePeriod> getBoxConstrainingCycle() {
        return boxToConstrainCycle;
    }

    public CycleFactory setBoxToConstrainCycle(TessellationBox<TimetablePeriod> boxToConstrainCycle) {
        this.boxToConstrainCycle = boxToConstrainCycle;

        return this;
    }


    public double offerFee(LessonTime lessonTime) {
        if (!lessonTimeIsFeasible(lessonTime)) return Double.POSITIVE_INFINITY;

        double fee = 0;

        AllocationData allocationData = new AllocationData(this.cyclesRegistry, this.timetableQuery);

        CycleAllocationCalculator cycleAllocationCalculator = new CycleAllocationCalculator(allocationData);
        List<AllocationCostFunction> allocationCostFunctionList = cycleAllocationCalculator.apply(this);


        for (AllocationCostFunction function : allocationCostFunctionList) {
            fee += function.apply(lessonTime);
        }

        return fee;
    }

    public String getSubjectName() {
        return getCourse().getCurriculum().academicSubject().subjectName();
    }

    public TimetableQuery getTimetableQuery() {
        return timetableQuery;
    }

    public SubjectConcurrency getSubjectConcurrency() {
        return cyclesRegistry.getRegistrySnapshot();
    }
}