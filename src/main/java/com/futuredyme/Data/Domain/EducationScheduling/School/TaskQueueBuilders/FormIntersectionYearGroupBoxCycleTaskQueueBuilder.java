package com.futuredyme.Data.Domain.EducationScheduling.School.TaskQueueBuilders;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.QueueTree.TaskQueueBuilder;
import com.futuredyme.Algorithms.QueueTree.WorkerPoolManager;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.BoxTools.CycleBoxRegistryReadOnly;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleFactoryRegistryReadOnly;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.Data.Domain.EducationScheduling.School.CycleFactoryWorkerPoolManager;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;

import java.util.*;

public class FormIntersectionYearGroupBoxCycleTaskQueueBuilder implements TaskQueueBuilder<CycleFactory, CycleWorkerGrouping> {
    private static final int ZERO_TOKEN_SIZE = 0;
    private final CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly;
    private final CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly;
    private final Set<TaskBatch<CycleFactory, CycleWorkerGrouping>> taskBatchSortedSet;
    private final Map<TaskBatch<CycleFactory, CycleWorkerGrouping>, TessellationBox<CycleFactory, CycleWorkerGrouping>> taskBatchMultiLayerCycleBoxMap = new HashMap<>();
    private final Map<TaskBatch<CycleFactory, CycleWorkerGrouping>, KnowledgeLevel> taskBatchYearGroupMap = new HashMap<>();


    public FormIntersectionYearGroupBoxCycleTaskQueueBuilder(CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly, CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly) {
        this.cycleBoxRegistryReadOnly = cycleBoxRegistryReadOnly;
        this.cycleFactoryRegistryReadOnly = cycleFactoryRegistryReadOnly;

        Comparator<TaskBatch<CycleFactory, CycleWorkerGrouping>> nesting = Comparator.comparing(TaskBatch::getDegreeOfNesting);
        Comparator<TaskBatch<CycleFactory, CycleWorkerGrouping>> yearGroup = (batch1, batch2) -> {
            KnowledgeLevel knowledgeLevel = taskBatchYearGroupMap.get(batch1);
            KnowledgeLevel knowledgeLevel2 = taskBatchYearGroupMap.get(batch2);
            return knowledgeLevel.getLevelOrdinal() - knowledgeLevel2.getLevelOrdinal();
        };
        Comparator<TaskBatch<CycleFactory, CycleWorkerGrouping>> boxID = (batch1, batch2) -> {
            TessellationBox<CycleFactory, CycleWorkerGrouping> box1 = taskBatchMultiLayerCycleBoxMap.get(batch1);
            TessellationBox<CycleFactory, CycleWorkerGrouping> box2 = taskBatchMultiLayerCycleBoxMap.get(batch2);
            if (box1!=null && box2 != null)
                return box1.getId() - box2.getId();
            else return 0;
        };
        Comparator<TaskBatch<CycleFactory, CycleWorkerGrouping>> taskLength = Comparator.comparing(TaskBatch::getTaskSize);
        Comparator<TaskBatch<CycleFactory, CycleWorkerGrouping>> size = Comparator.comparing(TaskBatch::getBatchSize);
        Comparator<TaskBatch<CycleFactory, CycleWorkerGrouping>> totalBandwidth = Comparator.comparing(TaskBatch::getTotalTaskBandwidth);
        Comparator<TaskBatch<CycleFactory, CycleWorkerGrouping>> maxSingleTaskBandwidth = Comparator.comparing(TaskBatch::getMaxTaskBandwidth);
        Comparator<TaskBatch<CycleFactory, CycleWorkerGrouping>> batchID = Comparator.comparing(TaskBatch::hashCode);

        taskBatchSortedSet = new TreeSet<>(
                yearGroup.reversed() // Least nesting first - i.e. the root of the allocation tree. #1
                .thenComparing(nesting) // #2
                .thenComparing(boxID) // #3
                .thenComparing(taskLength.reversed())  // Largest task lengths first. #4
                .thenComparing(maxSingleTaskBandwidth.reversed()) // Biggest single bandwidth task.
                .thenComparing(size) // Batches with fewest tasks first, to keep the combinations suppressed. #5
                .thenComparing(totalBandwidth.reversed()) // Bigger bandwidth first. #6
                .thenComparing(batchID)); // Tie breaker #7
    }

    @Override
    public Deque<TaskBatch<CycleFactory, CycleWorkerGrouping>> getTaskBatchForwardsDeque() {
        return new ArrayDeque<>(taskBatchSortedSet);
    }

    public void addAcademicLevel(KnowledgeLevel knowledgeLevel) {
        List<MultiLayerCycleBox> allBoxes = new ArrayList<>();
        allBoxes.add(cycleBoxRegistryReadOnly.getYearGroupBox(knowledgeLevel));
        allBoxes.addAll(cycleBoxRegistryReadOnly.getIntersectingBoxes(knowledgeLevel));
        allBoxes.addAll(cycleBoxRegistryReadOnly.getFormGroupBoxes(knowledgeLevel));

        allBoxes.forEach(box -> this.retrieveCyclesAndQueueBatches(box, knowledgeLevel));
    }

    private void retrieveCyclesAndQueueBatches(MultiLayerCycleBox studentMultiLayerCycleBox, KnowledgeLevel knowledgeLevel) {
        List<? extends CycleFactory> factoriesForBox = this.cycleFactoryRegistryReadOnly.getFactories(studentMultiLayerCycleBox);

        if (factoriesForBox==null || factoriesForBox.isEmpty()) {
            return;
        }

        int degreeOfNesting = studentMultiLayerCycleBox.getDegreeOfNesting();

        while (true) {
            int currentTokenSize = factoriesForBox.stream().map(CycleFactory::getMaxUnallocatedTokenSize).max(Comparator.naturalOrder()).orElse(ZERO_TOKEN_SIZE);
            if (currentTokenSize == ZERO_TOKEN_SIZE) {
                return;
            }


            // Acquiring data to set up a new auction.
            List<? extends CycleFactory> factoriesMatchingThisTokenSize = factoriesForBox.stream()
                    .filter(cycleFactory -> cycleFactory.hasTokensOfSize(currentTokenSize))
                    .toList();

            List<TaskRequest<CycleFactory, CycleWorkerGrouping>> taskRequestList = new ArrayList<>();

            for (CycleFactory cycleFactory : factoriesMatchingThisTokenSize) {
                TaskRequest<CycleFactory, CycleWorkerGrouping> taskOfSize = cycleFactory.getTaskOfSize(currentTokenSize);
                taskRequestList.add(taskOfSize);
            }

            TaskBatch<CycleFactory, CycleWorkerGrouping> cycleFactoryTaskBatch = new TaskBatch<>(taskRequestList, degreeOfNesting, currentTokenSize);

            taskBatchYearGroupMap.put(cycleFactoryTaskBatch, knowledgeLevel);
            taskBatchMultiLayerCycleBoxMap.put(cycleFactoryTaskBatch, studentMultiLayerCycleBox);
            taskBatchSortedSet.add(cycleFactoryTaskBatch);
        }

    }

    @Override
    public WorkerPoolManager<CycleFactory, CycleWorkerGrouping> getWorkerPoolManager() {
        return new CycleFactoryWorkerPoolManager(taskBatchMultiLayerCycleBoxMap);
    }


}

