package com.futuredyme.Scheduling.TaskSources.Factories;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryTokenManager;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.GenericWorkerDomainManager;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomainManager;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Dto.StaticDeliveryAllocationItemDto;
import com.futuredyme.Entities.Metrics.BuildMetric;
import com.futuredyme.Entities.Metrics.QueueTreeNode;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesAssignment;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.EntityViews.WorkTaskTypeAreaIndexDto;
import com.futuredyme.Scheduling.Cache.AllocationContext;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleTessellatable;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.CycleSubspanGroupCostFunction;
import com.futuredyme.Scheduling.TaskSources.Factories.Managers.DeliveryAllocationTokenManager;
import com.futuredyme.Scheduling.TaskSources.Factories.Managers.FactoryMetricManager;
import com.futuredyme.Scheduling.TaskSources.Factories.Managers.IdealCycleSubspanManager;
import com.futuredyme.Scheduling.TaskSources.Interfaces.AllocationCostFunctionGenerator;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.BiFunction;
import java.util.stream.Collectors;


/**
 * Intermediary for creating a WorkProjectSeries.
 * Delegates many operations to internal components. (See ...Manager fields)
 * Principal responsibilities:
 * <ol>
 *     <li>Calculating per-CycleSubspan costs for the managed WorkProjectSeries in each auction round.</li>
 *     <li>Safely adding and removing task assignments to the WorkProjectSeries as the queue moves forwards and backwards</li>
 *     <li>Logging metrics for how many finite/infinite cost assessment were made during the build queue process.</li>
 * </ol>
 *
 * Currently, the WorkProjectSeriesFactory is agnostic about who does the task, or where the task is done.
 * To incorporate those considerations, either the offerFee signature would have to change, or the CycleWorkerGrouping would need to query that data from elsewhere.
 * */
public class WorkProjectSeriesFactory extends AbstractSchemaNodeFactory {
    private static final Logger log = LoggerFactory.getLogger(WorkProjectSeriesFactory.class);

    // TODO instead of instantiating the WorkProjectSeries directly, and delegating the assignments, use a dedicated manager class.
//    protected final WorkProjectSeries workProjectSeries;
    // TODO Replace this with a manager class that has a reference to the Master array of CycleWorkerGroupings, and a Bitset to represent the allocated CWGs.
    protected final CycleTessellatable cycleTessellatable;
    private final Set<CycleSubspanGroupIndexDto> allocationSet = new HashSet<>();
    protected final EntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping> tokenManager;
    private final SchedulingWorkProjectSeriesCache workProjectSeriesCache;
    private final WorkProjectSeriesSchema workProjectSeriesSchema;
    private final IdealCycleSubspanManager idealCycleSubspanManager;
    private final AllocationContext allocationContext;
    private final FactoryMetricManager factoryMetricManager;
    private final WorkerDomainManager<WorkProjectSeriesFactory, CycleWorkerGrouping> workerDomainManager;
    private AllocationCostFunctionGenerator allocationCostFunctionGenerator;
    private List<CycleSubspanGroupCostFunction> allocationCostFunctionList;


    public WorkProjectSeriesFactory(WorkProjectSeriesSchema workProjectSeriesSchema, @NotNull Schedule schedule, WorkSchemaNodeDto workSchemaNode, AllocationContext allocationContext) {
        super(workSchemaNode, allocationContext);
        this.workProjectSeriesSchema = workProjectSeriesSchema;
        this.workProjectSeriesCache = allocationContext.getWorkProjectSeriesCache();
        idealCycleSubspanManager = new IdealCycleSubspanManager(allocationContext.getTimetableQuery());
        this.allocationContext = allocationContext;
//        this.workProjectSeries = new WorkProjectSeries(workProjectSeriesSchema, schedule);
        this.workProjectSeriesCache.addEntry(this);

        DeliveryAllocationTokenManager deliveryAllocationTokenManager = new DeliveryAllocationTokenManager(this, workProjectSeriesSchema.getDeliveryAllocations());
        tokenManager = deliveryAllocationTokenManager;
        deliveryAllocationTokenManager.validateTokens(workProjectSeriesSchema);

        List<Integer> entryTokenSizeList = tokenManager.peekUnusedTokenQueue().stream().map(EntryToken::size).toList();
        idealCycleSubspanManager.acquireIdealCycleSubspans(entryTokenSizeList, this.getKnowledgeDomain());
        cycleTessellatable = new CycleTessellatable(new HashSet<>());
        factoryMetricManager = new FactoryMetricManager();
        workerDomainManager = new GenericWorkerDomainManager<>(this);

        removeTokensForPreviouslyFulfilledAllocations();
    }

