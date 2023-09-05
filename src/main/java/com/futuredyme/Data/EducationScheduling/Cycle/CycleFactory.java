package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.Tessellation.Domain;
import com.futuredyme.Data.EducationScheduling.Cycle.AllocationCostFunctions.AllocationCostFunction;
import com.futuredyme.Data.HungarianAuction.Elements.*;
import com.futuredyme.Data.Scheduling.*;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Data.Tessellation.Observer;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

public class CycleFactory implements TaskSource<CycleFactory>, Observer {

    private final static SubjectSpecificCounters subjectCounters = SubjectSpecificCounters.getInstance();
    protected final LessonCycle lessonCycle;
    private final LessonCycleRegistry cyclesRegistry;
    private final StringBuilder buildLog = new StringBuilder();
    private final Course course;
    private final List<EntryToken<CycleFactory>> lessonAllocationTokens = new LinkedList<>();
    private final List<EntryToken<CycleFactory>> pendingAllocationTokens = new LinkedList<>();
    private final List<EntryToken<CycleFactory>> completedAllocationTokens = new LinkedList<>();
    private final List<TimetablePeriod> idealPeriods = new LinkedList<>();
    private final List<TimetablePeriod> allocatedIdealPeriods = new LinkedList<>();
    private final Set<Domain<TimetablePeriod>> unusedDomains = new HashSet<>();
    private final Map<LessonTime, Set<Domain<TimetablePeriod>>> usedDomainMap = new HashMap<>();
    private Set<TimetablePeriod> unMappedPeriodCache;

    private final Map<EntryToken<CycleFactory>, WorkerPool<CycleFactory>> mapTokensToWorkerPools = new HashMap<>();
    private TessellationBox<TimetablePeriod> boxToConstrainCycle;
    private TimetableQuery timetableQuery;
    private int logCounter = 0;
    private Duration minInterLessonDelta;
    private List<Integer> seedList;
    private CycleAllocationCalculator allocationCostCalculator;
    private List<AllocationCostFunction> allocationCostFunctionList;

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

    private List<Integer> generateSeedList() {
        int countLessons =this.lessonAllocationTokens.size();
        return subjectCounters.allocateNextSubjectSeeds(
                course.getCurriculum().academicSubject(),
                countLessons);
    }

    private void setIdealPeriods(List<Integer> lessonAllocationTokens) {
        for (int idealLessonIndex = 0; idealLessonIndex < lessonAllocationTokens.size(); idealLessonIndex++) {
            idealPeriods.add(timetableQuery.getIdealPeriod(idealLessonIndex+this.lessonCycle.id));
        }
    }

    public Duration getMinInterLessonDelta() {
        return minInterLessonDelta;
    }

    public void setMinInterLessonDelta(Duration minInterLessonDelta) {
        this.minInterLessonDelta = minInterLessonDelta;
    }

    private void increaseSpacingBetweenLessonCyclesWithTwoLessons(List<EntryToken> lessonsTokens) {
        // TODO prevent this from causing impossible allocation searches.
        if (lessonsTokens.size() == 2) {
            long cycleLengthInSeconds = timetableQuery.getCycleLengthInSeconds();
            long minimumDeltaInSeconds = cycleLengthInSeconds/4;
            setMinInterLessonDelta(Duration.ofSeconds(minimumDeltaInSeconds));

        }
    }

    public int projectDomainSurplusWithout(LessonTime lessonTime) {
        if (!lessonTimeIsFeasible(lessonTime)) return countAvailableDomainSurplus();
        if (unMappedPeriodCache==null || unMappedPeriodCache.isEmpty()) updateUnMappedPeriodCache();
        Set<TimetablePeriod> timetablePeriods = new HashSet<>(unMappedPeriodCache);

        HashSet<Domain<TimetablePeriod>> remainingDomains = new HashSet<>(unusedDomains);
        Set<TimetablePeriod> prospectiveLostPeriods = lessonTime.streamPeriods().collect(Collectors.toSet());
        timetablePeriods.removeAll(prospectiveLostPeriods);
        remainingDomains.removeIf(domain -> domain.unitsInThisDomain().stream().noneMatch(timetablePeriods::contains));
        return remainingDomains.size() - lessonAllocationTokens.size() - pendingAllocationTokens.size();
        }

