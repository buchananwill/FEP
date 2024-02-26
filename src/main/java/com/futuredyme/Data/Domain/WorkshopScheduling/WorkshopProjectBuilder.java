package com.futuredyme.Data.Domain.WorkshopScheduling;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.EntryTokenManager;
import com.futuredyme.Data.Generic.Calendar.Event;
import com.futuredyme.Data.Generic.WorkScheduling.Projects.WorkProject;
import com.futuredyme.Data.Generic.WorkScheduling.Tasks.WorkTask;
import com.futuredyme.Data.Generic.Roles.ProviderRole;
import com.futuredyme.Data.Generic.Time.CycleSubspanGroup;
import com.futuredyme.Data.Generic.SeriesScheduling.Schema.DeliveryAllocation;
import com.futuredyme.Data.Generic.SeriesScheduling.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Calendar.Schedule;
import com.futuredyme.Data.Generic.SeriesScheduling.WorkTaskSeries;
import com.futuredyme.Data.Generic.SeriesScheduling.WorkProjectSeries;
import com.futuredyme.Data.Generic.WorkScheduling.Tasks.WorkTaskType;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Stream;

/**
 * Corresponds to single product output, e.g. a finished bike.
 * This product may comprise a series of tasks which can be separately scheduled and executed.
 * */
public class WorkshopProjectBuilder implements TaskSource<WorkshopProjectBuilder, WorkshopTime> {

    private final WorkshopWorkerPoolManager workshopWorkerPoolManager;

    public WorkTaskType getWorkTaskType() {
        return workTask.getWorkTaskType();
    }

    private final Map<WorkTask, Event> productScheduleEventMap = new HashMap<>();


    private final WorkTask workTask;

    Map<WorkerGrouping<WorkshopProjectBuilder, WorkshopTime>, WorkTask> workerGroupingServiceProductMap = new HashMap<>();

    private final EntryTokenManager<WorkshopProjectBuilder, WorkshopTime> tokenManager = new EntryTokenManager<>(this);

    public WorkshopProjectBuilder(WorkshopWorkerPoolManager workshopWorkerPoolManager, WorkTask workTask) {
        this.workshopWorkerPoolManager = workshopWorkerPoolManager;
        this.workTask = workTask;
        List<EntryToken<WorkshopProjectBuilder, WorkshopTime>> entryTokenList =new ArrayList<>();
        Integer durationInCycleSubspans = workTask.getWorkTaskType().getDurationInCycleSubspans();
        EntryToken<WorkshopProjectBuilder, WorkshopTime> workshopTimeEntryToken = new EntryToken<>(durationInCycleSubspans);
        entryTokenList.add(workshopTimeEntryToken);
        tokenManager.addAll(entryTokenList);
    }

    public WorkTask build() {
        if (!tokenManager.hasNoPendingTokens()) throw new IllegalStateException("Attempting to build incomplete workTask: " + workTask);
        return workTask;
    }

    @Override
    public TaskRequest<WorkshopProjectBuilder, WorkshopTime> getLargestUnallocatedTask() {
        return tokenManager.getLargestUnallocatedTask();
    }

    @Override
    public TaskRequest<WorkshopProjectBuilder, WorkshopTime> getTaskOfSize(int size) {
        return tokenManager.getTaskOfSize(size);
    }

    @Override
    public void receiveWorkerGrouping(@NotNull WorkerGrouping<WorkshopProjectBuilder, WorkshopTime> workerGrouping, @NotNull TaskRequest<WorkshopProjectBuilder, WorkshopTime> taskRequest) {
        WorkshopTime workshopTime = workerGrouping.unboxWorkerGrouping(taskRequest);
        CycleSubspanGroup cycleSubspanGroup = workshopTime.getCycleSubspanGroup();
        Schedule schedule = workshopTime.getSchedule();
        ProviderRole providerRole = workshopTime.getServiceCompetency().getProviderRole();

        workerGroupingServiceProductMap.put(workerGrouping, workTask);
        tokenManager.setTokenCompleted(taskRequest.getEntryToken());
        workshopWorkerPoolManager.removeWorkshopTimeFromPool(workshopTime);

        Event scheduleWorkshopTime = workshopTime.getScheduleEvent();
        scheduleWorkshopTime.setEventReason(this.workTask);
        scheduleWorkshopTime.setCalendar(providerRole.getDefaultCalendar());
        scheduleWorkshopTime.setName("Workshop Job");
        scheduleWorkshopTime.setDescription(workTask.getWorkTaskType().getName());
        productScheduleEventMap.put(workTask, scheduleWorkshopTime);
    }

    @Override
    public void recallWorkerGrouping(@NotNull WorkerGrouping<WorkshopProjectBuilder, WorkshopTime> workerGrouping, @NotNull TaskRequest<WorkshopProjectBuilder, WorkshopTime> taskRequest) {
        WorkTask workTask = workerGroupingServiceProductMap.get(workerGrouping);

        tokenManager.undoCompletedToken(taskRequest);
        WorkshopTime workshopTime = workerGrouping.unboxWorkerGrouping(taskRequest);
        workshopWorkerPoolManager.returnWorkshopTimeToPool(workshopTime);

        productScheduleEventMap.remove(workTask);
    }

    @Override
    public WorkshopProjectBuilder unboxSource() {
        return this;
    }

    @Override
    public boolean hasTokensOfSize(int tokenSize) {
        return tokenManager.hasTokensOfSize(tokenSize);
    }

    @Override
    public int getTotalTaskBandwidth() {
        return 1;
    }

    @Override
    public int getMaxTaskBandwidth() {
        return 1;
    }

    @Override
    public int getMaxUnallocatedTokenSize() {
        return tokenManager.getMaxUnallocatedTokenSize();
    }

    @Override
    public int countTokensOfSize(int tokenSize) {
        return tokenManager.countTokensOfSize(tokenSize);
    }

    @Override
    public Set<WorkerDomain<WorkshopProjectBuilder, WorkshopTime>> getUnusedDomains() {
        return null;
    }

    @Override
    public List<WorkshopProjectBuilder> getNodeLinks() {
        return null;
    }

    public WorkTask getWorkshopTask() {
        return workTask;
    }

    public Collection<Event> getScheduleEvents() {
        return productScheduleEventMap.values();
    }
}
