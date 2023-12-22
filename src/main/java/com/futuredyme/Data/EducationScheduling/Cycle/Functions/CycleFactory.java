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
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.*;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Data.Tessellation.Observer;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class CycleFactory implements TaskSource<CycleFactory, CycleWorkerGrouping>, Observer {

    static private final Map<KnowledgeDomain, AtomicInteger> serviceProductBasisLessonCounterMap = new HashMap<>();

    protected final ServiceProductCycle serviceProductCycle;
    protected final PriorityQueue<EntryToken<CycleFactory, CycleWorkerGrouping>> lessonAllocationTokens = new PriorityQueue<>((token1, token2) -> token2.size() - token1.size());
    protected final Map<EntryToken<CycleFactory, CycleWorkerGrouping>, TaskRequest<CycleFactory, CycleWorkerGrouping>> pendingAllocationTokens = new LinkedHashMap<>();
    protected final List<EntryToken<CycleFactory, CycleWorkerGrouping>> completedAllocationTokens = new LinkedList<>();
    private final ServiceProductCycleCache cyclesRegistry;
    private final ServiceProductCycleSchema serviceProductCycleSchema;
    private final Deque<CycleSubspan> idealPeriods = new ArrayDeque<>();
    private final Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> unusedWorkerDomains = new HashSet<>();
    private final Map<CycleSubspanGroup, Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>>> usedDomainMap = new HashMap<>();
    private final Deque<CycleSubspan> assignedIdealPeriods = new ArrayDeque<>();
    protected final TimetableQuery timetableQuery;
    private AbstractCycleBox boxToConstrainCycle;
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

        this.timetableQuery = queryEngine;
        this.serviceProductCycle = new ServiceProductCycle(serviceProductCycleSchema);
        cyclesRegistry.addEntry(this.serviceProductCycle);



        // Initialise seed and rotate to dis-align cycles in the same subject.
        setRequiredLessons();


    }

    private void setRequiredLessons() {
        List<EntryToken<CycleFactory, CycleWorkerGrouping>> lessonsTokens = serviceProductCycleSchema.getAllocationEntryTokens();
        lessonAllocationTokens.addAll(lessonsTokens);
        if (lessonAllocationTokens.isEmpty()) {
            throw new IllegalArgumentException("Required lessons must be at least 1");
        }
        setIdealPeriods(lessonAllocationTokens.stream().map(EntryToken::size).toList());
        int totalAuctionTokenValue = lessonAllocationTokens.stream().mapToInt(EntryToken::size).sum();
        if (totalAuctionTokenValue != serviceProductCycleSchema.getDeliveryAllocationsPerCycle())
            throw new IllegalStateException("Not enough tokens were generated to begin with!");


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
        if (getBoxConstrainingCycle() == null || (lessonAllocationTokens.isEmpty() && pendingAllocationTokens.isEmpty())) {
            return;
        }
        @SchedulingLogic.SchedulingConstraint("Hard: LessonCycles must allocate within their constraining box.")
        Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> domainsWithAvailability = getBoxConstrainingCycle().getDomainsWithAvailability();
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
    public TaskRequest<CycleFactory, CycleWorkerGrouping> getLargestUnallocatedTask() {
        EntryToken<CycleFactory, CycleWorkerGrouping> nextAllocationToken = getLargestUnallocatedLessonToken();
        return pendingAllocationTokens.get(nextAllocationToken);
    }

    private EntryToken<CycleFactory, CycleWorkerGrouping> getLargestUnallocatedLessonToken() {
        if (lessonAllocationTokens.isEmpty()) throw new IllegalArgumentException("No more tokens available..." + this);
        EntryToken<CycleFactory, CycleWorkerGrouping> nextLessonToken = lessonAllocationTokens.poll();
        pendingAllocationTokens.put(nextLessonToken, new TaskRequest<>(this, nextLessonToken));
        return nextLessonToken;
    }

    @Override
    public TaskRequest<CycleFactory, CycleWorkerGrouping> getTaskOfSize(int size) {
        EntryToken<CycleFactory, CycleWorkerGrouping> factoryEntryToken = lessonAllocationTokens.stream().filter(token -> token.size() == size).findFirst().orElseThrow();
        lessonAllocationTokens.remove(factoryEntryToken);
        pendingAllocationTokens.put(factoryEntryToken, new TaskRequest<>(this, factoryEntryToken));
        return pendingAllocationTokens.get(factoryEntryToken);
    }

    @Override
    public void receiveWorkerGrouping(@NotNull WorkerGrouping<CycleFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<CycleFactory, CycleWorkerGrouping> taskRequest) {
        EntryToken<CycleFactory, CycleWorkerGrouping> entryToken = taskRequest.getEntryToken();
        Set<Worker<CycleFactory, CycleWorkerGrouping>> availableWorkers;
        if (boxToConstrainCycle != null) {
            availableWorkers = boxToConstrainCycle.getUnMappedWorkersThisLevel();
            if (availableWorkers.containsAll(workerGrouping.getWorkers())) {
                boxToConstrainCycle.assignWorkerGrouping(workerGrouping, this.serviceProductCycle);
            }
        }
        CycleSubspanGroup cycleSubSpanGroup = workerGrouping.unboxWorkerGrouping(taskRequest).getCycleSubspanGroup();
        cyclesRegistry.addLessonToCycle(cycleSubSpanGroup, serviceProductCycle);
        removeDomainAvailability(cycleSubSpanGroup);

        // TODO SORT OUT FIXED CYCLE CREATION TO AVOID BACK DOOR BUGS.
        pendingAllocationTokens.remove(entryToken);
        completedAllocationTokens.add(entryToken);

        decrementIdealPeriods();
    }

    @SchedulingLogic.SchedulingConstraint("One lesson per domain.")
    private void removeDomainAvailability(CycleSubspanGroup acquiredCycleSubspanGroup) {
        if (boxToConstrainCycle == null) {
            return;
        }
        if (domainConstraint) {
        Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> domainsUsed = boxToConstrainCycle.getDomains(new CycleWorkerGrouping(acquiredCycleSubspanGroup));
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
    public void recallWorkerGrouping(@NotNull WorkerGrouping<CycleFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<CycleFactory, CycleWorkerGrouping> taskRequest) {
        CycleSubspanGroup cycleSubSpanGroup = workerGrouping.unboxWorkerGrouping(taskRequest).getCycleSubspanGroup();
        cyclesRegistry.removeLessonFromCycle(cycleSubSpanGroup, this.serviceProductCycle);

        completedAllocationTokens.remove(taskRequest.getEntryToken());
        pendingAllocationTokens.put(taskRequest.getEntryToken(), taskRequest);
        boxToConstrainCycle.assignWorkerGrouping(new CycleWorkerGrouping(cycleSubSpanGroup), null);
        restoreDomainAvailability(cycleSubSpanGroup);
        incrementIdealPeriod();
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
    public Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> getUnusedDomains() {
        return Collections.unmodifiableSet(unusedWorkerDomains);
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
            Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> removedDomains = usedDomainMap.remove(recalledCycleSubspanGroup);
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
    public TessellationBox<CycleFactory, CycleWorkerGrouping> getBoxConstrainingCycle() {
        return boxToConstrainCycle;
    }

    public void setBoxToConstrainCycle(AbstractCycleBox boxToConstrainCycle) {
        this.boxToConstrainCycle = boxToConstrainCycle;
        if (resourceMonitor != null) this.resourceMonitor.removeObserver(this);
        setResourceMonitor(boxToConstrainCycle);
        acquireDomains(boxToConstrainCycle);
    }

    public void setResourceMonitor(ResourceMonitor resourceMonitor) {
        this.resourceMonitor = resourceMonitor;
        observe(resourceMonitor);
    }

    private void acquireDomains(TessellationBox<CycleFactory, CycleWorkerGrouping> boxToConstrainCycle) {
        Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> workerDomains = boxToConstrainCycle.getDomainsWithAvailability();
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
                unusedWorkerDomains.stream().anyMatch(domain -> domain.workersInThisDomain().contains(new CycleWorker(tP))));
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

    protected TaskRequest<CycleFactory, CycleWorkerGrouping> getTaskRequestFromToken(EntryToken<CycleFactory, CycleWorkerGrouping> cycleFactoryEntryToken) {
        return pendingAllocationTokens.get(cycleFactoryEntryToken);
    }

    @Override
    public CycleFactory unboxSource() {
        return this;
    }
}