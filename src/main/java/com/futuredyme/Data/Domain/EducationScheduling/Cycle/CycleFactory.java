package com.futuredyme.Data.Domain.EducationScheduling.Cycle;

import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.BuildMetric;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.QueueTreeNode;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.WorkProjectSeriesMetric;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Data.Generic.Calendar.Schedule;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.AllocationCostFunctions.AllocationCostFunction;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Algorithms.Tessellation.ResourceMonitor;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.*;
import com.futuredyme.Data.Generic.Time.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Time.CycleSubspan;
import com.futuredyme.Data.Domain.EducationScheduling.Functions.TimetableQuery;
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
import java.util.stream.Stream;

public class CycleFactory implements TaskSource<CycleFactory, CycleWorkerGrouping>, Observer {

    static private final ConcurrentHashMap<KnowledgeDomain, AtomicInteger> serviceProductBasisLessonCounterMap = new ConcurrentHashMap<>();

    protected final WorkProjectSeries workProjectSeries;

    protected final CycleTessellatable cycleTessellatable;

    protected final EntryTokenManager<CycleFactory, CycleWorkerGrouping> tokenManager = new EntryTokenManager<>(this);
    private final ServiceProductCycleCache cyclesRegistry;
    private final WorkProjectSeriesSchema workProjectSeriesSchema;
    private final Deque<CycleSubspan> idealPeriods = new ArrayDeque<>();
    private final Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> unusedWorkerDomains = new HashSet<>();
    private final Map<CycleSubspanGroup, Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>>> usedDomainMap = new HashMap<>();
    private final Deque<CycleSubspan> assignedIdealPeriods = new ArrayDeque<>();
    protected final TimetableQuery timetableQuery;
    private AbstractCycleBox boxToConstrainCycle;
    private CachedAllocationDataAggregator allocationCostCalculator;
    private List<AllocationCostFunction> allocationCostFunctionList;
    private ResourceMonitor resourceMonitor;
    private boolean costConstraints = true;
    private boolean domainConstraint = true;

    private final Map<CycleSubspanGroup, WorkProjectSeriesMetric> subspanGroupWorkProjectSeriesMetricMap = new HashMap<>();

    public void linkWorkProjectSeriesMetrics(BuildMetric buildMetric) {
        HashSet<CycleSubspanGroup> cycleSubspanGroups = new HashSet<>(cycleSubspanGroupInfinityCountMap.keySet());
        cycleSubspanGroups.addAll(cycleSubspanGroupFiniteCountMap.keySet());
        cycleSubspanGroups.forEach(cycleSubspanGroup -> {
            Integer finiteCount = Optional.ofNullable(cycleSubspanGroupFiniteCountMap.get(cycleSubspanGroup)).orElse(0);
            Integer infinityCount = Optional.ofNullable(cycleSubspanGroupInfinityCountMap.get(cycleSubspanGroup)).orElse(0);
            subspanGroupWorkProjectSeriesMetricMap.computeIfAbsent(cycleSubspanGroup, k -> new WorkProjectSeriesMetric(this.workProjectSeries, cycleSubspanGroup, finiteCount, infinityCount, buildMetric));
        });

    }

    private final Map<CycleSubspanGroup, Integer> cycleSubspanGroupInfinityCountMap = new HashMap<>();
    private final Map<CycleSubspanGroup, Integer> cycleSubspanGroupFiniteCountMap = new HashMap<>();

    public CycleFactory(WorkProjectSeriesSchema workProjectSeriesSchema, ServiceProductCycleCache cyclesRegistry, TimetableQuery queryEngine,@NotNull Schedule schedule) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
        this.cyclesRegistry = cyclesRegistry;

        this.timetableQuery = queryEngine;
        this.workProjectSeries = new WorkProjectSeries(workProjectSeriesSchema, schedule);
        cyclesRegistry.addEntry(this.workProjectSeries);



        // Initialise seed and rotate to dis-align cycles in the same subject.
        setRequiredLessons();


