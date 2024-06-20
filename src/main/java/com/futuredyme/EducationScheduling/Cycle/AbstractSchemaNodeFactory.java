package com.futuredyme.EducationScheduling.Cycle;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.DomainConstrainedTaskSource;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryTokenManager;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomainManager;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Algorithms.Tessellation.Observer;
import com.futuredyme.Algorithms.Tessellation.ResourceMonitor;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Entities.Metrics.QueueTreeNode;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;

public abstract class AbstractSchemaNodeFactory implements DomainConstrainedTaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping>, Observer {

    public ResourceMonitor getResourceMonitor() {
        return resourceMonitor;
    }

    protected ResourceMonitor resourceMonitor;

    public void setCostConstraints(boolean costConstraints) {
        this.costConstraints = costConstraints;
    }

    private boolean costConstraints = true;
    private boolean domainConstraint = true;

    public abstract double offerFee(CycleSubspanGroup cycleSubSpanGroup);

    public abstract void setAllocationCostFunctionGenerator(AllocationCostFunctionGenerator allocationCostFunctionGenerator);

    public abstract Set<WorkProjectSeriesNodeLink> establishQueueTreeNodeLink(CycleSubspanGroup cycleSubspanGroup, QueueTreeNode queueTreeNode);

    @Override
    public void receiveWorkerGrouping(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        assignWorkerInBox(workerGrouping, getCanTessellate());
        getWorkerDomainManager().removeDomainAvailability(workerGrouping);
        getEntryTokenManager().setTokenCompleted(taskRequest.getEntryToken());
    }

    protected abstract CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> getCanTessellate();

    ;

    protected abstract WorkerDomainManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getWorkerDomainManager();
    protected abstract EntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getEntryTokenManager();

    protected NoOverlapDomainBox boxToConstrainCycle;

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

    public void setDomainConstraint(boolean domainConstraint) {
        this.domainConstraint = domainConstraint;
    }

    public boolean isCostConstraints() {
        return costConstraints;
    }

    @Override
    public Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> getUnusedDomains() {
        return getWorkerDomainManager().getUnusedDomains();
    }

    @SchedulingLogic.SchedulingConstraint("Hard: LessonCycles must allocate within their constraining box.")
    @Override
    public void update() {
        if ((getEntryTokenManager().peekUnusedTokenQueue().isEmpty() && getEntryTokenManager().hasNoPendingTokens())) {
            return;
        }
        this.getWorkerDomainManager().update();
    }


    @Override
    public TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> getLargestUnallocatedTask() {
        return getEntryTokenManager().getNextUnallocatedTask();
    }

    @Override
    public TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> getTaskOfSize(int size) {
        return getEntryTokenManager().getTaskOfSize(size);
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

    public void setBoxToConstrainCycle(NoOverlapDomainBox boxToConstrainCycle) {
        this.boxToConstrainCycle = boxToConstrainCycle;
        if (getResourceMonitor() != null) this.getResourceMonitor().removeObserver(this);
        if (boxToConstrainCycle != null) {
            setResourceMonitor(boxToConstrainCycle);
            getWorkerDomainManager().acquireDomains();
        } else {
            this.setDomainConstraint(false);
        }
    }

    public void setResourceMonitor(ResourceMonitor resourceMonitor) {
        this.resourceMonitor = resourceMonitor;
        resourceMonitor.addObserver(this);
    }

    public abstract List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> getUnusedTokenList();
}