    private boolean lessonTimeIsFeasible(LessonTime candidateTime) {
        return candidateTime.streamPeriods().allMatch(tP ->
                unusedDomains.stream().anyMatch(domain -> domain.unitsInThisDomain().contains(tP)));
    }

    public int countAvailableDomainSurplus() {

        return unusedDomains.size() - (lessonAllocationTokens.size() + pendingAllocationTokens.size());
    }

    public void updateDomainAvailability(LessonTime acquiredLessonTime) {
        if (boxToConstrainCycle==null) {
//            throw new IllegalArgumentException("Cannot update domains without constraining box");
//            System.out.println("No box with domains to update");
            return;
        }
        Set<Domain<TimetablePeriod>> domainsUsed = boxToConstrainCycle.getDomains(acquiredLessonTime);
        unusedDomains.removeAll(domainsUsed);
        usedDomainMap.put(acquiredLessonTime, domainsUsed);
    }

    public TimetablePeriod getIdealPeriod(){
        return idealPeriods.get(0);
    }

    @Override
    public void receiveWorkerGrouping(WorkerGrouping<CycleFactory> workerGrouping) {
        LessonTime lessonTime = this.castToLessonTime(workerGrouping);
        Set<TimetablePeriod> availablePeriods;
        if (boxToConstrainCycle!=null) {
            availablePeriods = boxToConstrainCycle.getUnMappedUnitsThisLevel();
//      TODO  If this lesson time doesn't fit in the box - probably means this is a carousel. Need to handle this more elegantly though!
            if (lessonTime.fits(availablePeriods)) {
//                throw new IllegalStateException("Incorrect allocation has occurred.");
                boxToConstrainCycle.clearCache();
                boxToConstrainCycle.assignSubDomain(lessonTime, this.lessonCycle);
            }
        }
        cyclesRegistry.addLessonToCycle(lessonTime, lessonCycle);
        updateDomainAvailability(lessonTime);

        // TODO SORT OUT FIXED CYCLE CREATION TO AVOID BACK DOOR BUGS.
        if (pendingAllocationTokens.stream().anyMatch(token -> token.size()==lessonTime.getSize())) {
            EntryToken<CycleFactory> entryToken = pendingAllocationTokens.stream().filter(token -> token.size() == lessonTime.getSize()).findFirst().orElseThrow();
            pendingAllocationTokens.remove(entryToken);
            completedAllocationTokens.add(entryToken);
        }
        addToLog("Lesson acquired: " + lessonTime);
//            addToLog("Next ideal period: " + idealPeriod);

        if (idealPeriods.isEmpty()) throw new IllegalStateException("Run out of ideal periods");
        TimetablePeriod timetablePeriod = idealPeriods.remove(0);
        allocatedIdealPeriods.add(timetablePeriod);


    }

