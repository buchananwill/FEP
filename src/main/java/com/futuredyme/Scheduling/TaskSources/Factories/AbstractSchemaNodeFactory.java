package com.futuredyme.Scheduling.TaskSources.Factories;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryTokenManager;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomainManager;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.QueueTree.QueueProcessInterceptor;
import com.futuredyme.Algorithms.Tessellation.ResourceMonitor;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Entities.Metrics.QueueTreeNode;
import com.futuredyme.Entities.Metrics.QueueTreeNodeTask;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.Cache.SchedulingContext;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Interfaces.AllocationCostFunctionGenerator;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;

public abstract class AbstractSchemaNodeFactory implements WorkSchemaNodeTaskSource {
    private final static AtomicInteger factoryIdCounter = new AtomicInteger();
    private static final Logger log = LoggerFactory.getLogger(AbstractSchemaNodeFactory.class);
    private final Integer id = factoryIdCounter.incrementAndGet();
    private final WorkSchemaNodeDto workSchemaNode;
    private final SchedulingContext schedulingContext;
    protected ResourceMonitor resourceMonitor;
    protected NoOverlapDomainBox boxToConstrainCycle;
    private final Map<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, CycleWorkerGrouping> outcomeMap = new HashMap<>();
    private QueueProcessInterceptor queueProcessInterceptor;
    private Map<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, Map<Integer, Integer>> workTypeBandwidthMap = new HashMap<>();
    private boolean costConstraints = true;
    private boolean domainConstraint = true;
    protected AbstractSchemaNodeFactory(WorkSchemaNodeDto workSchemaNode, SchedulingContext schedulingContext) {
        this.workSchemaNode = workSchemaNode;
        this.schedulingContext = schedulingContext;
    }

    protected QueueProcessInterceptor getQueueProcessInterceptor() {
        return queueProcessInterceptor;
    }

    @Override
    public void setQueueProcessInterceptor(QueueProcessInterceptor queueProcessInterceptor) {
        this.queueProcessInterceptor = queueProcessInterceptor;
    }

    @Override
    public TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> getTaskRequest() {
        return processTaskRequestQuery(null);
    }

    @Override
    public TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> getTaskRequest(Integer size) {
        return processTaskRequestQuery(size);
    }

    @Override
    public void receiveWorkerGrouping(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        assignWorkerInBox(workerGrouping);
        taskRequest.setOutcome(workerGrouping.unboxWorkerGrouping(taskRequest));
        getWorkerDomainManager().removeDomainAvailability(workerGrouping);
        getEntryTokenManager().setTokenCompleted(taskRequest.getEntryToken());
    }

    protected void assignWorkerInBox(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping) {
        if (boxToConstrainCycle != null) {
            boolean workerGroupingAvailable = boxToConstrainCycle.areAllAvailable(workerGrouping);
            if (workerGroupingAvailable) {
                boxToConstrainCycle.assignWorkerGrouping(workerGrouping);
            } else {
                throw new IllegalArgumentException(String.format("Worker not available for assignment: %s, factory: %s", workerGrouping, this));
            }
        }
    }

    protected abstract WorkerDomainManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getWorkerDomainManager();

    protected abstract EntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getEntryTokenManager();

    @Override
    public void recallWorkerGrouping(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        getEntryTokenManager().undoCompletedToken(taskRequest);
        taskRequest.setOutcome(null);
        if (boxToConstrainCycle != null) {
            boxToConstrainCycle.unassignWorkerGrouping(workerGrouping);
        }
        getWorkerDomainManager().restoreDomainAvailability(workerGrouping);
    }

    @Override
    public boolean hasTokensOfSize(int tokenSize) {
        return getEntryTokenManager().peekUnusedTokenQueue().stream().anyMatch(token -> token.size() == tokenSize);
    }

    @Override
    public int getMaxUnallocatedTokenSize() {
        List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> entryTokenList = getEntryTokenManager().peekUnusedTokenQueue();
        return entryTokenList.isEmpty() ? 0 : entryTokenList.get(0).size();
    }

    @Override
    public Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> getUnusedDomains() {
        return getWorkerDomainManager().getUnusedDomains();
    }

    protected abstract TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> processTaskRequestQuery(@Nullable Integer size);

    protected Integer getId() {
        return id;
    }

    @Override
    public void setWorkTypeBandwidthMap(Map<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, Map<Integer, Integer>> workTypeIndexToBandwidthMap) {
        this.workTypeBandwidthMap = workTypeIndexToBandwidthMap;
    }

