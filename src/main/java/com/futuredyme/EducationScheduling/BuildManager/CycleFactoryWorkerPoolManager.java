package com.futuredyme.EducationScheduling.BuildManager;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerPool;
import com.futuredyme.Algorithms.QueueTree.WorkerPoolManager;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesFactory;
import com.futuredyme.EducationScheduling.Cycle.CycleWorkerGrouping;

import java.util.Map;
import java.util.Set;

public class CycleFactoryWorkerPoolManager implements WorkerPoolManager<WorkProjectSeriesFactory, CycleWorkerGrouping> {
    private final Map<TaskBatch<WorkProjectSeriesFactory,CycleWorkerGrouping>, TessellationBox<WorkProjectSeriesFactory,CycleWorkerGrouping>> batchToBoxMap;

    public CycleFactoryWorkerPoolManager(Map<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>, TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping>> batchToBoxMap) {
        this.batchToBoxMap = batchToBoxMap;
    }

    @Override
    public WorkerPool<WorkProjectSeriesFactory, CycleWorkerGrouping> getWorkerPool(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> taskBatch) {
        TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> tessellationBox = batchToBoxMap.get(taskBatch);
        Set<Worker<WorkProjectSeriesFactory,CycleWorkerGrouping>> unMappedWorkersFullHierarchy = tessellationBox.getUnAssignedWorkersFullHierarchy();
        Set<WorkerDomain<WorkProjectSeriesFactory,CycleWorkerGrouping>> tessellationBoxDomains = tessellationBox.getDomains();
        WorkerPool<WorkProjectSeriesFactory,CycleWorkerGrouping> twWorkerPool = new WorkerPool<>(unMappedWorkersFullHierarchy);
        twWorkerPool.setDomains(tessellationBoxDomains);

        return twWorkerPool;
    }

    @Override
    public void notifyWorkerPoolSource(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> taskBatch) {
        batchToBoxMap.get(taskBatch).notifyFullStack();
    }
}
