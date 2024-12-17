package com.futuredyme.Scheduling.Build.TaskBatchQueue;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.QueueTree.TaskQueueBuilder;
import com.futuredyme.Algorithms.QueueTree.WorkerPoolManager;
import com.futuredyme.DataStructures.AuctionHouseStateChunked;
import com.futuredyme.Dto.ScheduleBom.OrganizationWorkPlanDto;
import com.futuredyme.Dto.ScheduleBom.ScheduleBom;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.Build.Boxes.PartyBoxCache;
import com.futuredyme.Scheduling.Build.Managers.FactoryWorkerPoolManager;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.TaskSourceBoxCache;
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
    private final Supplier<AuctionHouseStateChunked> stateChunkedSupplier;
    private final Map<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>, NoOverlapDomainBox> taskBatchBoxMap = new LinkedHashMap<>();
    private FactoryWorkerPoolManager factoryWorkerPoolManager;


    public TaskForestQueueBuilder(TaskSourceBoxCache taskSourceBoxCache, ScheduleBom scheduleBom, Supplier<AuctionHouseStateChunked> stateChunkedSupplier, PartyBoxCache partyBoxCache) {
        this.taskSourceBoxCache = taskSourceBoxCache;
        this.stateChunkedSupplier = stateChunkedSupplier;
        taskBatchComparatorFactory = new Factory(scheduleBom, partyBoxCache, taskBatchBoxMap);
        taskSourceBoxCache.getBoxList().forEach(this::retrieveSourceListAndQueueBatches);
    }

    private @NotNull Set<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> initializeTaskBatchTreeSet() {
        Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskBatchComparator = getTaskBatchComparator();


        return new TreeSet<>(taskBatchComparator);
    }

    private @NotNull Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> getTaskBatchComparator() {
        return Arrays.stream(BatchComparator.values())
                .map(taskBatchComparatorFactory::get)
                .reduce(Comparator::thenComparing)
                .orElseThrow();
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

            TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryTaskBatch = new TaskBatch<>(taskRequestList, degreeOfNesting, currentTokenSize, stateChunkedSupplier);
            taskBatchBoxMap.put(cycleFactoryTaskBatch, noOverlapDomainBox);
        }

    }

    @Override
    public WorkerPoolManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getWorkerPoolManager() {
        if (factoryWorkerPoolManager == null) factoryWorkerPoolManager = new FactoryWorkerPoolManager(taskBatchBoxMap);
        return factoryWorkerPoolManager;
    }


}

