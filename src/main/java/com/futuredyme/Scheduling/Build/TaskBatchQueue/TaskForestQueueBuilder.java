package com.futuredyme.Scheduling.Build.TaskBatchQueue;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.QueueTree.TaskQueueBuilder;
import com.futuredyme.Algorithms.QueueTree.WorkerPoolManager;
import com.futuredyme.DataStructures.AuctionHouseStateChunked;
import com.futuredyme.Dto.ScheduleBom.OrganizationWorkPlanDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.Build.Boxes.PartyBoxCache;
import com.futuredyme.Scheduling.Build.Managers.FactoryWorkerPoolManager;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.TaskSourceBoxCache;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Supplier;

public class TaskForestQueueBuilder implements TaskQueueBuilder<WorkProjectSeriesFactory, CycleWorkerGrouping> {
    public static final int ZERO_TOKEN_SIZE = 0;
    private final TaskSourceBoxCache taskSourceBoxCache;
    private final Comparator<OrganizationWorkPlanDto> boxOwnerRootComparator;
    private final Supplier<AuctionHouseStateChunked> stateChunkedSupplier;
    private final PartyBoxCache partyBoxCache;
    private final Set<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskBatchSortedSet;
    private final Map<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>, NoOverlapDomainBox> taskBatchBoxMap = new HashMap<>();
    private FactoryWorkerPoolManager factoryWorkerPoolManager;


    public TaskForestQueueBuilder(TaskSourceBoxCache taskSourceBoxCache, Comparator<OrganizationWorkPlanDto> boxOwnerComparator, Supplier<AuctionHouseStateChunked> stateChunkedSupplier, PartyBoxCache partyBoxCache) {
        this.taskSourceBoxCache = taskSourceBoxCache;
        this.boxOwnerRootComparator = boxOwnerComparator;
        this.stateChunkedSupplier = stateChunkedSupplier;
        this.partyBoxCache = partyBoxCache;
        taskBatchSortedSet = initializeTaskBatchTreeSet();
        taskSourceBoxCache.getBoxList().forEach(this::retrieveSourceListAndQueueBatches);
    }

    private @NotNull Set<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> initializeTaskBatchTreeSet() {
        final Set<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskBatchSortedSet;

        Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> ownerComparator = (batch1, batch2) -> boxOwnerRootComparator.compare(
                partyBoxCache.getOwner(taskBatchBoxMap.get(batch1)),
                partyBoxCache.getOwner(taskBatchBoxMap.get(batch2))
        );

        Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskSizeComparator = Comparator.comparing(TaskBatch::getTaskSize);

        Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskBatchComparator = TaskBatch.getComparator();


        taskBatchSortedSet = new TreeSet<>(
                taskSizeComparator.reversed()
                        .thenComparing(ownerComparator)
                        .thenComparing(taskBatchComparator)
        );
        return taskBatchSortedSet;
    }

    @Override
    public Deque<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> getTaskBatchForwardsDeque() {
        return new ArrayDeque<>(taskBatchSortedSet);
    }

    public void addAcademicLevel() {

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
            taskBatchSortedSet.add(cycleFactoryTaskBatch);
        }

    }

    @Override
    public WorkerPoolManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getWorkerPoolManager() {
        if (factoryWorkerPoolManager == null) factoryWorkerPoolManager = new FactoryWorkerPoolManager(taskBatchBoxMap);
        return factoryWorkerPoolManager;
    }


}

