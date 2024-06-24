package com.futuredyme.Scheduling.WorkSchemaNodeFactory;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryTokenManager;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomainManager;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Metrics.BuildMetric;
import com.futuredyme.Entities.Metrics.QueueTreeNode;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import com.futuredyme.Scheduling.Cache.TimetableQuery;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.AllocationCostFunctions.AllocationCostFunction;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.FactoryManagers.DeliveryAllocationTokenManager;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.FactoryManagers.FactoryMetricManager;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.FactoryManagers.IdealCycleSubspanManager;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces.AllocationCostFunctionGenerator;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;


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
    protected final WorkProjectSeries workProjectSeries;
    protected final CycleTessellatable cycleTessellatable;
    protected final EntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping> tokenManager;
    protected final Map<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>, DeliveryAllocation> tokenToDeliveryAllocationMap;
    private final Map<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, Integer> taskRequestBandwidthMap = new HashMap<>();
    private final SchedulingWorkProjectSeriesCache workProjectSeriesCache;
    private final WorkProjectSeriesSchema workProjectSeriesSchema;
    private final IdealCycleSubspanManager idealCycleSubspanManager;
    private final FactoryMetricManager factoryMetricManager;
    private final WorkerDomainManager<WorkProjectSeriesFactory, CycleWorkerGrouping> workerDomainManager;
    private AllocationCostFunctionGenerator allocationCostFunctionGenerator;
    private List<AllocationCostFunction> allocationCostFunctionList;
    public WorkProjectSeriesFactory(WorkProjectSeriesSchema workProjectSeriesSchema, SchedulingWorkProjectSeriesCache workProjectSeriesCache, TimetableQuery timetableQuery, @NotNull Schedule schedule) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
        this.workProjectSeriesCache = workProjectSeriesCache;
        idealCycleSubspanManager = new IdealCycleSubspanManager(timetableQuery);
        this.workProjectSeries = new WorkProjectSeries(workProjectSeriesSchema, schedule);
        workProjectSeriesCache.addEntry(this.workProjectSeries);

        DeliveryAllocationTokenManager deliveryAllocationTokenManager = new DeliveryAllocationTokenManager(this, workProjectSeriesSchema.getDeliveryAllocations());
        tokenManager = deliveryAllocationTokenManager;
        deliveryAllocationTokenManager.validateTokens(workProjectSeriesSchema);
        tokenToDeliveryAllocationMap = deliveryAllocationTokenManager.getTokenToDeliveryAllocationMap();

        List<Integer> entryTokenSizeList = tokenManager.peekUnusedTokenQueue().stream().map(EntryToken::size).toList();
        idealCycleSubspanManager.acquireIdealCycleSubspans(entryTokenSizeList, workProjectSeries.getKnowledgeDomain());

        initializeBandwidthToken(workProjectSeriesSchema);

        cycleTessellatable = new CycleTessellatable(workProjectSeries);
        factoryMetricManager = new FactoryMetricManager(this.workProjectSeries);
        workerDomainManager = new WorkerDomainManager<>(this);
    }

    private void initializeBandwidthToken(WorkProjectSeriesSchema workProjectSeriesSchema) {
        setWorkTaskTypeBandwidthToken(new WorkTaskTypeBandwidthToken(
                        UUID.randomUUID(),
                        workProjectSeriesSchema.getWorkProjectBandwidth(),
                        workProjectSeriesSchema.getWorkTaskType()
                )
        );
    }

    ;

    public void setWorkTaskTypeBandwidthToken(WorkTaskTypeBandwidthToken providerBandwidth) {
        this.workProjectSeries.setWorkTaskTypeBandwidthToken(providerBandwidth);
    }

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
        return taskRequestBandwidthMap.getOrDefault(taskRequest, workProjectSeriesSchema.getWorkProjectBandwidth());
    }

    @Override
    public int getMaxTaskBandwidth(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return taskRequestBandwidthMap.getOrDefault(taskRequest, workProjectSeriesSchema.getWorkProjectBandwidth());
    }

    @Override
    protected TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> processTaskRequestQuery(@Nullable Integer size) {
        var taskRequest = size == null ? getEntryTokenManager().getNextUnallocatedTask() : getEntryTokenManager().getTaskOfSize(size);
        var workTaskTypeBandwidthMap = getWorkTaskTypeBandwidthMap();
        workTaskTypeBandwidthMap.put(taskRequest, new HashMap<>());
        Map<WorkTaskType, Integer> baselineBandwidthMap = workTaskTypeBandwidthMap.get(taskRequest);
        baselineBandwidthMap.put(workProjectSeriesSchema.getWorkTaskType(), getBaselineBandwidth());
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
            if (workProjectSeriesSchema.getDeliveryAllocationsPerCycle() != workProjectSeries.getCycleSubspansCache().size())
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

    protected WorkProjectSeries getWorkProjectSeries() {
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
    public double offerFee(CycleWorkerGrouping cycleWorkerGrouping, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        CycleSubspanGroup cycleSubspanGroup = cycleWorkerGrouping.getCycleSubspanGroup();
        if (allocationCostFunctionList == null) acquireCostFunctionList(taskRequest);
        if (!workerDomainManager.lessonTimeIsDomainFeasible(new CycleWorkerGrouping(cycleSubspanGroup))) return Double.POSITIVE_INFINITY;
        double fee = 0D;
        for (AllocationCostFunction function : allocationCostFunctionList) {
            if (function.isActive())
                fee += function.apply(cycleSubspanGroup);
            if (fee == Double.POSITIVE_INFINITY) {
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

        CycleSubspanGroup cycleSubSpanGroup = workerGrouping.unboxWorkerGrouping(taskRequest).getCycleSubspanGroup();
        boolean registryCheck = workProjectSeriesCache.addCycleSubspanGroupToSeries(cycleSubSpanGroup, workProjectSeries);
        if (!registryCheck) {
            throw new IllegalArgumentException(String.format("Attempted to add overlapping period, %s,  to WorkProjectSeries: %s", workerGrouping, workProjectSeries));
        }
        super.receiveWorkerGrouping(workerGrouping, taskRequest);
        getIdealCycleSubspanManager().decrementIdealPeriods();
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
        if (allocationCostFunctionGenerator == null) throw new IllegalStateException("Need calculator to return cost!" + this);
        allocationCostFunctionList = allocationCostFunctionGenerator.apply(this, taskRequest);
        if (!this.isCostConstraints())
            allocationCostFunctionList.forEach(costFunction -> costFunction.setActive(false));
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

    public WorkTaskTypeBandwidthToken getCategoryBandwidthToken() {
        return this.workProjectSeries.getWorkTaskTypeBandwidthToken();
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

    @Override
    public List<WorkTaskType> getWorkTaskTypesForRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return List.of(workProjectSeriesSchema.getWorkTaskType());
    }

    @Override
    public void setWorkTaskTypeBandwidthsForRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest, Map<WorkTaskType, Integer> workTaskTypeBandwidthMap) {
        taskRequestBandwidthMap.put(taskRequest, workTaskTypeBandwidthMap.get(workProjectSeriesSchema.getWorkTaskType()));
    }

    public int getBaselineBandwidth() {
        return getWorkProjectSeriesSchema().getWorkProjectBandwidth();
    }
}