    private LessonTime castToLessonTime(WorkerGrouping<CycleFactory> factoryWorker) {
        if (factoryWorker instanceof LessonTime)
            return (LessonTime) factoryWorker;
        throw new IllegalArgumentException("Cannot handle workers not of type LessonTime");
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

    private int countUnallocatedLessons(int tokenSize) {
        int workersNeededTotal = (int) lessonAllocationTokens.stream().filter(token -> token.size() ==tokenSize).count()
                + (int) pendingAllocationTokens.stream().filter(token -> token.size() ==tokenSize).count();
        int workersHiredThisSize = (int) lessonCycle.getAllLessons().stream().filter(lessonTime -> lessonTime.streamPeriods().count() == tokenSize).count();
        return workersNeededTotal - workersHiredThisSize;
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
        if (boxToConstrainCycle!=null) {
            boxToConstrainCycle.clearCache();
        }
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
        if (this.lessonCycle.isIncomplete()) {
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
    public int hashCode() {
        return Objects.hash(lessonCycle);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleFactory cycleFactory)) return false;
        return Objects.equals(lessonCycle, cycleFactory.lessonCycle);
    }

    @Override
    public String toString() {
        return "CycleFactory{" +
                "lessonCycle=" + lessonCycle.course.getCurriculum() +
                '}';
    }

    @Nullable
    public TessellationBox<TimetablePeriod> getBoxConstrainingCycle() {
        return boxToConstrainCycle;
    }

    public CycleFactory setBoxToConstrainCycle(TessellationBox<TimetablePeriod> boxToConstrainCycle) {
        boxToConstrainCycle.add(this.lessonCycle);
        this.boxToConstrainCycle = boxToConstrainCycle;
        observe(boxToConstrainCycle);
        acquireDomains(boxToConstrainCycle);
        updateUnMappedPeriodCache();
        return this;
    }

    private void observe(TessellationBox<TimetablePeriod> boxToConstrainCycle) {
        List<TessellationBox<TimetablePeriod>> subjectList = new ArrayList<>();
        TessellationBox<TimetablePeriod> nextBox = boxToConstrainCycle;
        do {
            subjectList.add(nextBox);
            nextBox = nextBox.getParent();
        } while (nextBox!=null);
        subjectList.forEach(tBox -> tBox.addObserver(this));
    }

    private void acquireDomains(TessellationBox<TimetablePeriod> boxToConstrainCycle) {
        Set<Domain<TimetablePeriod>> domains = boxToConstrainCycle.getDomainsWithAvailability();
        this.unusedDomains.addAll(domains);

    }

    public double offerFee(LessonTime lessonTime) {
        if (allocationCostCalculator==null) throw new IllegalStateException("Need calculator to return cost!" + this);
        if (allocationCostFunctionList==null) allocationCostFunctionList=allocationCostCalculator.apply(this);
        if (!lessonTimeIsFeasible(lessonTime)) return Double.POSITIVE_INFINITY;
        double fee = 0;
        for (AllocationCostFunction function : allocationCostFunctionList) {
            fee += function.apply(lessonTime);
        }
        return fee;
    }

    public String getSubjectName() {
        return getCourse().getCurriculum().academicSubject().subjectName();
    }

    public Course getCourse() {
        return course;
    }

    public void setAllocationCostCalculator(CycleAllocationCalculator allocationCalculator) {
        this.allocationCostCalculator = allocationCalculator;
    }

    @Override
    public void update() {
        if (boxToConstrainCycle==null) {
//            throw new IllegalArgumentException("Cannot update domains without constraining box");
            System.out.println("No box with domains to update");
            return;
        }
        Deque<TimetablePeriod> unMappedUnitsIncludingParents = new ArrayDeque<>(boxToConstrainCycle.getUnMappedUnitsIncludingParents());
        updateUnMappedPeriodCache();
        HashSet<Domain<TimetablePeriod>> domainsNoLongerAvailable = new HashSet<>(unusedDomains);
        while (!unMappedUnitsIncludingParents.isEmpty() && !domainsNoLongerAvailable.isEmpty()) {
            TimetablePeriod nextTPeriod = unMappedUnitsIncludingParents.poll();
            Set<Domain<TimetablePeriod>> availableDomains = domainsNoLongerAvailable
                    .stream()
                    .filter(timetablePeriodDomain -> timetablePeriodDomain.unitsInThisDomain().contains(nextTPeriod))
                    .collect(Collectors.toSet());
            domainsNoLongerAvailable.removeAll(availableDomains);
        }
        unusedDomains.removeAll(domainsNoLongerAvailable);
        allocationCostFunctionList = allocationCostCalculator.apply(this);
    }

    private void updateUnMappedPeriodCache() {
        if (boxToConstrainCycle==null) return;
        unMappedPeriodCache = Set.copyOf(boxToConstrainCycle.getUnMappedUnitsIncludingParents());
    }
}