package com.futuredyme.EducationScheduling.Cycle;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.Tessellation.Observer;
import com.futuredyme.Algorithms.Tessellation.ResourceMonitor;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.EducationScheduling.Cycle.AllocationCostFunctions.AllocationCostFunction;
import com.futuredyme.EducationScheduling.Functions.TimetableQuery;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Metrics.BuildMetric;
import com.futuredyme.Entities.Metrics.QueueTreeNode;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesMetric;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class WorkProjectSeriesFactory implements TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping>, Observer {

    static private final ConcurrentHashMap<KnowledgeDomain, AtomicInteger> serviceProductBasisLessonCounterMap = new ConcurrentHashMap<>();

    protected final WorkProjectSeries workProjectSeries;

    protected final CycleTessellatable cycleTessellatable;

    protected final EntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping> tokenManager = new EntryTokenManager<>(this);

    protected final Map<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>, DeliveryAllocation> tokenToDeliveryAllocationMap = new HashMap<>();

    protected final TimetableQuery timetableQuery;
    private final WorkProjectSeriesCache workProjectSeriesCache;
    private final WorkProjectSeriesSchema workProjectSeriesSchema;
    private final Deque<CycleSubspan> idealPeriods = new ArrayDeque<>();
    private final Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> unusedWorkerDomains = new HashSet<>();
    private final Map<WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping>, Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>>> usedDomainMap = new HashMap<>();
    private final Deque<CycleSubspan> assignedIdealPeriods = new ArrayDeque<>();
    private final Map<CycleSubspanGroup, WorkProjectSeriesMetric> subspanGroupWorkProjectSeriesMetricMap = new HashMap<>();
    private final Map<CycleSubspanGroup, Integer> cycleSubspanGroupInfinityCountMap = new HashMap<>();
    private final Map<CycleSubspanGroup, Integer> cycleSubspanGroupFiniteCountMap = new HashMap<>();
    private NoOverlapDomainBox boxToConstrainCycle;
    private CycleFactoryToAllocationCostFunctionListConvertor allocationCostCalculator;
    private List<AllocationCostFunction> allocationCostFunctionList;
    private ResourceMonitor resourceMonitor;
    private boolean costConstraints = true;
    private boolean domainConstraint = true;
    public WorkProjectSeriesFactory(WorkProjectSeriesSchema workProjectSeriesSchema, WorkProjectSeriesCache workProjectSeriesCache, TimetableQuery queryEngine, @NotNull Schedule schedule) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
        this.workProjectSeriesCache = workProjectSeriesCache;

        this.timetableQuery = queryEngine;
        this.workProjectSeries = new WorkProjectSeries(workProjectSeriesSchema, schedule);
        workProjectSeriesCache.addEntry(this.workProjectSeries);



        // Initialise seed and rotate to dis-align cycles in the same subject.
        setRequiredLessons();


        cycleTessellatable = new CycleTessellatable(workProjectSeries);
    }

    private void setRequiredLessons() {
        List<DeliveryAllocation> deliveryAllocations = workProjectSeriesSchema.getDeliveryAllocations();
        List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> lessonsTokens = deliveryAllocations.stream().map(deliveryAllocation -> {
            List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> list = Stream.generate(() -> new EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>(deliveryAllocation.getSize())).limit(deliveryAllocation.getCount()).toList();
            list.forEach(token -> tokenToDeliveryAllocationMap.put(token, deliveryAllocation));
            return list;
        }).flatMap(List::stream).toList();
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

    public void linkWorkProjectSeriesMetrics(BuildMetric buildMetric) {
        HashSet<CycleSubspanGroup> cycleSubspanGroups = new HashSet<>(cycleSubspanGroupInfinityCountMap.keySet());
        cycleSubspanGroups.addAll(cycleSubspanGroupFiniteCountMap.keySet());
        cycleSubspanGroups.forEach(cycleSubspanGroup -> {
            Integer finiteCount = Optional.ofNullable(cycleSubspanGroupFiniteCountMap.get(cycleSubspanGroup)).orElse(0);
            Integer infinityCount = Optional.ofNullable(cycleSubspanGroupInfinityCountMap.get(cycleSubspanGroup)).orElse(0);
            subspanGroupWorkProjectSeriesMetricMap.computeIfAbsent(cycleSubspanGroup, k -> new WorkProjectSeriesMetric(this.workProjectSeries, cycleSubspanGroup, finiteCount, infinityCount, buildMetric));
        });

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
        Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> domainsWithAvailability = getBoxConstrainingCycle().getDomainsWithAvailability();
        unusedWorkerDomains.clear();
        unusedWorkerDomains.addAll(domainsWithAvailability);
        unusedWorkerDomains.removeAll(usedDomainMap.values().stream().flatMap(Set::stream).collect(Collectors.toSet()));
        }
        acquireCostFunctionList();
    }

    @Nullable
    public TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> getBoxConstrainingCycle() {
        return boxToConstrainCycle;
    }

    private void acquireCostFunctionList() {
        allocationCostFunctionList = allocationCostCalculator.apply(this);
        if (!costConstraints)
            allocationCostFunctionList.forEach(costFunction -> costFunction.setActive(false));
    }

    @Override
    public TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> getLargestUnallocatedTask() {
        return tokenManager.getLargestUnallocatedTask();
    }

    @Override
    public TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> getTaskOfSize(int size) {
        return tokenManager.getTaskOfSize(size);
    }

    @Override
    public void receiveWorkerGrouping(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping> entryToken = taskRequest.getEntryToken();
        Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> availableWorkers;
        if (boxToConstrainCycle != null) {
            availableWorkers = boxToConstrainCycle.getUnAssignedWorkersFullHierarchy();
            if (availableWorkers.containsAll(workerGrouping.getWorkers())) {
                boxToConstrainCycle.assignWorkerGrouping(workerGrouping, this.cycleTessellatable);
            } else {
                throw new IllegalArgumentException("Worker not available for assignment");
            }
        }
        CycleSubspanGroup cycleSubSpanGroup = workerGrouping.unboxWorkerGrouping(taskRequest).getCycleSubspanGroup();
        boolean registryCheck = workProjectSeriesCache.addLessonToCycle(cycleSubSpanGroup, workProjectSeries);
        if (!registryCheck) {
            throw new IllegalArgumentException(String.format("Attempted to add overlapping period, %s,  to WorkProjectSeries: %s", workerGrouping, workProjectSeries));
        }
        removeDomainAvailability(workerGrouping);

        // TODO SORT OUT FIXED CYCLE CREATION TO AVOID BACK DOOR BUGS.
        tokenManager.setTokenCompleted(entryToken);

        decrementIdealPeriods();
    }

    @SchedulingLogic.SchedulingConstraint("One lesson per domain.")
    private void removeDomainAvailability(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> acquiredWorkerGrouping) {
        if (boxToConstrainCycle == null) {
            return;
        }
        if (domainConstraint) {
            Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> domainsUsed = boxToConstrainCycle.getDomains(acquiredWorkerGrouping);
            unusedWorkerDomains.removeAll(domainsUsed);
            usedDomainMap.put(acquiredWorkerGrouping, domainsUsed);
        }
    }

    private void decrementIdealPeriods() {
        if (idealPeriods.isEmpty())
            throw new IllegalStateException("Cannot decrement - no more ideal periods." + this);
        CycleSubspan cycleSubSpan = idealPeriods.poll();
        assignedIdealPeriods.push(cycleSubSpan);
    }

    @Override
    public void recallWorkerGrouping(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        CycleSubspanGroup cycleSubSpanGroup = workerGrouping.unboxWorkerGrouping(taskRequest).getCycleSubspanGroup();
        workProjectSeriesCache.removeLessonFromCycle(cycleSubSpanGroup, this.workProjectSeries);

        tokenManager.undoCompletedToken(taskRequest);
        if (boxToConstrainCycle != null) {
            boxToConstrainCycle.assignWorkerGrouping(workerGrouping, null);
        }
        restoreDomainAvailability(workerGrouping);
        incrementIdealPeriod();
    }

    private void restoreDomainAvailability(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> recalledCycleSubspanGroup) {
        if (boxToConstrainCycle == null) {
            return;
        }
        if (domainConstraint) {
            Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> removedDomains = usedDomainMap.remove(recalledCycleSubspanGroup);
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

    @Override
    public WorkProjectSeriesFactory unboxSource() {
        return this;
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
    public Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> getUnusedDomains() {
        return Collections.unmodifiableSet(unusedWorkerDomains);
    }

    @Override
    public List<WorkProjectSeriesFactory> getNodeLinks() {
        return List.of(this);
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
        if (!(o instanceof WorkProjectSeriesFactory workProjectSeriesFactory)) return false;
        return Objects.equals(workProjectSeries, workProjectSeriesFactory.getWorkProjectSeries());
    }

    protected WorkProjectSeries getWorkProjectSeries() {
        return workProjectSeries;
    }

    @Override
    public String toString() {
        return "CycleFactory{" +
                "lessonCycle=" + workProjectSeries.getServiceProductCycleSchema().getWorkTaskType() +
                '}';
    }

    public void setBoxToConstrainCycle(NoOverlapDomainBox boxToConstrainCycle) {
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

    private void acquireDomains(TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> boxToConstrainCycle) {
        Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerDomains = boxToConstrainCycle.getDomainsWithAvailability();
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
        return true;
//        if (!domainConstraint) return true;
//        return candidateTime.streamPeriods().allMatch(tP ->
//                unusedWorkerDomains.stream().anyMatch(domain -> domain.workersInThisDomain().stream().map().contains(new CycleWorker(tP)))
//    return unusedWorkerDomains.stream().anyMatch(domain -> domain.getAllSubDomains().stream().anyMatch(wg -> wg.boxedWorkerGroupingIsEqual(new CycleWorkerGrouping(candidateTime))));
//        );
    }

    public String getSubjectName() {
        return getWorkProjectSeriesSchema().getWorkTaskType().getKnowledgeDomain().getName();
    }

    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }

    public void setCostConstraintsActive(boolean constraintsActive) {
        this.costConstraints = constraintsActive;
    }

    public void setAllocationCostCalculator(CycleFactoryToAllocationCostFunctionListConvertor allocationCalculator) {
        this.allocationCostCalculator = allocationCalculator;
    }

    public WorkTaskTypeBandwidthToken getCategoryBandwidthToken() {
        return this.workProjectSeries.getKnowledgeDomainBandwidthToken();
    }



    public Set<WorkProjectSeriesNodeLink> establishQueueTreeNodeLink(CycleSubspanGroup cycleSubspanGroup, QueueTreeNode queueTreeNode) {
        return new HashSet<>(Collections.singleton(new WorkProjectSeriesNodeLink(this.workProjectSeries, cycleSubspanGroup, queueTreeNode)));


    }

    public WorkTaskType getWorkTaskType(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return tokenToDeliveryAllocationMap.get(taskRequest.getEntryToken()).getWorkTaskType();
    }

    public boolean checkForSelfOverlap(CycleSubspanGroup cycleSubspanGroup) {
        Set<CycleSubspan> cycleSubspansCache = new HashSet<>(this.workProjectSeries.getCycleSubspansCache());
        Set<CycleSubspan> cycleSubSpans = cycleSubspanGroup.getCycleSubSpans();
        for (CycleSubspan cycleSubSpan : cycleSubSpans) {
            if (cycleSubspansCache.contains(cycleSubSpan))
                return true;
        }
        return false;
    }
}