package com.futuredyme.DomainData.WorkshopScheduling.Logical;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.QueueTree.TaskQueueBuilder;
import com.futuredyme.Algorithms.QueueTree.WorkerPoolManager;
import com.futuredyme.DomainData.WorkshopScheduling.Entities.WorkshopTask;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDateTime;
import java.util.*;

public class WorkshopTaskQueueBuilder implements TaskQueueBuilder<WorkshopSeriesBuilder, WorkshopTime> {

    private final LocalDateTime scheduleStartTime;

    private final LocalDateTime latestDueDate;

    private final List<WorkshopSeriesBuilder> workshopSeriesBuilderList;

    private final WorkshopWorkerPoolManager workshopWorkerPoolManager;

    private final List<TaskRequest<WorkshopSeriesBuilder, WorkshopTime>> taskRequestList;
    private final Map<WorkshopTypeSize, Set<TaskRequest<WorkshopSeriesBuilder, WorkshopTime>>> workshopTypeSizeTaskRequestSetMap;

    public WorkshopTaskQueueBuilder(LocalDateTime scheduleStartTime, List<WorkshopSeriesBuilder> workshopSeriesBuilderList, WorkshopWorkerPoolManager workshopWorkerPoolManager) {
        this.scheduleStartTime = scheduleStartTime;
        this.workshopSeriesBuilderList = workshopSeriesBuilderList;
        latestDueDate = workshopSeriesBuilderList.stream().map(WorkshopSeriesBuilder::getWorkshopTask).map(WorkshopTask::getDueDate).max(Comparator.naturalOrder()).orElseThrow();
        this.workshopWorkerPoolManager = workshopWorkerPoolManager;
        workshopWorkerPoolManager.compileSchedulesAvailabilityUntil(latestDueDate);
        taskRequestList = new ArrayList<>();
        for (WorkshopSeriesBuilder workshopSeriesBuilder : workshopSeriesBuilderList) {
            while (workshopSeriesBuilder.getMaxUnallocatedTokenSize() > 0) {
                taskRequestList.add(workshopSeriesBuilder.getLargestUnallocatedTask());
            }
        }

        workshopTypeSizeTaskRequestSetMap = new HashMap<>();
        for (TaskRequest<WorkshopSeriesBuilder, WorkshopTime> taskRequest : taskRequestList) {
            WorkshopTypeSize workshopTypeSize = getWorkshopTypeSize(taskRequest);
            workshopTypeSizeTaskRequestSetMap.computeIfAbsent(workshopTypeSize, k -> new HashSet<>()).add(taskRequest);
        }

        taskRequestList.sort(getTaskQueueComparator());


    }



    private Comparator<TaskRequest<WorkshopSeriesBuilder, WorkshopTime>> getTaskQueueComparator() {
        return (request1, request2) -> {
            LocalDateTime dueDate1 = request1.getTaskSource().unboxSource().getWorkshopTask().getDueDate();
            LocalDateTime dueDate2 = request2.getTaskSource().unboxSource().getWorkshopTask().getDueDate();

            int dueDateComparison = dueDate1.compareTo(dueDate2);
            LocalDateTime oneWeekAway = LocalDateTime.now().plusDays(7);

            // If the due date for either is close, return the soonest task as priority.
            if (dueDate1.isBefore(oneWeekAway) || dueDate2.isBefore(oneWeekAway))
                return dueDateComparison;

            WorkshopTypeSize workshopTypeSize1 = getWorkshopTypeSize(request1);
            WorkshopTypeSize workshopTypeSize2 = getWorkshopTypeSize(request2);

            int typeSizeTime1 = workshopWorkerPoolManager.calculateTypeSizeTime(dueDate1, workshopTypeSize1);
            int typeSizeTime2 = workshopWorkerPoolManager.calculateTypeSizeTime(dueDate2, workshopTypeSize2);

            int numberOfTypeSizeNeeded1 = workshopTypeSizeTaskRequestSetMap.get(workshopTypeSize1).size();
            int numberOfTypeSizeNeeded2 = workshopTypeSizeTaskRequestSetMap.get(workshopTypeSize2).size();

            double ratio1 = (double) typeSizeTime1 / numberOfTypeSizeNeeded1;
            double ratio2 = (double) typeSizeTime2 / numberOfTypeSizeNeeded2;

            // Start with the work rate comparison.
            if (ratio1 != ratio2) return ratio1 - ratio2 < 0 ? -1 : 1;
            // Then revert to the due date.
            if (!dueDate1.equals(dueDate2)) return dueDateComparison;
            // Return the bigger task if we reach this comparison
            int taskSize1 = workshopTypeSize1.taskSize();
            int taskSize2 = workshopTypeSize2.taskSize();
            if (taskSize1 != taskSize2) return taskSize2 - taskSize1;
            // Return the busier task TypeSize is we reach this comparison
            if (numberOfTypeSizeNeeded1 != numberOfTypeSizeNeeded2) return numberOfTypeSizeNeeded2 - numberOfTypeSizeNeeded1;
            return request1.hashCode() - request2.hashCode();
        };
    }

    @NotNull
    private static WorkshopTypeSize getWorkshopTypeSize(TaskRequest<WorkshopSeriesBuilder, WorkshopTime> request1) {
        return new WorkshopTypeSize(request1.getEntryTokenSize(), request1.getTaskSource().unboxSource().getServiceProductType());
    }

    @Override
    public Deque<TaskBatch<WorkshopSeriesBuilder, WorkshopTime>> getTaskBatchForwardsDeque() {
        Deque<TaskBatch<WorkshopSeriesBuilder, WorkshopTime>> responseDeque = new ArrayDeque<>();
        taskRequestList.stream().map(tr -> new TaskBatch<>(List.of(tr), 0, tr.getEntryTokenSize())).forEach(responseDeque::addLast);
        return responseDeque;
    }

    @Override
    public WorkerPoolManager<WorkshopSeriesBuilder, WorkshopTime> getWorkerPoolManager() {
        return this.workshopWorkerPoolManager;
    }

    public List<WorkshopSeriesBuilder> getWorkshopSeriesBuilderList() {
        return workshopSeriesBuilderList;
    }
}
