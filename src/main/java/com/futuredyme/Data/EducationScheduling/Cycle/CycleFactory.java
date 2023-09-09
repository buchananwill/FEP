package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Data.EducationScheduling.Cycle.AllocationCostFunctions.AllocationCostFunction;
import com.futuredyme.Data.EducationScheduling.School.ResourceMonitor;
import com.futuredyme.Data.HungarianAuction.Elements.*;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Data.Tessellation.Domain;
import com.futuredyme.Data.Tessellation.Observer;
import com.futuredyme.Data.Tessellation.SubDomain;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;

public class CycleFactory implements TaskSource<CycleFactory>, Observer {

    protected final LessonCycle lessonCycle;
    private final LessonCycleRegistry cyclesRegistry;
    private final StringBuilder buildLog = new StringBuilder();
    private final Course course;
    private final List<EntryToken<CycleFactory>> lessonAllocationTokens = new LinkedList<>();
    private final List<EntryToken<CycleFactory>> pendingAllocationTokens = new LinkedList<>();
    private final List<EntryToken<CycleFactory>> completedAllocationTokens = new LinkedList<>();
    private final List<TimetablePeriod> idealPeriods = new LinkedList<>();
    private final List<TimetablePeriod> allocatedIdealPeriods = new LinkedList<>();
    private final Set<Domain<Worker<CycleFactory>>> unusedDomains = new HashSet<>();
    private final Map<LessonTime, Set<Domain<Worker<CycleFactory>>>> usedDomainMap = new HashMap<>();
    private Set<Worker<CycleFactory>> unMappedPeriodCache;

    protected AbstractCycleBox<? extends Person> boxToConstrainCycle;
    private TimetableQuery timetableQuery;
    private int logCounter = 0;
    private CycleAllocationCalculator allocationCostCalculator;
    private List<AllocationCostFunction> allocationCostFunctionList;
    private ResourceMonitor<CycleFactory> resourceMonitor;

    public CycleFactory(Course course, LessonCycleRegistry cyclesRegistry, TimetableQuery queryEngine) {
        this.course = course;
        this.cyclesRegistry = cyclesRegistry;
        addToLog(course.toString());
        this.timetableQuery = queryEngine;
        this.lessonCycle = new LessonCycle(course);
        cyclesRegistry.addEntry(this.lessonCycle);



        // Initialise seed and rotate to dis-align cycles in the same subject.
        setRequiredLessons();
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
        List<EntryToken<CycleFactory>> lessonsTokens = course.getLessonsTokens();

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

    }

    private void setIdealPeriods(List<Integer> lessonAllocationTokens) {
        for (int idealLessonIndex = 0; idealLessonIndex < lessonAllocationTokens.size(); idealLessonIndex++) {
            idealPeriods.add(timetableQuery.getIdealPeriod(idealLessonIndex+this.lessonCycle.id));
        }
    }

    public int projectDomainSurplusWithout(SubDomain<Worker<CycleFactory>> workerSubDomain) {
        LessonTime lessonTime = castToLessonTime(workerSubDomain);
        if (!lessonTimeIsFeasible(lessonTime)) return countAvailableDomainSurplus();
        if (unMappedPeriodCache==null || unMappedPeriodCache.isEmpty()) updateUnMappedPeriodCache();
        Set<Worker<CycleFactory>> timetablePeriods = new HashSet<>(unMappedPeriodCache);

        HashSet<Domain<Worker<CycleFactory>>> remainingDomains = new HashSet<>(unusedDomains);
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
        Set<Domain<Worker<CycleFactory>>> domainsUsed = boxToConstrainCycle.getDomains(acquiredLessonTime);
        unusedDomains.removeAll(domainsUsed);
        usedDomainMap.put(acquiredLessonTime, domainsUsed);
    }

    public TimetablePeriod getIdealPeriod(){
        return idealPeriods.get(0);
    }

