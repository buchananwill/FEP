package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerPool;
import com.futuredyme.Algorithms.QueueTree.WorkerPoolManager;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorker;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;

import java.util.BitSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class FactoryWorkerPoolManager implements WorkerPoolManager<WorkProjectSeriesFactory, CycleWorkerGrouping> {
    private final Map<TaskBatch<WorkProjectSeriesFactory,CycleWorkerGrouping>, NoOverlapDomainBox> batchToBoxMap;

    public FactoryWorkerPoolManager(Map<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>, NoOverlapDomainBox> batchToBoxMap) {
        this.batchToBoxMap = batchToBoxMap;
    }

    @Override
    public WorkerPool<WorkProjectSeriesFactory, CycleWorkerGrouping> getWorkerPool(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> taskBatch) {
        NoOverlapDomainBox tessellationBox = batchToBoxMap.get(taskBatch);
        BitSet unMappedWorkersFullHierarchy = tessellationBox.getAvailableWorkersFullHierarchy();
        Set<WorkerDomain<WorkProjectSeriesFactory,CycleWorkerGrouping>> tessellationBoxDomains = tessellationBox.getDomains();
        WorkerPool<WorkProjectSeriesFactory,CycleWorkerGrouping> twWorkerPool = new WorkerPool<>(unMappedWorkersFullHierarchy.stream().mapToObj(CycleWorker::new).collect(Collectors.toSet()));
        twWorkerPool.setDomains(tessellationBoxDomains);

        return twWorkerPool;
    }

    @Override
    public void notifyWorkerPoolSource(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> taskBatch) {
        batchToBoxMap.get(taskBatch).notifyFullStack();
    }
}
