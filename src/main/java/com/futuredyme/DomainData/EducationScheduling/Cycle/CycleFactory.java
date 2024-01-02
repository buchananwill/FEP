package com.futuredyme.DomainData.EducationScheduling.Cycle;

import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.ServiceProductCycleMetric;
import com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics.ServiceProductCycleNodeLink;
import com.futuredyme.GenericData.Schema.ServiceProductSeriesSchema;
import com.futuredyme.DomainData.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import com.futuredyme.DomainData.EducationScheduling.Cycle.AllocationCostFunctions.AllocationCostFunction;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.Algorithms.Tessellation.ResourceMonitor;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.*;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspan;
import com.futuredyme.GenericData.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.Tessellation.Observer;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class CycleFactory implements TaskSource<CycleFactory, CycleWorkerGrouping>, Observer {

    static private final ConcurrentHashMap<KnowledgeDomain, AtomicInteger> serviceProductBasisLessonCounterMap = new ConcurrentHashMap<>();

    protected final ServiceProductSeries serviceProductSeries;
    protected final PriorityQueue<EntryToken<CycleFactory, CycleWorkerGrouping>> lessonAllocationTokens = new PriorityQueue<>((token1, token2) -> token2.size() - token1.size());
    protected final Map<EntryToken<CycleFactory, CycleWorkerGrouping>, TaskRequest<CycleFactory, CycleWorkerGrouping>> pendingAllocationTokens = new LinkedHashMap<>();
    protected final List<EntryToken<CycleFactory, CycleWorkerGrouping>> completedAllocationTokens = new LinkedList<>();
    private final ServiceProductCycleCache cyclesRegistry;
    private final ServiceProductSeriesSchema serviceProductSeriesSchema;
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
            return new ServiceProductCycleMetric(this.serviceProductSeries, cycleSubspanGroup, finiteCount, infinityCount);
        }).toList();

    }

    private final Map<CycleSubspanGroup, Integer> cycleSubspanGroupInfinityCountMap = new HashMap<>();
    private final Map<CycleSubspanGroup, Integer> cycleSubspanGroupFiniteCountMap = new HashMap<>();

    public CycleFactory(ServiceProductSeriesSchema serviceProductSeriesSchema, ServiceProductCycleCache cyclesRegistry, TimetableQuery queryEngine) {
        this.serviceProductSeriesSchema = serviceProductSeriesSchema;
        this.cyclesRegistry = cyclesRegistry;

        this.timetableQuery = queryEngine;
        this.serviceProductSeries = new ServiceProductSeries(serviceProductSeriesSchema);
        cyclesRegistry.addEntry(this.serviceProductSeries);



        // Initialise seed and rotate to dis-align cycles in the same subject.
        setRequiredLessons();


    }

    private void setRequiredLessons() {
        List<EntryToken<CycleFactory, CycleWorkerGrouping>> lessonsTokens = serviceProductSeriesSchema.getAllocationEntryTokens();
        lessonAllocationTokens.addAll(lessonsTokens);
        if (lessonAllocationTokens.isEmpty()) {
            throw new IllegalArgumentException("Required lessons must be at least 1");
        }
        setIdealPeriods(lessonAllocationTokens.stream().map(EntryToken::size).toList());
        int totalAuctionTokenValue = lessonAllocationTokens.stream().mapToInt(EntryToken::size).sum();
        if (totalAuctionTokenValue != serviceProductSeriesSchema.getDeliveryAllocationsPerCycle())
            throw new IllegalStateException("Not enough tokens were generated to begin with!");


        setProviderBandwidth(new KnowledgeDomainBandwidthToken(
                UUID.randomUUID(),
                serviceProductSeriesSchema.getServiceProductType().getKnowledgeDomain(),
                serviceProductSeriesSchema.getServiceProductType().getKnowledgeLevel(),
                serviceProductSeriesSchema.getDefaultSchemaBandwidth()));
    }

    private void setIdealPeriods(List<Integer> lessonAllocationTokens) {
        KnowledgeDomain subject = serviceProductSeries.getSubject();
        AtomicInteger atomicInteger = serviceProductBasisLessonCounterMap.computeIfAbsent(subject, k -> new AtomicInteger());
        for (int idealLessonIndex = 0; idealLessonIndex < lessonAllocationTokens.size(); idealLessonIndex++) {
            idealPeriods.add(timetableQuery.getIdealPeriod(atomicInteger.getAndIncrement()));
        }
    }

    public void setProviderBandwidth(KnowledgeDomainBandwidthToken providerBandwidth) {
        this.serviceProductSeries.setKnowledgeDomainBandwidthToken(providerBandwidth);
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
                boxToConstrainCycle.assignWorkerGrouping(workerGrouping, this.serviceProductSeries);
            }
        }
        CycleSubspanGroup cycleSubSpanGroup = workerGrouping.unboxWorkerGrouping(taskRequest).getCycleSubspanGroup();
        cyclesRegistry.addLessonToCycle(cycleSubSpanGroup, serviceProductSeries);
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
        cyclesRegistry.removeLessonFromCycle(cycleSubSpanGroup, this.serviceProductSeries);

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
        return serviceProductSeries.getKnowledgeDomainBandwidthToken().getValue();
    }

    @Override
    public int getMaxTaskBandwidth() {
        if (boxToConstrainCycle == null) return 1;
        return serviceProductSeries.getKnowledgeDomainBandwidthToken().getValue();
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
    public ServiceProductSeries build() {
        if (!this.serviceProductSeries.getCompletedStatus()) {

            if (serviceProductSeriesSchema.getDeliveryAllocationsPerCycle() != serviceProductSeries.getAllCycleSubspans().size())
                throw new IllegalStateException(
                        "Cannot build " +
                                this.serviceProductSeries +
                                " insufficient periods have been allocated."
                );
            this.serviceProductSeries.setCompletedStatus(true);
        }
        return this.serviceProductSeries;
    }

    @Override
    public int hashCode() {
        return Objects.hash(serviceProductSeries);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleFactory cycleFactory)) return false;
        return Objects.equals(serviceProductSeries, cycleFactory.getServiceProductCycle());
    }

    protected ServiceProductSeries getServiceProductCycle() {
        return serviceProductSeries;
    }

    @Override
    public String toString() {
        return "CycleFactory{" +
                "lessonCycle=" + serviceProductSeries.getServiceProductCycleSchema().getServiceProductType() +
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

    public ServiceProductSeriesSchema getCourse() {
        return serviceProductSeriesSchema;
    }

    public void setCostConstraintsActive(boolean constraintsActive) {
        this.costConstraints = constraintsActive;
    }

    public void setAllocationCostCalculator(CycleAllocationCalculator allocationCalculator) {
        this.allocationCostCalculator = allocationCalculator;
    }

    public KnowledgeDomainBandwidthToken getCategoryBandwidthToken() {
        return this.serviceProductSeries.getKnowledgeDomainBandwidthToken();
    }

    public ServiceProductSeriesSchema getServiceProductCycleSchema() {
        return this.serviceProductSeriesSchema;
    }

    public List<ServiceProductCycleNodeLink> getServiceProductCycleNodeLinks(CycleSubspanGroup cycleSubspanGroup) {
        return new ArrayList<>(Collections.singleton(new ServiceProductCycleNodeLink(this.serviceProductSeries, cycleSubspanGroup)));


    }

    protected TaskRequest<CycleFactory, CycleWorkerGrouping> getTaskRequestFromToken(EntryToken<CycleFactory, CycleWorkerGrouping> cycleFactoryEntryToken) {
        return pendingAllocationTokens.get(cycleFactoryEntryToken);
    }

    @Override
    public CycleFactory unboxSource() {
        return this;
    }
}