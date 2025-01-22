package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerPool;
import com.futuredyme.Algorithms.QueueTree.WorkerPoolManager;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorker;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectFactory;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;

import java.util.BitSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class FactoryWorkerPoolManager implements WorkerPoolManager<WorkProjectFactory, CycleWorkerGrouping> {
    private final Map<TaskBatch<WorkProjectFactory,CycleWorkerGrouping>, NoOverlapDomainBox> batchToBoxMap;

    public FactoryWorkerPoolManager(Map<TaskBatch<WorkProjectFactory, CycleWorkerGrouping>, NoOverlapDomainBox> batchToBoxMap) {
        this.batchToBoxMap = batchToBoxMap;
    }

    @Override
    public WorkerPool<WorkProjectFactory, CycleWorkerGrouping> getWorkerPool(TaskBatch<WorkProjectFactory, CycleWorkerGrouping> taskBatch) {
        NoOverlapDomainBox tessellationBox = batchToBoxMap.get(taskBatch);
        BitSet unMappedWorkersFullHierarchy = tessellationBox.getAvailableWorkersFullHierarchy();
        Set<WorkerDomain<WorkProjectFactory,CycleWorkerGrouping>> tessellationBoxDomains = tessellationBox.getDomains();
        WorkerPool<WorkProjectFactory,CycleWorkerGrouping> twWorkerPool = new WorkerPool<>(unMappedWorkersFullHierarchy.stream().mapToObj(CycleWorker::new).collect(Collectors.toSet()));
        twWorkerPool.setDomains(tessellationBoxDomains);

        return twWorkerPool;
    }

    @Override
    public void notifyWorkerPoolSource(TaskBatch<WorkProjectFactory, CycleWorkerGrouping> taskBatch) {
        batchToBoxMap.get(taskBatch).notifyFullStack();
    }
}
