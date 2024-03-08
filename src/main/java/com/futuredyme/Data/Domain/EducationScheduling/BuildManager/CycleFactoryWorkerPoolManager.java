package com.futuredyme.Data.Domain.EducationScheduling.BuildManager;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerPool;
import com.futuredyme.Algorithms.QueueTree.WorkerPoolManager;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleWorkerGrouping;

import java.util.Map;
import java.util.Set;

public class CycleFactoryWorkerPoolManager implements WorkerPoolManager<CycleFactory, CycleWorkerGrouping> {
    private final Map<TaskBatch<CycleFactory,CycleWorkerGrouping>, TessellationBox<CycleFactory,CycleWorkerGrouping>> batchToBoxMap;

    public CycleFactoryWorkerPoolManager(Map<TaskBatch<CycleFactory, CycleWorkerGrouping>, TessellationBox<CycleFactory, CycleWorkerGrouping>> batchToBoxMap) {
        this.batchToBoxMap = batchToBoxMap;
    }

    @Override
    public WorkerPool<CycleFactory, CycleWorkerGrouping> getWorkerPool(TaskBatch<CycleFactory, CycleWorkerGrouping> taskBatch) {
        TessellationBox<CycleFactory, CycleWorkerGrouping> tessellationBox = batchToBoxMap.get(taskBatch);
        Set<Worker<CycleFactory,CycleWorkerGrouping>> unMappedWorkersFullHierarchy = tessellationBox.getUnMappedWorkersFullHierarchy();
        Set<WorkerDomain<CycleFactory,CycleWorkerGrouping>> tessellationBoxDomains = tessellationBox.getDomains();
        WorkerPool<CycleFactory,CycleWorkerGrouping> twWorkerPool = new WorkerPool<>(unMappedWorkersFullHierarchy);
        twWorkerPool.setDomains(tessellationBoxDomains);

        return twWorkerPool;
    }

    @Override
    public void notifyWorkerPoolSource(TaskBatch<CycleFactory, CycleWorkerGrouping> taskBatch) {
        batchToBoxMap.get(taskBatch).notifyFullStack();
    }
}