        cycleTessellatable = new CycleTessellatable(workProjectSeries);
    }

    private void setRequiredLessons() {
        List<DeliveryAllocation> deliveryAllocations = workProjectSeriesSchema.getDeliveryAllocations();
        List<EntryToken<CycleFactory, CycleWorkerGrouping>> lessonsTokens = deliveryAllocations.stream().flatMap(deliveryAllocation -> Stream.generate(() -> new EntryToken<CycleFactory, CycleWorkerGrouping>(deliveryAllocation.getSize())).limit(deliveryAllocation.getCount())).toList();
        tokenManager.addAll(lessonsTokens);

        if (tokenManager.hasNoUnusedTokens()) {
            throw new IllegalArgumentException("Required lessons must be at least 1");
        }
        setIdealPeriods(tokenManager.getUnusedTokens().stream().map(EntryToken::size).toList());
        int totalAuctionTokenValue = tokenManager.getUnusedTokensValue();
        if (totalAuctionTokenValue != workProjectSeriesSchema.getDeliveryAllocationsPerCycle())
            throw new IllegalStateException("Not enough tokens were generated to begin with!");


        setProviderBandwidth(new WorkTaskTypeBandwidthToken(
                UUID.randomUUID(),
                workProjectSeriesSchema.getDefaultSchemaBandwidth(),
                workProjectSeriesSchema.getWorkTaskType()
                )
        );
    }

    private void setIdealPeriods(List<Integer> lessonAllocationTokens) {
        KnowledgeDomain subject = workProjectSeries.getKnowledgeDomain();
        AtomicInteger atomicInteger = serviceProductBasisLessonCounterMap.computeIfAbsent(subject, k -> new AtomicInteger());
        for (int idealLessonIndex = 0; idealLessonIndex < lessonAllocationTokens.size(); idealLessonIndex++) {
            idealPeriods.add(timetableQuery.getIdealPeriod(atomicInteger.getAndIncrement()));
        }
    }

    public void setProviderBandwidth(WorkTaskTypeBandwidthToken providerBandwidth) {
        this.workProjectSeries.setKnowledgeDomainBandwidthToken(providerBandwidth);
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
        if ((tokenManager.hasNoUnusedTokens() && tokenManager.hasNoPendingTokens())) {
            return;
        } if (getBoxConstrainingCycle() != null) {
        @SchedulingLogic.SchedulingConstraint("Hard: LessonCycles must allocate within their constraining box.")
        Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> domainsWithAvailability = getBoxConstrainingCycle().getDomainsWithAvailability();
        unusedWorkerDomains.clear();
        unusedWorkerDomains.addAll(domainsWithAvailability);
        unusedWorkerDomains.removeAll(usedDomainMap.values().stream().flatMap(Set::stream).collect(Collectors.toSet()));
        }
        acquireCostFunctionList();
    }

    private void acquireCostFunctionList() {
        allocationCostFunctionList = allocationCostCalculator.apply(this);
        if (!costConstraints)
            allocationCostFunctionList.forEach(costFunction -> costFunction.setActive(false));
    }

    @Override
    public TaskRequest<CycleFactory, CycleWorkerGrouping> getLargestUnallocatedTask() {
        return tokenManager.getLargestUnallocatedTask();
    }

    @Override
    public TaskRequest<CycleFactory, CycleWorkerGrouping> getTaskOfSize(int size) {
        return tokenManager.getTaskOfSize(size);
    }

    @Override
    public void receiveWorkerGrouping(@NotNull WorkerGrouping<CycleFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<CycleFactory, CycleWorkerGrouping> taskRequest) {
        EntryToken<CycleFactory, CycleWorkerGrouping> entryToken = taskRequest.getEntryToken();
        Set<Worker<CycleFactory, CycleWorkerGrouping>> availableWorkers;
        if (boxToConstrainCycle != null) {
            availableWorkers = boxToConstrainCycle.getUnMappedWorkersFullHierarchy();
            if (availableWorkers.containsAll(workerGrouping.getWorkers())) {
                boxToConstrainCycle.assignWorkerGrouping(workerGrouping, this.cycleTessellatable);
            } else {
                throw new IllegalArgumentException("Worker not available for assignment");
            }
        }
        CycleSubspanGroup cycleSubSpanGroup = workerGrouping.unboxWorkerGrouping(taskRequest).getCycleSubspanGroup();
        boolean registryCheck = cyclesRegistry.addLessonToCycle(cycleSubSpanGroup, workProjectSeries);
        if (!registryCheck) {
            throw new IllegalArgumentException(String.format("Attempted to add overlapping period, %s,  to WorkProjectSeries: %s", workerGrouping, workProjectSeries));
        }
        removeDomainAvailability(cycleSubSpanGroup);

        // TODO SORT OUT FIXED CYCLE CREATION TO AVOID BACK DOOR BUGS.
        tokenManager.setTokenCompleted(entryToken);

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
        cyclesRegistry.removeLessonFromCycle(cycleSubSpanGroup, this.workProjectSeries);

        tokenManager.undoCompletedToken(taskRequest);
        if (boxToConstrainCycle != null) {
            boxToConstrainCycle.assignWorkerGrouping(new CycleWorkerGrouping(cycleSubSpanGroup), null);
        }
        restoreDomainAvailability(cycleSubSpanGroup);
        incrementIdealPeriod();
    }

    @Override
    public boolean hasTokensOfSize(int tokenSize) {
        return tokenManager.hasTokensOfSize(tokenSize);
    }

    @Override
    public int getTotalTaskBandwidth() {
        if (boxToConstrainCycle == null) return 1;
        return workProjectSeries.getKnowledgeDomainBandwidthToken().getValue();
    }

    @Override
    public int getMaxTaskBandwidth() {
        if (boxToConstrainCycle == null) return 1;
        return workProjectSeries.getKnowledgeDomainBandwidthToken().getValue();
    }

    @Override
    public int getMaxUnallocatedTokenSize() {
        return tokenManager.getMaxUnallocatedTokenSize();
    }

    @Override
    public int countTokensOfSize(int tokenSize) {
        return tokenManager.countTokensOfSize(tokenSize);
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
    public WorkProjectSeries build() {
        if (!this.workProjectSeries.getCompletedStatus()) {

            if (workProjectSeriesSchema.getDeliveryAllocationsPerCycle() != workProjectSeries.getCycleSubspansCache().size())
                throw new IllegalStateException(
                        "Cannot build " +
                                this.workProjectSeries +
                                " insufficient periods have been allocated."
                );
            this.workProjectSeries.setCompletedStatus(true);
        }
        return this.workProjectSeries;
    }

    @Override
    public int hashCode() {
        return Objects.hash(workProjectSeries);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleFactory cycleFactory)) return false;
        return Objects.equals(workProjectSeries, cycleFactory.getServiceProductCycle());
    }

    protected WorkProjectSeries getServiceProductCycle() {
        return workProjectSeries;
    }

    @Override
    public String toString() {
        return "CycleFactory{" +
                "lessonCycle=" + workProjectSeries.getServiceProductCycleSchema().getWorkTaskType() +
                '}';
    }

    @Nullable
    public TessellationBox<CycleFactory, CycleWorkerGrouping> getBoxConstrainingCycle() {
        return boxToConstrainCycle;
    }

    public void setBoxToConstrainCycle(AbstractCycleBox boxToConstrainCycle) {
        this.boxToConstrainCycle = boxToConstrainCycle;
        if (resourceMonitor != null) this.resourceMonitor.removeObserver(this);
        if (boxToConstrainCycle != null) {
            setResourceMonitor(boxToConstrainCycle);
            acquireDomains(boxToConstrainCycle);
        } else {
            this.domainConstraint = false;
        }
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
        if (!lessonTimeIsDomainFeasible(cycleSubSpanGroup)) return Double.POSITIVE_INFINITY;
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

@SchedulingLogic.SchedulingConstraint("Domain usage - ignored when managed by a CarouselFactory")
    private boolean lessonTimeIsDomainFeasible(CycleSubspanGroup candidateTime) {
        if (!domainConstraint) return true;
        return candidateTime.streamPeriods().allMatch(tP ->
                unusedWorkerDomains.stream().anyMatch(domain -> domain.workersInThisDomain().contains(new CycleWorker(tP))));
    }

    public String getSubjectName() {
        return getCourse().getWorkTaskType().getKnowledgeDomain().getName();
    }

    public WorkProjectSeriesSchema getCourse() {
        return workProjectSeriesSchema;
    }

    public void setCostConstraintsActive(boolean constraintsActive) {
        this.costConstraints = constraintsActive;
    }

    public void setAllocationCostCalculator(CachedAllocationDataAggregator allocationCalculator) {
        this.allocationCostCalculator = allocationCalculator;
    }

    public WorkTaskTypeBandwidthToken getCategoryBandwidthToken() {
        return this.workProjectSeries.getKnowledgeDomainBandwidthToken();
    }

    public WorkProjectSeriesSchema getServiceProductCycleSchema() {
        return this.workProjectSeriesSchema;
    }

    public Set<WorkProjectSeriesNodeLink> establishQueueTreeNodeLink(CycleSubspanGroup cycleSubspanGroup, QueueTreeNode queueTreeNode) {
        return new HashSet<>(Collections.singleton(new WorkProjectSeriesNodeLink(this.workProjectSeries, cycleSubspanGroup, queueTreeNode)));


    }

    @Override
    public CycleFactory unboxSource() {
        return this;
    }
}