    @Override
    public void receiveWorkerGrouping(WorkerGrouping<CycleFactory> workerGrouping, EntryToken<CycleFactory> entryToken) {
        LessonTime lessonTime = this.castToLessonTime(workerGrouping);
        Set<Worker<CycleFactory>> availableWorkers;
        if (boxToConstrainCycle!=null) {
            availableWorkers = boxToConstrainCycle.getUnMappedUnitsThisLevel();
//      TODO  If this lesson time doesn't fit in the box - probably means this is a carousel. Need to handle this more elegantly though!
            if (availableWorkers.containsAll(workerGrouping.getWorkerUnits())) {
//                throw new IllegalStateException("Incorrect allocation has occurred.");
                boxToConstrainCycle.assignSubDomain(lessonTime, this.lessonCycle);
            }
        }
        cyclesRegistry.addLessonToCycle(lessonTime, lessonCycle);
        updateDomainAvailability(lessonTime);

        // TODO SORT OUT FIXED CYCLE CREATION TO AVOID BACK DOOR BUGS.
        if (entryToken!=null) {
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

    private LessonTime castToLessonTime(SubDomain<Worker<CycleFactory>> subDomain) {
        if (subDomain instanceof LessonTime)
            return (LessonTime) subDomain;
        throw new IllegalArgumentException("Cannot handle workers not of type LessonTime");
    }

    @Override
    public List<EntryToken<CycleFactory>> getUnfulfilledTokens() {
        List<EntryToken<CycleFactory>> entryTokens = new ArrayList<>(lessonAllocationTokens);
        entryTokens.addAll(pendingAllocationTokens);
        return  entryTokens;
    }

    @Override
    public void resetTokens(int tokenSize) {
//            Get the original quota of tokens this size.
        List<EntryToken<CycleFactory>> list = course.getLessonsTokens().stream().filter(token -> token.size() == tokenSize).toList();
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
    public void recallWorkerGrouping(WorkerGrouping<CycleFactory> workerGrouping) {
        LessonTime lessonTime = this.castToLessonTime(workerGrouping);
        lessonCycle.removeLesson(lessonTime);
        int size = workerGrouping.getSize();
        EntryToken<CycleFactory> cycleFactoryEntryToken = completedAllocationTokens.stream().filter(toke -> toke.size() == size).findFirst().orElseThrow();
        completedAllocationTokens.remove(cycleFactoryEntryToken);
        lessonAllocationTokens.add(cycleFactoryEntryToken);
        boxToConstrainCycle.assignSubDomain(lessonTime, null);
    }

    @Override
    public boolean hasEnoughWorkersOfSize(int tokenSize) {

        return countUnallocatedLessons(tokenSize) == 0;
    }

    @Override
    public TaskOffering<CycleFactory> getTask() {
        CycleFactory cycleFactoryTask = this;
        EntryToken<CycleFactory> nextAllocationToken = getLargestUnallocatedLessonToken();

        return new TaskOffering<>(cycleFactoryTask, nextAllocationToken);
    }

    @Override
    public int getTaskBandwidth() {
        if (boxToConstrainCycle == null) return 1;
        return boxToConstrainCycle.countBoxIntersections();
    }

    @Override
    public int getMaxUnallocatedTokenSize() {
        return lessonAllocationTokens.stream().map(EntryToken::size).max(Comparator.naturalOrder()).orElse(0);
    }

    @Override
    public int countTokensOfSize(int tokenSize) {
        return (int) lessonAllocationTokens.stream().filter(cycleFactoryEntryToken -> cycleFactoryEntryToken.size()==tokenSize).count();
    }

    private EntryToken<CycleFactory> getLargestUnallocatedLessonToken() {
        // TODO replace this verbose code with a PriorityQueue of AllocationTokens.
        Optional<EntryToken<CycleFactory>> optionalEntryToken = lessonAllocationTokens.stream().max(Comparator.comparingInt(EntryToken::size));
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
    public TessellationBox<Worker<CycleFactory>> getBoxConstrainingCycle() {
        return boxToConstrainCycle;
    }

    public CycleFactory setBoxToConstrainCycle(AbstractCycleBox<? extends Person> boxToConstrainCycle) {
//        boxToConstrainCycle.add(this.lessonCycle);
        this.boxToConstrainCycle = boxToConstrainCycle;
        if (resourceMonitor!=null) this.resourceMonitor.removeObserver(this);
        setResourceMonitor(boxToConstrainCycle);
        acquireDomains(boxToConstrainCycle);
        updateUnMappedPeriodCache();
        return this;
    }

    private void observe(ResourceMonitor<CycleFactory> resourceMonitor) {
//        List<ResourceMonitor<CycleFactory>> subjectList = new ArrayList<>();
//        ResourceMonitor<CycleFactory> nextBox = resourceMonitor;
//        do {
//            subjectList.add(nextBox);
//            nextBox = nextBox.getParent();
//        } while (nextBox!=null);
//        subjectList.forEach(tBox -> {
//                    if (tBox instanceof AbstractCycleBox<Person> cycleBox) {
//                        cycleBox.addObserver(this);
//                    }
//                }
//            );
        resourceMonitor.addObserver(this);
    }

    private void acquireDomains(TessellationBox<Worker<CycleFactory>> boxToConstrainCycle) {
        Set<Domain<Worker<CycleFactory>>> domains = boxToConstrainCycle.getDomainsWithAvailability();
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

    @Override
    public Set<Domain<Worker<CycleFactory>>> getUnusedDomains() {
        return Collections.unmodifiableSet(unusedDomains);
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
        updateUnMappedPeriodCache();
        Set<Domain<Worker<CycleFactory>>> domainsWithAvailability = boxToConstrainCycle.getDomainsWithAvailability();
        unusedDomains.retainAll(domainsWithAvailability);
        allocationCostFunctionList = allocationCostCalculator.apply(this);
        assessResourceAvailability();
    }

    private void assessResourceAvailability() {
        Set<EntryToken<CycleFactory>> largeEntryTokens = lessonAllocationTokens.stream().filter(factoryEntryToken -> factoryEntryToken.size() > 1).collect(Collectors.toSet());
        if (!largeEntryTokens.isEmpty()) {
            assessLargeTokenAvailability();
        }
        if (countAvailableDomainSurplus() == 0 && (lessonAllocationTokens.size() + pendingAllocationTokens.size()) > 0)
            resourceMonitor.yellowAlertResourceLimit(this, 1);
    }

    private void assessLargeTokenAvailability() {
        // How do I devise an efficient system to check whether there are still enough double periods for everyone?
        System.out.println("Checking that LessonTimes larger than 1 are not about to run out.");
    }

    private void updateUnMappedPeriodCache() {
        if (boxToConstrainCycle==null) return;
        unMappedPeriodCache = Set.copyOf(boxToConstrainCycle.getUnMappedUnitsFullHierarchy());
    }

    public void setResourceMonitor(ResourceMonitor<CycleFactory> resourceMonitor) {
        this.resourceMonitor = resourceMonitor;
        observe(resourceMonitor);
    }

    
}