    private KnowledgeDomain getKnowledgeDomain() {
        return workProjectSeriesSchema.getKnowledgeDomain();
    }

    /**
     * This method is specifically to pre-emptively remove any tokens that correspond to already-allocated WorkTaskSeries.
     * E.g.:
     * <ol>
     *     <li>Statically allocated CycleSubspanGroups (implemented 25/7/24).</li>
     *     <li>Partially completed WorkProjectSeries that are being completed via auto schedule (not implemented yet).</li>
     * </ol>
     *
     * <strong>Potential Pitfalls</strong>
     * <ol>
     *     <li>Could the QueueProcessor inadvertently remove these, or are they inaccessible because the taskRequest isn't reachable?</li>
     *     <li>Allocating too many/insufficient WorkTaskSeries if the auditing is incorrect.</li>
     *     <li>NoOverlapBox isn't updated with prior allocations! </li>
     * </ol>
     * */
    private void removeTokensForPreviouslyFulfilledAllocations() {
        List<StaticDeliveryAllocationItemDto> staticAllocations = getStaticAllocations();
        for (StaticDeliveryAllocationItemDto staticDeliveryAllocationItemDto : staticAllocations) {
            CycleSubspanGroupIndexDto cycleSubspanGroupIndexDto = allocationContext.getCycleSubspanGroupIndexDto(staticDeliveryAllocationItemDto.cycleSubspanGroupId());
            TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest = getTaskRequest(cycleSubspanGroupIndexDto.size().intValue());
            tokenManager.setTokenCompleted(taskRequest.getEntryToken());
            super.receiveWorkerGrouping(new CycleWorkerGrouping(cycleSubspanGroupIndexDto), taskRequest);
        }
    }

    private List<StaticDeliveryAllocationItemDto> getStaticAllocations() {
        return workProjectSeriesSchema.getStaticDeliveryAllocationItemDtos(allocationContext.getCycleId());
    }

    ;

    public void linkWorkProjectSeriesMetrics(BuildMetric buildMetric) {
        this.factoryMetricManager.linkWorkProjectSeriesMetrics(buildMetric);
    }

    @Override
    public String toString() {
        return "CycleFactory{" +
                "lessonCycle=" + getWorkProjectSeriesSchema().getWorkTaskType() +
                '}';
    }

    /**
     * It is now of critical importance that the allocationCostFunction list is void after every auction round, so it will be re-computed with the next live task request
     * */
    @Override
    @SchedulingLogic.SchedulingConstraint("Calculates desirability based on injected functions.")
    public double offerFee(CycleWorkerGrouping cycleWorkerGrouping, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        CycleSubspanGroupIndexDto cycleSubspanGroup = cycleWorkerGrouping.getCycleSubspanGroup();
        if (allocationCostFunctionList == null) acquireCostFunctionList(taskRequest);
        if (!workerDomainManager.workerGroupingIsDomainFeasible(new CycleWorkerGrouping(cycleSubspanGroup))) return Double.POSITIVE_INFINITY;
        double fee = 0D;
        for (CycleSubspanGroupCostFunction function : allocationCostFunctionList) {
//            if (function.isActive()) // Currently assuming that all cost functions that have been instantiated are applied.
                fee += function.apply(cycleSubspanGroup);
            if (fee == Double.POSITIVE_INFINITY) {
                factoryMetricManager.incrementInfinityCount(cycleSubspanGroup);
                return fee;
            }
        }
        factoryMetricManager.incrementFiniteCount(cycleSubspanGroup);
        return fee;
    }

