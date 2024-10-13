package com.futuredyme.Scheduling.TaskSources.Factories;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryTokenManager;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.GenericWorkerDomainManager;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomainManager;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Metrics.BuildMetric;
import com.futuredyme.Entities.Metrics.QueueTreeNode;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesAssignment;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import com.futuredyme.Scheduling.Cache.TimetableQuery;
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
    protected final WorkProjectSeries workProjectSeries;
    protected final CycleTessellatable cycleTessellatable;
    protected final EntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping> tokenManager;
    private final SchedulingWorkProjectSeriesCache workProjectSeriesCache;
    private final WorkProjectSeriesSchema workProjectSeriesSchema;
    private final IdealCycleSubspanManager idealCycleSubspanManager;
    private final FactoryMetricManager factoryMetricManager;
    private final WorkerDomainManager<WorkProjectSeriesFactory, CycleWorkerGrouping> workerDomainManager;
    private AllocationCostFunctionGenerator allocationCostFunctionGenerator;
    private List<CycleSubspanGroupCostFunction> allocationCostFunctionList;
    public WorkProjectSeriesFactory(WorkProjectSeriesSchema workProjectSeriesSchema, SchedulingWorkProjectSeriesCache workProjectSeriesCache, TimetableQuery timetableQuery, @NotNull Schedule schedule, WorkSchemaNode workSchemaNode) {
        super(workSchemaNode);
        this.workProjectSeriesSchema = workProjectSeriesSchema;
        this.workProjectSeriesCache = workProjectSeriesCache;
        idealCycleSubspanManager = new IdealCycleSubspanManager(timetableQuery);
        this.workProjectSeries = new WorkProjectSeries(workProjectSeriesSchema, schedule);
        workProjectSeriesCache.addEntry(this.workProjectSeries);

        DeliveryAllocationTokenManager deliveryAllocationTokenManager = new DeliveryAllocationTokenManager(this, workProjectSeriesSchema.getDeliveryAllocations());
        tokenManager = deliveryAllocationTokenManager;
        deliveryAllocationTokenManager.validateTokens(workProjectSeriesSchema);

        List<Integer> entryTokenSizeList = tokenManager.peekUnusedTokenQueue().stream().map(EntryToken::size).toList();
        idealCycleSubspanManager.acquireIdealCycleSubspans(entryTokenSizeList, workProjectSeries.getKnowledgeDomain());
        cycleTessellatable = new CycleTessellatable(workProjectSeries);
        factoryMetricManager = new FactoryMetricManager(this.workProjectSeries);
        workerDomainManager = new GenericWorkerDomainManager<>(this);

        removeTokensForPreviouslyFulfilledAllocations();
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
        for (WorkTaskSeries workTaskSeries : workProjectSeries.getWorkTaskSeriesSetView()) {
            TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest = getTaskRequest(workTaskSeries.getSize());
            tokenManager.setTokenCompleted(taskRequest.getEntryToken());
            super.receiveWorkerGrouping(new CycleWorkerGrouping(workTaskSeries.getCycleSubspanGroup()), taskRequest);
        }
    }

    ;

    public void linkWorkProjectSeriesMetrics(BuildMetric buildMetric) {
        this.factoryMetricManager.linkWorkProjectSeriesMetrics(buildMetric);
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
        return Optional.ofNullable(getTaskRequestToWorkTaskTypeBandwidthMap(taskRequest))
                .map(map -> map.get(workProjectSeriesSchema.getWorkTaskType()))
                .orElse(
                        workProjectSeriesSchema.getProviderRequirementCount()
                );
    }

    @Override
    public int getMaxTaskBandwidth(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return Optional.ofNullable(getTaskRequestToWorkTaskTypeBandwidthMap(taskRequest))
                .map(map -> map.get(workProjectSeriesSchema.getWorkTaskType()))
                .orElse(
                        workProjectSeriesSchema.getProviderRequirementCount()
                );
    }

    @Override
    protected TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> processTaskRequestQuery(@Nullable Integer size) {
        var taskRequest = size == null ? getEntryTokenManager().getNextUnallocatedTask() : getEntryTokenManager().getTaskOfSize(size);
        var workTaskTypeBandwidthMap = getTaskRequestToWorkTaskTypeBandwidthMap();
        HashSet<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskRequests = new HashSet<>(workTaskTypeBandwidthMap.keySet());
        int sizeBefore = workTaskTypeBandwidthMap.size();
        Map<WorkTaskType, Integer> baselineBandwidthMap = workTaskTypeBandwidthMap.computeIfAbsent(taskRequest, k -> new HashMap<>());
        int sizeAfter = workTaskTypeBandwidthMap.size();
        if (sizeBefore == sizeAfter) {
            throw new IllegalStateException("Why didn't the map increase in size?");
        }
        int baselineBandwidth = getBaselineBandwidth();
        baselineBandwidthMap.compute(workProjectSeriesSchema.getWorkTaskType(), (k, v) -> v == null ? baselineBandwidth : v + baselineBandwidth);
        return taskRequest;
    }

    @Override
    public List<WorkProjectSeriesFactory> getNodeLinks() {
        return List.of(this);
    }

    @Override
    @SchedulingLogic.SchedulingConstraint("Hard: Cannot build incomplete cycles.")
    public List<WorkProjectSeries> build() {
        if (!this.workProjectSeries.getCompletedStatus()) {
            if (workProjectSeriesSchema.getDeliveryAllocationsPerCycle() != workProjectSeries.getCycleSubspanSetView().size())
                throw new IllegalStateException(
                        "Cannot build " +
                                this.workProjectSeries +
                                " insufficient periods have been allocated."
                );
            this.workProjectSeries.setCompletedStatus(true);
        }
        return List.of(this.workProjectSeries);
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

    public WorkProjectSeries getWorkProjectSeries() {
        return workProjectSeries;
    }

    @Override
    public String toString() {
        return "CycleFactory{" +
                "lessonCycle=" + workProjectSeries.getWorkProjectSeriesSchema().getWorkTaskType() +
                '}';
    }

    /**
     * It is now of critical importance that the allocationCostFunction list is void after every auction round, so it will be re-computed with the next live task request
     * */
    @Override
    @SchedulingLogic.SchedulingConstraint("Calculates desirability based on injected functions.")
    public int offerFee(CycleWorkerGrouping cycleWorkerGrouping, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        CycleSubspanGroup cycleSubspanGroup = cycleWorkerGrouping.getCycleSubspanGroup();
        if (allocationCostFunctionList == null) acquireCostFunctionList(taskRequest);
        if (!workerDomainManager.workerGroupingIsDomainFeasible(new CycleWorkerGrouping(cycleSubspanGroup))) return Integer.MAX_VALUE;
        int fee = 0;
        for (CycleSubspanGroupCostFunction function : allocationCostFunctionList) {
//            if (function.isActive()) // Currently assuming that all cost functions that have been instantiated are applied.
                fee = TaskCost.cappedSum(fee, function.apply(cycleSubspanGroup)); // Probably this line cause overrun.
            if (fee == Integer.MAX_VALUE) {
                factoryMetricManager.incrementInfinityCount(cycleSubspanGroup);
                return fee;
            }
        }
        factoryMetricManager.incrementFiniteCount(cycleSubspanGroup);
        return fee;
    }

    public void setAllocationCostFunctionGenerator(AllocationCostFunctionGenerator allocationCostFunctionGenerator) {
        this.allocationCostFunctionGenerator = allocationCostFunctionGenerator;
    }

    public Set<WorkProjectSeriesNodeLink> establishQueueTreeNodeLink(CycleSubspanGroup cycleSubspanGroup, QueueTreeNode queueTreeNode) {
        return factoryMetricManager.establishQueueTreeNodeLink(cycleSubspanGroup, queueTreeNode);
    }

    @Override
    public void receiveWorkerGrouping(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        voidCostFunctionList();
        CycleSubspanGroup cycleSubSpanGroup = workerGrouping.unboxWorkerGrouping(taskRequest).getCycleSubspanGroup();
        boolean registryCheck = workProjectSeriesCache.addCycleSubspanGroupToSeries(cycleSubSpanGroup, workProjectSeries);
        if (!registryCheck) {
            throw new IllegalArgumentException(String.format("Attempted to add overlapping period, %s,  to WorkProjectSeries: %s", workerGrouping, workProjectSeries));
        }
        super.receiveWorkerGrouping(workerGrouping, taskRequest);
        getIdealCycleSubspanManager().decrementIdealPeriods();
    }

    private void voidCostFunctionList() {
        allocationCostFunctionList = null;
    }

    @Override
    protected CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> getCanTessellate() {
        return this.cycleTessellatable;
    }

    @Override
    public List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> getUnusedTokenList() {
        return getEntryTokenManager().peekUnusedTokenQueue();
    }

    @Override
    protected WorkerDomainManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getWorkerDomainManager() {
        return this.workerDomainManager;
    }

    @Override
    protected EntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getEntryTokenManager() {
        return this.tokenManager;
    }

    @SchedulingLogic.SchedulingConstraint("Hard: LessonCycles must allocate within their constraining box.")
    @Override
    public void update() {
        super.update();
    }

    private void acquireCostFunctionList(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        log.debug(String.format("Acquiring cost function factory %d", getId()));

        if (allocationCostFunctionGenerator == null) throw new IllegalStateException("Need calculator to return cost!" + this);
        allocationCostFunctionList = allocationCostFunctionGenerator.apply(this, taskRequest);
//        if (!this.isCostConstraints())
//            allocationCostFunctionList.forEach(costFunction -> costFunction.setActive(false));
    }

    @Override
    public void recallWorkerGrouping(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        CycleSubspanGroup cycleSubSpanGroup = workerGrouping.unboxWorkerGrouping(taskRequest).getCycleSubspanGroup();
        workProjectSeriesCache.removeCycleSubspanGroupFromSeries(cycleSubSpanGroup, this.workProjectSeries);

        super.recallWorkerGrouping(workerGrouping, taskRequest);
        idealCycleSubspanManager.incrementIdealPeriod();
    }

    public IdealCycleSubspanManager getIdealCycleSubspanManager() {
        return idealCycleSubspanManager;
    }

    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }

    public WorkTaskType getWorkTaskType(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return workProjectSeriesSchema.getWorkTaskType();
    }

    public boolean checkForSelfOverlap(CycleSubspanGroup cycleSubspanGroup) {
        Set<CycleSubspan> cycleSubspansCache = this.workProjectSeries.getCycleSubspanSetView();
        Set<CycleSubspan> cycleSubSpans = cycleSubspanGroup.getCycleSubSpans();
        for (CycleSubspan cycleSubSpan : cycleSubSpans) {
            if (cycleSubspansCache.contains(cycleSubSpan))
                return true;
        }
        return false;
    }

    @Override
    public List<WorkTaskType> getWorkTaskTypesForRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return List.of(workProjectSeriesSchema.getWorkTaskType());
    }

    @Override
    public List<WorkProjectSeriesAssignment> mapToAssignment(BiFunction<WorkProjectSeries, WorkSchemaNode, WorkProjectSeriesAssignment> assignmentMapper) {
        return List.of(assignmentMapper.apply(workProjectSeries, getWorkSchemaNode()));
    }


    public int getBaselineBandwidth() {
        return getWorkProjectSeriesSchema().getProviderRequirementCount();
    }

    @Override
    public void signalQueueStepBegin() {
        voidCostFunctionList();
    }
}