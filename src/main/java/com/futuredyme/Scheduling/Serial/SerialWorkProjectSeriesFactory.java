package com.futuredyme.Scheduling.Serial;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryTokenManager;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomainManager;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.*;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces.AllocationCostFunctionGenerator;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.Metrics.QueueTreeNode;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchemaList;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

// TODO : IMPLEMENT THIS!
public class SerialWorkProjectSeriesFactory extends AbstractSchemaNodeFactory {

    private final List<WorkSchemaNodeTaskSource> taskSources;

    public SerialWorkProjectSeriesFactory(List<WorkSchemaNodeTaskSource> taskSources, WorkSchemaList workSchemaList) {
        this.taskSources = taskSources;
    }

    @Override
    public List<WorkTaskType> getWorkTaskTypesForRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return new ArrayList<>();
    }

    @Override
    public void setWorkTaskTypeBandwidthsForRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest, Map<WorkTaskType, Integer> workTaskTypeBandwidthMap) {

    }

    @Override
    protected TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> processTaskRequestQuery(@Nullable Integer size) {
        return null;
    }

    public SerialWorkProjectSeriesFactory(List<WorkSchemaNodeTaskSource> taskSources, CarouselGroup carouselGroup) {
        this.taskSources = taskSources;
    }

    @Override
    public double offerFee(CycleWorkerGrouping workerGrouping, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return 0;
    }

    @Override
    public List<WorkProjectSeries> build() {
        return new ArrayList<>();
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
    public int getTotalTaskBandwidth(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return 0;
    }

    @Override
    public int getMaxTaskBandwidth(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return 0;
    }

    @Override
    public List<WorkProjectSeriesFactory> getNodeLinks() {
        return List.of();
    }
}