    @Override
    public WorkProjectSeriesFactory unboxSource() {
        return this;
    }

    /**
     * These two methods seem at superfluous in the current version of this class:
     * there is no scenario where there would return different values. (Unlike other implementers of the interface.)
     * */
    @Override
    public int getTotalTaskBandwidth(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return Optional.ofNullable(getWorkTaskTypeIndexBandwidthMapForTaskRequest(taskRequest))
                .map(map -> map.get(getWorkTaskTypeIndex()))
                .orElse(
                        workProjectSeriesSchema.getProviderRequirementCount()
                );
    }

    @Override
    public int getMaxTaskBandwidth(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return Optional.ofNullable(getWorkTaskTypeIndexBandwidthMapForTaskRequest(taskRequest))
                .map(map -> map.get(getWorkTaskTypeIndex()))
                .orElse(
                        workProjectSeriesSchema.getProviderRequirementCount()
                );
    }

    @Override
    public List<WorkProjectSeriesFactory> getNodeLinks() {
        return List.of(this);
    }

    @Override
    public List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> getUnusedTokenList() {
        return getEntryTokenManager().peekUnusedTokenQueue();
    }

    public int getWorkTaskTypeIndex() {
        return Math.toIntExact(workProjectSeriesSchema.getWorkTaskType().getWorkTaskTypeIndex());
    }

    private void acquireCostFunctionList(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        log.debug(String.format("Acquiring cost function factory %d", getId()));

        if (allocationCostFunctionGenerator == null) throw new IllegalStateException("Need calculator to return cost!" + this);
        allocationCostFunctionList = allocationCostFunctionGenerator.apply(this, taskRequest);
//        if (!this.isCostConstraints())
//            allocationCostFunctionList.forEach(costFunction -> costFunction.setActive(false));
    }

    public void setAllocationCostFunctionGenerator(AllocationCostFunctionGenerator allocationCostFunctionGenerator) {
        this.allocationCostFunctionGenerator = allocationCostFunctionGenerator;
    }

    // TODO Could find the WorkProjectSeries from QueueTreeNode -> BuildMetric -> Schedule -> this.workProjectSeriesId
    public Set<WorkProjectSeriesNodeLink> establishQueueTreeNodeLink(CycleSubspanGroup cycleSubspanGroup, QueueTreeNode queueTreeNode) {
        return factoryMetricManager.establishQueueTreeNodeLink(cycleSubspanGroup, queueTreeNode);
    }

    @Override
    protected WorkerDomainManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getWorkerDomainManager() {
        return this.workerDomainManager;
    }

    @SchedulingLogic.SchedulingConstraint("Hard: LessonCycles must allocate within their constraining box.")
    @Override
    public void update() {
        super.update();
    }

    @Override
    protected EntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getEntryTokenManager() {
        return this.tokenManager;
    }

    @Override
    public void receiveWorkerGrouping(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        voidCostFunctionList();
        // TODO: This would become int
        CycleSubspanGroupIndexDto cycleSubSpanGroup = workerGrouping.unboxWorkerGrouping(taskRequest).getCycleSubspanGroup();
        boolean registryCheck = workProjectSeriesCache.addCycleSubspanGroupToSeries(cycleSubSpanGroup, this);
        if (!registryCheck) {
            throw new IllegalArgumentException(String.format("Attempted to add overlapping period, %s,  to WorkProjectSeriesFactory: %s", workerGrouping, this));
        }
        super.receiveWorkerGrouping(workerGrouping, taskRequest);
        getIdealCycleSubspanManager().decrementIdealPeriods();
    }

    private void voidCostFunctionList() {
        allocationCostFunctionList = null;
    }

    public IdealCycleSubspanManager getIdealCycleSubspanManager() {
        return idealCycleSubspanManager;
    }

