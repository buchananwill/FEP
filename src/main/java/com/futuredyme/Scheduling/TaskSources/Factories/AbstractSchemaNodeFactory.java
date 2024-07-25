package com.futuredyme.Scheduling.TaskSources.Factories;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryTokenManager;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomainManager;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Algorithms.Tessellation.ResourceMonitor;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.WorkSchemaNodeFeasibility;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Interfaces.AllocationCostFunctionGenerator;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.Entities.Metrics.QueueTreeNode;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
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
    private final WorkSchemaNode workSchemaNode;
    protected ResourceMonitor resourceMonitor;
    protected NoOverlapDomainBox boxToConstrainCycle;
    private Map<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, Map<WorkTaskType, Integer>> workTaskTypeBandwidthMap = new HashMap<>();
    private boolean costConstraints = true;
    private boolean domainConstraint = true;
    protected AbstractSchemaNodeFactory(WorkSchemaNode workSchemaNode) {
        this.workSchemaNode = workSchemaNode;
    }

    protected Integer getId() {
        return id;
    }

    @Override
    public void setWorkTaskTypeBandwidthMap(Map<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, Map<WorkTaskType, Integer>> workTaskTypeBandwidthMap) {
        this.workTaskTypeBandwidthMap = workTaskTypeBandwidthMap;
    }

    @Override
    public void setWorkTaskTypeBandwidthsForRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest, Map<WorkTaskType, Integer> workTaskTypeBandwidthMap) {
        this.workTaskTypeBandwidthMap.put(taskRequest, workTaskTypeBandwidthMap);
    }

    @Override
    public WorkSchemaNode getWorkSchemaNode() {
        return workSchemaNode;
    }

    @Override
    public WorkSchemaNodeFeasibility joinFeasibilityReport(FeasibilityReport feasibilityReport) {
        return feasibilityReport.getNodeCycleFeasibilities().stream()
                .filter(ncf -> ncf.getWorkSchemaNode().equals(this.workSchemaNode))
                .findFirst()
                .orElseGet(new TaskSourceFeasibilityReportBuilder(this, feasibilityReport));

    }

    @Override
    public int getTotalExpectedAllocationVolume() {
        return getEntryTokenManager().getTotalExpectedAllocation();
    }

    protected Map<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, Map<WorkTaskType, Integer>> getTaskRequestToWorkTaskTypeBandwidthMap() {
        return workTaskTypeBandwidthMap;
    }

    public Map<WorkTaskType, Integer> getTaskRequestToWorkTaskTypeBandwidthMap(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return workTaskTypeBandwidthMap.get(taskRequest);
    }

    @SchedulingLogic.SchedulingConstraint("Hard: Cannot build incomplete cycles.")
    public abstract List<WorkProjectSeries> build();

    public abstract void setAllocationCostFunctionGenerator(AllocationCostFunctionGenerator allocationCostFunctionGenerator);

    public abstract Set<WorkProjectSeriesNodeLink> establishQueueTreeNodeLink(CycleSubspanGroup cycleSubspanGroup, QueueTreeNode queueTreeNode);

    @Nullable
    public TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> getBoxConstrainingCycle() {
        return boxToConstrainCycle;
    }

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

    private void syncCanTessellateWithBox(BiConsumer<CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping>, TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping>> consumer) {
        CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> canTessellate = getCanTessellate();
        TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> boxConstrainingCycle = getBoxConstrainingCycle();
        if (boxConstrainingCycle != null && canTessellate != null) {
            consumer.accept(canTessellate, boxConstrainingCycle);
        }
    }

    private void removeCanTessellateFromBox(CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> canTessellate, TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> boxConstrainingCycle) {
            boxConstrainingCycle.remove(canTessellate);
    }

    private void fitCanTessellateIntoBox(CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> canTessellate, TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> boxConstrainingCycle) {
        if (canTessellate.getSize()==0) return;
        boxConstrainingCycle.add(canTessellate);
    }

    public ResourceMonitor getResourceMonitor() {
        return resourceMonitor;
    }

    @Override
    public void setResourceMonitor(ResourceMonitor resourceMonitor) {
        this.resourceMonitor = resourceMonitor;
        resourceMonitor.addObserver(this);
    }

    protected abstract WorkerDomainManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getWorkerDomainManager();

    public void setDomainConstraint(boolean domainConstraint) {
        this.domainConstraint = domainConstraint;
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
        this.getWorkerDomainManager().update();
    }

    protected abstract EntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getEntryTokenManager();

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
        assignWorkerInBox(workerGrouping, getCanTessellate());
        getWorkerDomainManager().removeDomainAvailability(workerGrouping);
        getEntryTokenManager().setTokenCompleted(taskRequest.getEntryToken());
    }

    protected void assignWorkerInBox(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping, CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> canTessellate) {
        if (boxToConstrainCycle != null) {
            Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> availableWorkers;
            availableWorkers = boxToConstrainCycle.getUnAssignedWorkersFullHierarchy();
            if (availableWorkers.containsAll(workerGrouping.getWorkers())) {
                boxToConstrainCycle.assignWorkerGrouping(workerGrouping, canTessellate);
            } else {
                throw new IllegalArgumentException("Worker not available for assignment");
            }
        }
    }

    protected abstract CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> getCanTessellate();

    @Override
    public void recallWorkerGrouping(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        getEntryTokenManager().undoCompletedToken(taskRequest);
        if (boxToConstrainCycle != null) {
            boxToConstrainCycle.assignWorkerGrouping(workerGrouping, null);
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
}
