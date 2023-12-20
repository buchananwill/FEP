package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxRegistryReadOnly;
import com.futuredyme.Data.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryRegistryReadOnly;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryWorkerGrouping;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Data.HungarianAuction.TaskElements.TaskRequest;

import java.util.*;

import static com.futuredyme.Sandbox.JuddCourseCacheFromDatabase.getYearGroupInt;

public class TaskQueueBuilder {
    private static final int ZERO_TOKEN_SIZE = 0;
    private static final int LONG_ALLOCATION_LIMIT = 8;
    private final CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly;
    private final CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly;
    private final Set<TaskBatch<CycleFactory, CycleFactoryWorkerGrouping>> taskBatchSortedSet;
    private final Map<TaskBatch<CycleFactory, CycleFactoryWorkerGrouping>, MultiLayerCycleBox> taskBatchMultiLayerCycleBoxMap = new HashMap<>();
    private final Map<TaskBatch<CycleFactory, CycleFactoryWorkerGrouping>, KnowledgeLevel> taskBatchYearGroupMap = new HashMap<>();


    public TaskQueueBuilder(CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly, CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly) {
        this.cycleBoxRegistryReadOnly = cycleBoxRegistryReadOnly;
        this.cycleFactoryRegistryReadOnly = cycleFactoryRegistryReadOnly;

        Comparator<TaskBatch<CycleFactory, CycleFactoryWorkerGrouping>> nesting = Comparator.comparing(TaskBatch::getDegreeOfNesting);
        Comparator<TaskBatch<CycleFactory, CycleFactoryWorkerGrouping>> yearGroup = (batch1, batch2) -> {
            KnowledgeLevel knowledgeLevel = taskBatchYearGroupMap.get(batch1);
            KnowledgeLevel knowledgeLevel2 = taskBatchYearGroupMap.get(batch2);
            return knowledgeLevel.getLevelOrdinal() - knowledgeLevel2.getLevelOrdinal();
        };
        Comparator<TaskBatch<CycleFactory, CycleFactoryWorkerGrouping>> boxID = (batch1, batch2) -> {
            MultiLayerCycleBox box1 = taskBatchMultiLayerCycleBoxMap.get(batch1);
            MultiLayerCycleBox box2 = taskBatchMultiLayerCycleBoxMap.get(batch2);
            if (box1!=null && box2 != null)
                return box1.getId() - box2.getId();
            else return 0;
        };
        Comparator<TaskBatch<CycleFactory, CycleFactoryWorkerGrouping>> taskLength = Comparator.comparing(TaskBatch::getTaskSize);
        Comparator<TaskBatch<CycleFactory, CycleFactoryWorkerGrouping>> size = Comparator.comparing(TaskBatch::getBatchSize);
        Comparator<TaskBatch<CycleFactory, CycleFactoryWorkerGrouping>> totalBandwidth = Comparator.comparing(TaskBatch::getTotalTaskBandwidth);
        Comparator<TaskBatch<CycleFactory, CycleFactoryWorkerGrouping>> maxSingleTaskBandwidth = Comparator.comparing(TaskBatch::getMaxTaskBandwidth);
        Comparator<TaskBatch<CycleFactory, CycleFactoryWorkerGrouping>> batchID = Comparator.comparing(TaskBatch::hashCode);

        taskBatchSortedSet = new TreeSet<>(
                nesting // Least nesting first - i.e. the root of the allocation tree. #1
                .thenComparing(yearGroup.reversed()) // #2
                .thenComparing(boxID) // #3
                .thenComparing(taskLength.reversed())  // Largest task lengths first. #4
                .thenComparing(maxSingleTaskBandwidth.reversed()) // Biggest single bandwidth task.
                .thenComparing(size) // Batches with fewest tasks first, to keep the combinations suppressed. #5
                .thenComparing(totalBandwidth.reversed()) // Bigger bandwidth first. #6
                .thenComparing(batchID)); // Tie breaker #7
    }

    public Deque<TaskBatch<CycleFactory, CycleFactoryWorkerGrouping>> getTaskBatchForwardsDeque() {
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
            ;

            // Acquiring data to set up a new auction.
            List<? extends CycleFactory> factoriesMatchingThisTokenSize = factoriesForBox.stream()
                    .filter(cycleFactory -> cycleFactory.hasTokensOfSize(currentTokenSize))
                    .toList();

            List<TaskRequest<CycleFactory, CycleFactoryWorkerGrouping>> taskRequestList = new ArrayList<>();

            for (CycleFactory cycleFactory : factoriesMatchingThisTokenSize) {
                TaskRequest<CycleFactory, CycleFactoryWorkerGrouping> taskOfSize = cycleFactory.getTaskOfSize(currentTokenSize);
                taskRequestList.add(taskOfSize);
            }

            TaskBatch<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryTaskBatch = new TaskBatch<>(taskRequestList, degreeOfNesting, currentTokenSize);

            taskBatchYearGroupMap.put(cycleFactoryTaskBatch, knowledgeLevel);
            taskBatchMultiLayerCycleBoxMap.put(cycleFactoryTaskBatch, studentMultiLayerCycleBox);
            taskBatchSortedSet.add(cycleFactoryTaskBatch);
        }

    }

    public MultiLayerCycleBox getBoxForBatch(TaskBatch<CycleFactory, CycleFactoryWorkerGrouping> taskBatch) {
        return taskBatchMultiLayerCycleBoxMap.get(taskBatch);
    }

    public Map<TaskBatch<CycleFactory, CycleFactoryWorkerGrouping>, MultiLayerCycleBox> getBatchToBoxMap() {
        return  taskBatchMultiLayerCycleBoxMap;
    }


}

