package com.futuredyme.Scheduling.Build.TaskBatchQueue;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatchGeneric;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.QueueTree.TaskQueueBuilder;
import com.futuredyme.Algorithms.QueueTree.WorkerPoolManager;
import com.futuredyme.Algorithms.Sorting.WeightedComparator;
import com.futuredyme.Algorithms.Sorting.WeightedComparatorPipeline;
import com.futuredyme.DataStructures.AuctionHouseStateChunked;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.Build.Managers.FactoryWorkerPoolManager;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.TaskSourceBoxCache;
import com.futuredyme.Scheduling.Cache.SchedulingContext;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Comparators.BatchComparator;
import com.futuredyme.Scheduling.TaskSources.Comparators.Factory;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class TaskForestQueueBuilder implements TaskQueueBuilder<WorkProjectSeriesFactory, CycleWorkerGrouping> {
    public static final int ZERO_TOKEN_SIZE = 0;
    private final TaskSourceBoxCache taskSourceBoxCache;
    private final Factory taskBatchComparatorFactory;
    private final SchedulingContext schedulingContext;
    private final Supplier<AuctionHouseStateChunked> stateChunkedSupplier;
    private final Map<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>, NoOverlapDomainBox> taskBatchBoxMap = new LinkedHashMap<>();
    private FactoryWorkerPoolManager factoryWorkerPoolManager;


    public TaskForestQueueBuilder(@NotNull SchedulingContext schedulingContext) {
        this.taskSourceBoxCache = schedulingContext.getTaskSourceBoxCache();
        this.stateChunkedSupplier = schedulingContext.getSchedulingLiveState()::getStateChunked;
        taskBatchComparatorFactory = new Factory(schedulingContext);
        this.schedulingContext = schedulingContext;
        this.taskSourceBoxCache.getBoxList().forEach(this::retrieveSourceListAndQueueBatches);
    }

    private @NotNull Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> getTaskBatchComparator() {
        Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskSizeComparator = taskBatchComparatorFactory.get(BatchComparator.TASK_SIZE);
        Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> idTieBreaker = taskBatchComparatorFactory.get(BatchComparator.ID);

        Map<BatchComparator, Float> weightingMap = Map.of(
                BatchComparator.NETWORK_SIZE, 1F,
                BatchComparator.BOX_TOPOLOGICAL_SORT, 1F,
                BatchComparator.BATCH_SIZE, 0F,
                BatchComparator.TOTAL_BANDWIDTH, 0F,
                BatchComparator.WORK_TASK_TYPE_INDEX, 0F
        );

        List<WeightedComparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>>> taskBatchComparatorList = weightingMap.entrySet().stream()
                .map(batchComparatorFloatEntry -> {
                    Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> batchComparator = taskBatchComparatorFactory.get(batchComparatorFloatEntry.getKey());
                    return new WeightedComparator<>(batchComparator, batchComparatorFloatEntry.getValue());
                })
                .toList();
        WeightedComparatorPipeline<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> weightedComparatorPipeline = new WeightedComparatorPipeline<>(taskBatchComparatorList);

        return taskSizeComparator
                .thenComparing(weightedComparatorPipeline)
                .thenComparing(idTieBreaker);
    }

    @Override
    public Deque<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> getTaskBatchForwardsDeque() {
        return taskBatchBoxMap.keySet().stream().sorted(getTaskBatchComparator()).collect(Collectors.toCollection(ArrayDeque::new));
    }



    private void retrieveSourceListAndQueueBatches(NoOverlapDomainBox noOverlapDomainBox) {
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

            for (WorkSchemaNodeTaskSource taskSource : factoriesMatchingThisTokenSize) {
                TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskOfSize = taskSource.getTaskRequest(currentTokenSize);
                taskRequestList.add(taskOfSize);
            }

            TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryTaskBatch = new TaskBatchGeneric<>(taskRequestList, degreeOfNesting, currentTokenSize, stateChunkedSupplier);
            BoxOwnerAwareTaskBatch boxOwnerAwareTaskBatch = new BoxOwnerAwareTaskBatch(cycleFactoryTaskBatch, noOverlapDomainBox, schedulingContext.getPartyBoxCache().getOwner(noOverlapDomainBox));
            taskBatchBoxMap.put(boxOwnerAwareTaskBatch, noOverlapDomainBox);
        }

    }

    @Override
    public WorkerPoolManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getWorkerPoolManager() {
        if (factoryWorkerPoolManager == null) factoryWorkerPoolManager = new FactoryWorkerPoolManager(taskBatchBoxMap);
        return factoryWorkerPoolManager;
    }


}

