package com.futuredyme.EducationScheduling.BuildManager.ModularBuild.TaskBatchQueue;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.QueueTree.TaskQueueBuilder;
import com.futuredyme.Algorithms.QueueTree.WorkerPoolManager;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.EducationScheduling.BuildManager.CycleFactoryWorkerPoolManager;
import com.futuredyme.EducationScheduling.BuildManager.ModularBuild.TasksWithBoxes.TaskSourceBoxCache;
import com.futuredyme.EducationScheduling.Cycle.CycleFactoryRegistryReadOnly;
import com.futuredyme.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesFactory;
import com.futuredyme.EducationScheduling.Cycle.WorkSchemaNodeTaskSource;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class TaskForestQueueBuilder implements TaskQueueBuilder<WorkProjectSeriesFactory, CycleWorkerGrouping> {
    public static final int ZERO_TOKEN_SIZE = 0;
    private final TaskSourceBoxCache taskSourceBoxCache;
    private final List<NoOverlapDomainBox> cycleBoxList;
    private final Set<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskBatchSortedSet;
    private final Map<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>, TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskBatchMultiLayerCycleBoxMap = new HashMap<>();
    private final Map<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>, KnowledgeLevel> taskBatchYearGroupMap = new HashMap<>();


    public TaskForestQueueBuilder(TaskSourceBoxCache taskSourceBoxCache, List<NoOverlapDomainBox> cycleBoxList, Comparator<Party> boxOwnerRootComparator) {
        this.taskSourceBoxCache = taskSourceBoxCache;
        this.cycleBoxList = cycleBoxList;
        taskBatchSortedSet = initializeTaskBatchTreeSet();

    }

    private @NotNull Set<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> initializeTaskBatchTreeSet() {
        final Set<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskBatchSortedSet;
        Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> nesting = Comparator.comparing(TaskBatch::getDegreeOfNesting);
        Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> yearGroup = (batch1, batch2) -> {
            KnowledgeLevel knowledgeLevel = taskBatchYearGroupMap.get(batch1);
            KnowledgeLevel knowledgeLevel2 = taskBatchYearGroupMap.get(batch2);
            return knowledgeLevel.getLevelOrdinal() - knowledgeLevel2.getLevelOrdinal();
        };
        Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> boxID = (batch1, batch2) -> {
            TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> box1 = taskBatchMultiLayerCycleBoxMap.get(batch1);
            TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> box2 = taskBatchMultiLayerCycleBoxMap.get(batch2);
            if (box1!=null && box2 != null)
                return box1.getId() - box2.getId();
            else return 0;
        };
        Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskLength = Comparator.comparing(TaskBatch::getTaskSize);
        Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> size = Comparator.comparing(TaskBatch::getBatchSize);
        Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> totalBandwidth = Comparator.comparing(TaskBatch::getTotalTaskBandwidth);
        Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> maxSingleTaskBandwidth = Comparator.comparing(TaskBatch::getMaxTaskBandwidth);
        Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> batchID = Comparator.comparing(TaskBatch::hashCode);

        taskBatchSortedSet = new TreeSet<>(
                yearGroup.reversed() // Least nesting first - i.e. the root of the allocation tree. #1
                .thenComparing(nesting) // #2
                .thenComparing(boxID) // #3
                .thenComparing(taskLength.reversed())  // Largest task lengths first. #4
                .thenComparing(maxSingleTaskBandwidth.reversed()) // Biggest single bandwidth task.
                .thenComparing(size) // Batches with fewest tasks first, to keep the combinations suppressed. #5
                .thenComparing(totalBandwidth.reversed()) // Bigger bandwidth first. #6
                .thenComparing(batchID)); // Tie breaker #7
        return taskBatchSortedSet;
    }

    @Override
    public Deque<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> getTaskBatchForwardsDeque() {
        return new ArrayDeque<>(taskBatchSortedSet);
    }

    public void addAcademicLevel(KnowledgeLevel knowledgeLevel) {
        cycleBoxList.forEach(box -> this.retrieveCyclesAndQueueBatches(box, knowledgeLevel));
    }

    private void retrieveCyclesAndQueueBatches(NoOverlapDomainBox noOverlapDomainBox, KnowledgeLevel knowledgeLevel) {
        List<WorkSchemaNodeTaskSource> factoriesForBox = this.taskSourceBoxCache.getTaskSourceList(noOverlapDomainBox);

        if (factoriesForBox==null || factoriesForBox.isEmpty()) {
            return;
        }

        int degreeOfNesting = noOverlapDomainBox.getDegreeOfNesting();

        while (true) {
            int currentTokenSize = factoriesForBox.stream().map(WorkSchemaNodeTaskSource::getMaxUnallocatedTokenSize).max(Comparator.naturalOrder()).orElse(ZERO_TOKEN_SIZE);
            if (currentTokenSize == ZERO_TOKEN_SIZE) {
                return;
            }


            // Acquiring data to set up a new auction.
            List<WorkSchemaNodeTaskSource> factoriesMatchingThisTokenSize = factoriesForBox.stream()
                    .filter(cycleFactory -> cycleFactory.hasTokensOfSize(currentTokenSize))
                    .toList();

            List<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskRequestList = new ArrayList<>();

            for (WorkSchemaNodeTaskSource workProjectSeriesFactory : factoriesMatchingThisTokenSize) {
                TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskOfSize = workProjectSeriesFactory.getTaskRequest(currentTokenSize);
                taskRequestList.add(taskOfSize);
            }

            TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryTaskBatch = new TaskBatch<>(taskRequestList, degreeOfNesting, currentTokenSize);

            taskBatchYearGroupMap.put(cycleFactoryTaskBatch, knowledgeLevel);
            taskBatchMultiLayerCycleBoxMap.put(cycleFactoryTaskBatch, noOverlapDomainBox);
            taskBatchSortedSet.add(cycleFactoryTaskBatch);
        }

    }

    @Override
    public WorkerPoolManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getWorkerPoolManager() {
        return new CycleFactoryWorkerPoolManager(taskBatchMultiLayerCycleBoxMap);
    }


}