    @Override
    public void setWorkTypeBandwidthsForRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest, Map<Integer, Integer> workTypeIndexToBandwidthMap) {
        this.workTypeBandwidthMap.put(taskRequest, workTypeIndexToBandwidthMap);
    }

    @Override
    public WorkSchemaNodeDto getWorkSchemaNode() {
        return workSchemaNode;
    }

    @Override
    public Long getWorkSchemaNodeId() {
        return getWorkSchemaNode().getId();
    }

    @Override
    public int getTotalExpectedAllocationVolume() {
        return getEntryTokenManager().getTotalExpectedAllocation();
    }

    protected Map<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, Map<Integer, Integer>> getWorkTypeIndexBandwidthMapForTaskRequest() {
        return workTypeBandwidthMap;
    }

    public Map<Integer, Integer> getWorkTypeIndexBandwidthMapForTaskRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return workTypeBandwidthMap.get(taskRequest);
    }

    public abstract void setAllocationCostFunctionGenerator(AllocationCostFunctionGenerator allocationCostFunctionGenerator);

    @Override
    public Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> getDomainsWithAvailability() {
        return boxToConstrainCycle.getDomainsWithAvailability();
    }

    @Override
    public Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> getDomains(WorkerGrouping<WorkProjectSeriesFactory,CycleWorkerGrouping> workerGrouping) {
        return boxToConstrainCycle.getDomains(workerGrouping);
    }

    @Override
    public boolean isDomainConstrained() {
        return boxToConstrainCycle != null && domainConstraint;
    }

    @Override
    public void setBoxToConstrainCycle(NoOverlapDomainBox boxToConstrainCycle) {
        syncCanTessellateWithBox(this::removeCanTessellateFromBox);
        this.boxToConstrainCycle = boxToConstrainCycle;
        if (getResourceMonitor() != null) this.getResourceMonitor().removeObserver(this);
        if (boxToConstrainCycle != null) {
            setResourceMonitor(boxToConstrainCycle);
            getWorkerDomainManager().acquireDomains();
           syncCanTessellateWithBox(this::fitCanTessellateIntoBox);
        } else {
            this.setDomainConstraint(false);
        }
    }

    private void syncCanTessellateWithBox(BiConsumer<Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>>, TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping>> consumer) {
        Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> canTessellate = getCanTessellate();
        TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> boxConstrainingCycle = getBoxConstrainingCycle();
        if (boxConstrainingCycle != null && canTessellate != null) {
            consumer.accept(canTessellate, boxConstrainingCycle);
        }
    }

    private void removeCanTessellateFromBox(Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> canTessellate, TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> boxConstrainingCycle) {
            boxConstrainingCycle.unassignSet(canTessellate);
    }

    public ResourceMonitor getResourceMonitor() {
        return resourceMonitor;
    }

    @Override
    public void setResourceMonitor(ResourceMonitor resourceMonitor) {
        this.resourceMonitor = resourceMonitor;
        resourceMonitor.addObserver(this);
    }

    private void fitCanTessellateIntoBox(Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> canTessellate, TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> boxConstrainingCycle) {
        if (canTessellate.isEmpty()) return;
        boxConstrainingCycle.add(canTessellate);
    }

    public void setDomainConstraint(boolean domainConstraint) {
        this.domainConstraint = domainConstraint;
    }

    protected abstract Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> getCanTessellate();

    @Nullable
    public NoOverlapDomainBox getBoxConstrainingCycle() {
        return boxToConstrainCycle;
    }

    public boolean isCostConstraints() {
        return costConstraints;
    }

    public void setCostConstraints(boolean costConstraints) {
        this.costConstraints = costConstraints;
    }

    @Override
    public void update() {
        if ((getEntryTokenManager().peekUnusedTokenQueue().isEmpty() && getEntryTokenManager().hasNoPendingTokens())) {
            log.debug("Token queue empty with no pending tokens.");
            return;
        }
        WorkerDomainManager<WorkProjectSeriesFactory, CycleWorkerGrouping> workerDomainManager = this.getWorkerDomainManager();

        workerDomainManager.update();

    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AbstractSchemaNodeFactory that)) return false;
        return Objects.equals(id, that.id);
    }

    public CycleSubspanGroupIndexDto getCycleSubspanGroup(int i) {
        return getAllocationContext().getTimetableQuery().getCycleSubspanGroupIndexDto(i);
    }

    protected SchedulingContext getAllocationContext() {
        return schedulingContext;
    }
}
