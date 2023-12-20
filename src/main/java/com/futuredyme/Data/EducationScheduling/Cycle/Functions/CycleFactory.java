package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics.ServiceProductCycleMetric;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics.ServiceProductCycleNodeLink;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.ServiceProductCycleCache;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.AllocationCostFunctions.AllocationCostFunction;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.EducationScheduling.School.ResourceMonitor;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.HungarianAuction.TaskElements.*;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Data.Tessellation.Observer;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class CycleFactory implements TaskSource<CycleFactory, CycleFactoryWorkerGrouping>, Observer {

    static private final Map<KnowledgeDomain, AtomicInteger> serviceProductBasisLessonCounterMap = new HashMap<>();

    protected final ServiceProductCycle serviceProductCycle;
    protected final PriorityQueue<EntryToken<CycleFactory, CycleFactoryWorkerGrouping>> lessonAllocationTokens = new PriorityQueue<>((token1, token2) -> token2.size() - token1.size());
    protected final List<EntryToken<CycleFactory, CycleFactoryWorkerGrouping>> pendingAllocationTokens = new LinkedList<>();
    protected final List<EntryToken<CycleFactory, CycleFactoryWorkerGrouping>> completedAllocationTokens = new LinkedList<>();
    private final ServiceProductCycleCache cyclesRegistry;
    private final StringBuilder buildLog = new StringBuilder();
    private final ServiceProductCycleSchema serviceProductCycleSchema;
    private final Deque<CycleSubspan> idealPeriods = new ArrayDeque<>();
    private final Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> unusedWorkerDomains = new HashSet<>();
    private final Map<CycleSubspanGroup, Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>>> usedDomainMap = new HashMap<>();
    private final Deque<CycleSubspan> assignedIdealPeriods = new ArrayDeque<>();
    protected final TimetableQuery timetableQuery;
    protected AbstractCycleBox boxToConstrainCycle;
    private int logCounter = 0;
    private CycleAllocationCalculator allocationCostCalculator;
    private List<AllocationCostFunction> allocationCostFunctionList;
    private ResourceMonitor resourceMonitor;
    private boolean costConstraints = true;
    private boolean domainConstraint = true;

    public List<ServiceProductCycleMetric> getCycleSubspanGroupCostCounts() {
        HashSet<CycleSubspanGroup> cycleSubspanGroups = new HashSet<>(cycleSubspanGroupInfinityCountMap.keySet());
        cycleSubspanGroups.addAll(cycleSubspanGroupFiniteCountMap.keySet());
        return cycleSubspanGroups.stream().map(cycleSubspanGroup -> {
            Integer finiteCount = Optional.ofNullable(cycleSubspanGroupFiniteCountMap.get(cycleSubspanGroup)).orElse(0);
            Integer infinityCount = Optional.ofNullable(cycleSubspanGroupInfinityCountMap.get(cycleSubspanGroup)).orElse(0);
            return new ServiceProductCycleMetric(this.serviceProductCycle, cycleSubspanGroup, finiteCount, infinityCount);
        }).toList();

    }

    private final Map<CycleSubspanGroup, Integer> cycleSubspanGroupInfinityCountMap = new HashMap<>();
    private final Map<CycleSubspanGroup, Integer> cycleSubspanGroupFiniteCountMap = new HashMap<>();

    public CycleFactory(ServiceProductCycleSchema serviceProductCycleSchema, ServiceProductCycleCache cyclesRegistry, TimetableQuery queryEngine) {
        this.serviceProductCycleSchema = serviceProductCycleSchema;
        this.cyclesRegistry = cyclesRegistry;
        addToLog(serviceProductCycleSchema.toString());
        this.timetableQuery = queryEngine;
        this.serviceProductCycle = new ServiceProductCycle(serviceProductCycleSchema);
        cyclesRegistry.addEntry(this.serviceProductCycle);



        // Initialise seed and rotate to dis-align cycles in the same subject.
        setRequiredLessons();
        addToLog("Lesson Cycle ID: " + serviceProductCycle.getId());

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
        List<EntryToken<CycleFactory, CycleFactoryWorkerGrouping>> lessonsTokens = serviceProductCycleSchema.getAllocationEntryTokens();
        lessonAllocationTokens.addAll(lessonsTokens);
        if (lessonAllocationTokens.isEmpty()) {
            throw new IllegalArgumentException("Required lessons must be at least 1");
        }
        setIdealPeriods(lessonAllocationTokens.stream().map(EntryToken::size).toList());
        int totalAuctionTokenValue = lessonAllocationTokens.stream().mapToInt(EntryToken::size).sum();
        if (totalAuctionTokenValue != serviceProductCycleSchema.getDeliveryAllocationsPerCycle())
            throw new IllegalStateException("Not enough tokens were generated to begin with!");

        addToLog("Entry Tokens: " + lessonAllocationTokens);
        addToLog("Total periods needed: " + lessonAllocationTokens.stream().mapToInt(EntryToken::size).sum());

        setProviderBandwidth(new KnowledgeDomainBandwidthToken(
                UUID.randomUUID(),
                serviceProductCycleSchema.getServiceProductType().getKnowledgeDomain(),
                serviceProductCycleSchema.getServiceProductType().getKnowledgeLevel(),
                serviceProductCycleSchema.getDefaultSchemaBandwidth()));
    }

    private void setIdealPeriods(List<Integer> lessonAllocationTokens) {
        KnowledgeDomain subject = serviceProductCycle.getSubject();
        AtomicInteger atomicInteger = serviceProductBasisLessonCounterMap.computeIfAbsent(subject, k -> new AtomicInteger());
        for (int idealLessonIndex = 0; idealLessonIndex < lessonAllocationTokens.size(); idealLessonIndex++) {
            idealPeriods.add(timetableQuery.getIdealPeriod(atomicInteger.getAndIncrement()));
        }
    }

    public void setProviderBandwidth(KnowledgeDomainBandwidthToken providerBandwidth) {
        this.serviceProductCycle.setKnowledgeDomainBandwidthToken(providerBandwidth);
    }

    public boolean isDomainConstraint() {
        return domainConstraint;
    }

    public void setDomainConstraintActive(boolean domainConstraint) {
        this.domainConstraint = domainConstraint;
    }

    public CycleSubspan peekIdealPeriod() {
        return idealPeriods.peek();
    }

    @Override
    public void update() {
        if (boxToConstrainCycle == null || (lessonAllocationTokens.isEmpty() && pendingAllocationTokens.isEmpty())) {
            return;
        }
        @SchedulingLogic.SchedulingConstraint("Hard: LessonCycles must allocate within their constraining box.")
        Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> domainsWithAvailability = boxToConstrainCycle.getDomainsWithAvailability();
        unusedWorkerDomains.clear();
        unusedWorkerDomains.addAll(domainsWithAvailability);
        unusedWorkerDomains.removeAll(usedDomainMap.values().stream().flatMap(Set::stream).collect(Collectors.toSet()));
        acquireCostFunctionList();
    }

    private void acquireCostFunctionList() {
        allocationCostFunctionList = allocationCostCalculator.apply(this);
        if (!costConstraints)
            allocationCostFunctionList.forEach(costFunction -> costFunction.setActive(false));
    }

    @Override
    public TaskRequest<CycleFactory, CycleFactoryWorkerGrouping> getLargestUnallocatedTask() {
        CycleFactory cycleFactoryTask = this;
        EntryToken<CycleFactory, CycleFactoryWorkerGrouping> nextAllocationToken = getLargestUnallocatedLessonToken();

        return new TaskRequest<>(cycleFactoryTask, nextAllocationToken);
    }

    private EntryToken<CycleFactory, CycleFactoryWorkerGrouping> getLargestUnallocatedLessonToken() {
        if (lessonAllocationTokens.isEmpty()) throw new IllegalArgumentException("No more tokens available..." + this);
        EntryToken<CycleFactory, CycleFactoryWorkerGrouping> nextLessonToken = lessonAllocationTokens.poll();
        pendingAllocationTokens.add(nextLessonToken);
        return nextLessonToken;
    }

    @Override
    public TaskRequest<CycleFactory, CycleFactoryWorkerGrouping> getTaskOfSize(int size) {
        EntryToken<CycleFactory, CycleFactoryWorkerGrouping> factoryEntryToken = lessonAllocationTokens.stream().filter(token -> token.size() == size).findFirst().orElseThrow();
        lessonAllocationTokens.remove(factoryEntryToken);
        pendingAllocationTokens.add(factoryEntryToken);
        return new TaskRequest<>(this, factoryEntryToken);
    }

    @Override
    public void receiveWorkerGrouping(WorkerGrouping<CycleFactory, CycleFactoryWorkerGrouping> workerGrouping, EntryToken<CycleFactory, CycleFactoryWorkerGrouping> entryToken) {
        Set<Worker<CycleFactory, CycleFactoryWorkerGrouping>> availableWorkers;
        if (workerGrouping==null) return;
        if (boxToConstrainCycle != null) {
            availableWorkers = boxToConstrainCycle.getUnMappedWorkersThisLevel();
            if (availableWorkers.containsAll(workerGrouping.getWorkers())) {
                boxToConstrainCycle.assignWorkerGrouping(workerGrouping, this.serviceProductCycle);
            }
        }
        CycleSubspanGroup cycleSubSpanGroup = this.retrieveCycleSubspanGroup(workerGrouping);
        cyclesRegistry.addLessonToCycle(cycleSubSpanGroup, serviceProductCycle);
        removeDomainAvailability(cycleSubSpanGroup);

        // TODO SORT OUT FIXED CYCLE CREATION TO AVOID BACK DOOR BUGS.
        if (entryToken != null) {
            pendingAllocationTokens.remove(entryToken);
            completedAllocationTokens.add(entryToken);
        }
//        addToLog("Lesson acquired: " + lessonTime);
//        addToLog("Number of domains available: " + unusedWorkerDomains.size());

        decrementIdealPeriods();
    }

    private CycleSubspanGroup retrieveCycleSubspanGroup(WorkerGrouping<CycleFactory, CycleFactoryWorkerGrouping> workerGrouping) {
        if (workerGrouping instanceof CycleFactoryWorkerGrouping)
            return ((CycleFactoryWorkerGrouping) workerGrouping).getCycleSubspanGroup();
        throw new IllegalArgumentException("Cannot handle workerGrouping not of type CycleFactoryWorkerGrouping");
    }

    @SchedulingLogic.SchedulingConstraint("One lesson per domain.")
    private void removeDomainAvailability(CycleSubspanGroup acquiredCycleSubspanGroup) {
        if (boxToConstrainCycle == null) {
            return;
        }
        if (domainConstraint) {
        Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> domainsUsed = boxToConstrainCycle.getDomains(new CycleFactoryWorkerGrouping(acquiredCycleSubspanGroup));
            unusedWorkerDomains.removeAll(domainsUsed);
            usedDomainMap.put(acquiredCycleSubspanGroup, domainsUsed);
        }
    }

    private void decrementIdealPeriods() {
        if (idealPeriods.isEmpty())
            throw new IllegalStateException("Cannot decrement - no more ideal periods." + this);
        CycleSubspan cycleSubSpan = idealPeriods.poll();
        assignedIdealPeriods.push(cycleSubSpan);
    }

    @Override
    public void recallWorkerGrouping(WorkerGrouping<CycleFactory, CycleFactoryWorkerGrouping> workerGrouping, EntryToken<CycleFactory, CycleFactoryWorkerGrouping> entryToken) {
        CycleSubspanGroup cycleSubSpanGroup = this.retrieveCycleSubspanGroup(workerGrouping);
        cyclesRegistry.removeLessonFromCycle(cycleSubSpanGroup, this.serviceProductCycle);

        completedAllocationTokens.remove(entryToken);
        pendingAllocationTokens.add(entryToken);
        boxToConstrainCycle.assignWorkerGrouping(new CycleFactoryWorkerGrouping(cycleSubSpanGroup), null);
        restoreDomainAvailability(cycleSubSpanGroup);
//        addToLog("Lesson time recalled: " + workerGrouping); // REMOVED FOR SPEED
//        addToLog("Number of domains available: " + unusedWorkerDomains.size()); // REMOVED FOR SPEED.
        incrementIdealPeriod();
    }

    @Override
    public List<EntryToken<CycleFactory, CycleFactoryWorkerGrouping>> getUnfulfilledTokens() {
        List<EntryToken<CycleFactory, CycleFactoryWorkerGrouping>> entryTokens = new ArrayList<>(lessonAllocationTokens);
        entryTokens.addAll(pendingAllocationTokens);
        return entryTokens;
    }

    @Override
    public boolean hasTokensOfSize(int tokenSize) {
        return lessonAllocationTokens.stream().anyMatch(token -> token.size() == tokenSize);
    }

    @Override
    public int getTotalTaskBandwidth() {
        if (boxToConstrainCycle == null) return 1;
        return serviceProductCycle.getKnowledgeDomainBandwidthToken().getValue();
    }

    @Override
    public int getMaxTaskBandwidth() {
        if (boxToConstrainCycle == null) return 1;
        return serviceProductCycle.getKnowledgeDomainBandwidthToken().getValue();
    }

    @Override
    public int getMaxUnallocatedTokenSize() {
        return lessonAllocationTokens.stream().map(EntryToken::size).max(Comparator.naturalOrder()).orElse(0);
    }

    @Override
    public int countTokensOfSize(int tokenSize) {
        return (int) lessonAllocationTokens.stream().filter(cycleFactoryEntryToken -> cycleFactoryEntryToken.size() == tokenSize).count();
    }

    @Override
    public Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> getUnusedDomains() {
        return Collections.unmodifiableSet(unusedWorkerDomains);
    }

    @Override
    public void rebateToken(EntryToken<CycleFactory, CycleFactoryWorkerGrouping> entryToken) {
        lessonAllocationTokens.add(entryToken);
        pendingAllocationTokens.remove(entryToken);
        completedAllocationTokens.remove(entryToken);
    }

    @Override
    public List<CycleFactory> getNodeLinks() {
        return List.of(this);
    }

    private void restoreDomainAvailability(CycleSubspanGroup recalledCycleSubspanGroup) {
        if (boxToConstrainCycle == null) {
            return;
        }
        if (domainConstraint) {
            Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> removedDomains = usedDomainMap.remove(recalledCycleSubspanGroup);
            if (removedDomains==null) return;
            unusedWorkerDomains.addAll(removedDomains);
        }
    }

    private void incrementIdealPeriod() {
        if (assignedIdealPeriods.isEmpty())
            throw new IllegalStateException("Cannot increment - no more ideal periods." + this);
        CycleSubspan cycleSubSpan = assignedIdealPeriods.poll();
        idealPeriods.push(cycleSubSpan);
    }

    @SchedulingLogic.SchedulingConstraint("Hard: Cannot build incomplete cycles.")
    public ServiceProductCycle build() {
        if (!this.serviceProductCycle.getCompletedStatus()) {
            addToLog("Number of periods in this cycle: " + serviceProductCycle.stream().count());
            if (serviceProductCycleSchema.getDeliveryAllocationsPerCycle() != serviceProductCycle.getAllCycleSubspans().size())
                throw new IllegalStateException(
                        "Cannot build " +
                                this.serviceProductCycle +
                                " insufficient periods have been allocated."
                );
            this.serviceProductCycle.setCompletedStatus(true);
        }
        return this.serviceProductCycle;
    }

    @Override
    public int hashCode() {
        return Objects.hash(serviceProductCycle);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleFactory cycleFactory)) return false;
        return Objects.equals(serviceProductCycle, cycleFactory.getServiceProductCycle());
    }

    protected ServiceProductCycle getServiceProductCycle() {
        return serviceProductCycle;
    }

    @Override
    public String toString() {
        return "CycleFactory{" +
                "lessonCycle=" + serviceProductCycle.getServiceProductCycleSchema().getServiceProductType() +
                '}';
    }

    @Nullable
    public TessellationBox<CycleFactory, CycleFactoryWorkerGrouping> getBoxConstrainingCycle() {
        return boxToConstrainCycle;
    }

    public CycleFactory setBoxToConstrainCycle(AbstractCycleBox boxToConstrainCycle) {
        this.boxToConstrainCycle = boxToConstrainCycle;
        if (resourceMonitor != null) this.resourceMonitor.removeObserver(this);
        setResourceMonitor(boxToConstrainCycle);
        acquireDomains(boxToConstrainCycle);
        return this;
    }

    public void setResourceMonitor(ResourceMonitor resourceMonitor) {
        this.resourceMonitor = resourceMonitor;
        observe(resourceMonitor);
    }

    private void acquireDomains(TessellationBox<CycleFactory, CycleFactoryWorkerGrouping> boxToConstrainCycle) {
        Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> workerDomains = boxToConstrainCycle.getDomainsWithAvailability();
        this.unusedWorkerDomains.addAll(workerDomains);

    }

    private void observe(ResourceMonitor resourceMonitor) {
        resourceMonitor.addObserver(this);
    }

    @SchedulingLogic.SchedulingConstraint("Calculates desirability based on injected functions.")
    public double offerFee(CycleSubspanGroup cycleSubSpanGroup) {
        if (allocationCostCalculator == null) throw new IllegalStateException("Need calculator to return cost!" + this);
        if (allocationCostFunctionList == null) acquireCostFunctionList();
        if (!lessonTimeIsFeasible(cycleSubSpanGroup)) return Double.POSITIVE_INFINITY;
        double fee = 0;
        for (AllocationCostFunction function : allocationCostFunctionList) {
            if (function.isActive())
                fee += function.apply(cycleSubSpanGroup);
            if (fee == Double.POSITIVE_INFINITY) {
                cycleSubspanGroupInfinityCountMap.compute(cycleSubSpanGroup, (k, oldValue) -> oldValue == null ? 1 : oldValue + 1);
                return fee;
            }
        }
        cycleSubspanGroupFiniteCountMap.compute(cycleSubSpanGroup, (k, oldValue) -> oldValue == null ? 1 : oldValue + 1);
        return fee;
    }