    @Override
    protected Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> getCanTessellate() {
        return this.cycleTessellatable.getShape();
    }

    @Override
    public void recallWorkerGrouping(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        CycleSubspanGroupIndexDto cycleSubSpanGroup = workerGrouping.unboxWorkerGrouping(taskRequest).getCycleSubspanGroup();
        workProjectSeriesCache.removeCycleSubspanGroupFromSeries(cycleSubSpanGroup, this);

        super.recallWorkerGrouping(workerGrouping, taskRequest);
        idealCycleSubspanManager.incrementIdealPeriod();
    }

    @Override
    protected TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> processTaskRequestQuery(@Nullable Integer size) {
        TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest = size == null ? getEntryTokenManager().getNextUnallocatedTask() : getEntryTokenManager().getTaskOfSize(size);
        Map<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, Map<Integer, Integer>> workTaskTypeBandwidthMap = getWorkTaskTypeIndexBandwidthMapForTaskRequest();
        HashSet<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskRequests = new HashSet<>(workTaskTypeBandwidthMap.keySet());
        int sizeBefore = workTaskTypeBandwidthMap.size();
        Map<Integer, Integer> baselineBandwidthMap = workTaskTypeBandwidthMap.computeIfAbsent(taskRequest, k -> new HashMap<>());
        int sizeAfter = workTaskTypeBandwidthMap.size();
        if (sizeBefore == sizeAfter) {
            throw new IllegalStateException("Why didn't the map increase in size?");
        }
        int baselineBandwidth = getBaselineBandwidth();
        baselineBandwidthMap.compute(getWorkTaskTypeIndex(), (k, v) -> v == null ? baselineBandwidth : v + baselineBandwidth);
        return taskRequest;
    }

    @Override
    public int hashCode() {
        return Objects.hash(31, getId());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkProjectSeriesFactory workProjectSeriesFactory)) return false;
        return Objects.equals(getId(), workProjectSeriesFactory.getId());
    }

    public int getBaselineBandwidth() {
        return getWorkProjectSeriesSchema().getProviderRequirementCount();
    }

    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }

    public Integer getWorkTaskTypeIndex(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return getWorkTaskTypeIndex();
    }

    public boolean checkForSelfOverlap(CycleSubspanGroup cycleSubspanGroup) {
        // TODO : reimplemet using Set/Bitset
        return false;
    }

    @Override
    public List<Integer> getWorkTaskTypeIndicesForRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return List.of(getWorkTaskTypeIndex());
    }

    @Override
    public List<WorkProjectSeriesAssignment> mapToAssignment(BiFunction<WorkProjectSeriesFactory, com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto, WorkProjectSeriesAssignment> assignmentMapper) {
        return List.of(assignmentMapper.apply(this, getWorkSchemaNode()));
    }

    @Override
    public void signalQueueStepBegin() {
        voidCostFunctionList();
    }

    public Set<CycleSubspanGroupIndexDto> getAllocationSet() {
        return Set.copyOf(allocationSet);
    }

    public Set<Integer> getCycleSubspanIndexAllocationSet() {
        return getAllocationSet().stream().map(CycleSubspanGroupIndexDto::getCycleSubspanIndexIntSet).flatMap(Collection::stream).collect(Collectors.toSet());
    }

    public boolean addAllocation(CycleSubspanGroupIndexDto cycleSubSpanGroup) {
        return allocationSet.add(cycleSubSpanGroup);
    }


    public int getAssetClassificationId() {
        return allocationContext.getAssetClassificationForWorkTaskTypeIndex(getWorkTaskTypeIndex());
    }

    public int getProviderClassificationId() {
        return allocationContext.getPartyClassificationForWorkTaskTypeIndex(getWorkTaskTypeIndex());
    }

    public boolean removeAllocation(CycleSubspanGroupIndexDto cycleSubSpanGroup) {
        return allocationSet.remove(cycleSubSpanGroup);
    }
}