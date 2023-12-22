package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Data.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleWorkerGrouping;

import java.util.Deque;
import java.util.Map;

public interface TaskQueueBuilder {
    Deque<TaskBatch<CycleFactory, CycleWorkerGrouping>> getTaskBatchForwardsDeque();

    Map<TaskBatch<CycleFactory, CycleWorkerGrouping>, MultiLayerCycleBox> getBatchToBoxMap();
}