@SchedulingLogic.SchedulingConstraint("Domain usage")
    private boolean lessonTimeIsFeasible(CycleSubspanGroup candidateTime) {
        return candidateTime.streamPeriods().allMatch(tP ->
                unusedWorkerDomains.stream().anyMatch(domain -> domain.workersInThisDomain().contains(new CycleFactoryWorker(tP))));
    }

    public String getSubjectName() {
        return getCourse().getServiceProductType().getKnowledgeDomain().getName();
    }

    public ServiceProductCycleSchema getCourse() {
        return serviceProductCycleSchema;
    }

    public void setCostConstraintsActive(boolean constraintsActive) {
        this.costConstraints = constraintsActive;
    }

    public void setAllocationCostCalculator(CycleAllocationCalculator allocationCalculator) {
        this.allocationCostCalculator = allocationCalculator;
    }

    public KnowledgeDomainBandwidthToken getCategoryBandwidthToken() {
        return this.serviceProductCycle.getKnowledgeDomainBandwidthToken();
    }

    public ServiceProductCycleSchema getServiceProductCycleSchema() {
        return this.serviceProductCycleSchema;
    }

    public List<ServiceProductCycleNodeLink> getServiceProductCycleNodeLinks(CycleSubspanGroup cycleSubspanGroup) {
        return new ArrayList<>(Collections.singleton(new ServiceProductCycleNodeLink(this.serviceProductCycle, cycleSubspanGroup)));


    }
}