package com.futuredyme.EducationScheduling.Serial;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryTokenManager;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomainManager;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.EducationScheduling.Cycle.AbstractSchemaNodeFactory;
import com.futuredyme.EducationScheduling.Cycle.AllocationCostFunctionGenerator;
import com.futuredyme.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesFactory;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.Metrics.QueueTreeNode;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchemaList;
import com.futuredyme.Entities.Time.CycleSubspanGroup;

import java.util.List;
import java.util.Set;

// TODO : IMPLEMENT THIS!
public class SerialWorkProjectSeriesFactory extends AbstractSchemaNodeFactory {


    private final List<TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskSources;

    public SerialWorkProjectSeriesFactory(List<TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskSources, WorkSchemaList workSchemaList) {
        this.taskSources = taskSources;
    }

    public SerialWorkProjectSeriesFactory(List<TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskSources, CarouselGroup carouselGroup) {
        this.taskSources = taskSources;
    }

    @Override
    public double offerFee(CycleWorkerGrouping workerGrouping) {
        return 0;
    }

    @Override
    public void setAllocationCostFunctionGenerator(AllocationCostFunctionGenerator allocationCostFunctionGenerator) {

    }

    @Override
    public Set<WorkProjectSeriesNodeLink> establishQueueTreeNodeLink(CycleSubspanGroup cycleSubspanGroup, QueueTreeNode queueTreeNode) {
        return Set.of();
    }

    @Override
    protected CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> getCanTessellate() {
        return null;
    }

    @Override
    protected WorkerDomainManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getWorkerDomainManager() {
        return null;
    }

    @Override
    protected EntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getEntryTokenManager() {
        return null;
    }

    @Override
    public List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> getUnusedTokenList() {
        return List.of();
    }

    @Override
    public TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping> unboxSource() {
        return null;
    }

    @Override
    public int getTotalTaskBandwidth() {
        return 0;
    }

    @Override
    public int getMaxTaskBandwidth() {
        return 0;
    }

    @Override
    public List<WorkProjectSeriesFactory> getNodeLinks() {
        return List.of();
    }
}
