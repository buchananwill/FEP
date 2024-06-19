package com.futuredyme.WorkshopScheduling;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.*;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Entities.Calendar.Event;
import com.futuredyme.Entities.Scheduling.Work.Tasks.WorkTask;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * Corresponds to single product output, e.g. a finished bike.
 * This product may comprise a series of tasks which can be separately scheduled and executed.
 * */
public class WorkshopProjectBuilder implements TaskSource<WorkshopProjectBuilder, WorkshopTime> {

    private final WorkshopWorkerPoolManager workshopWorkerPoolManager;

    public WorkTaskType getWorkTaskType() {
        return workTask.getType();
    }

    private final Map<WorkTask, Event> productScheduleEventMap = new HashMap<>();


    private final WorkTask workTask;

    Map<WorkerGrouping<WorkshopProjectBuilder, WorkshopTime>, WorkTask> workerGroupingServiceProductMap = new HashMap<>();

    private final GenericEntryTokenManager<WorkshopProjectBuilder, WorkshopTime> tokenManager = new GenericEntryTokenManager<>(this);

    public WorkshopProjectBuilder(WorkshopWorkerPoolManager workshopWorkerPoolManager, WorkTask workTask) {
        this.workshopWorkerPoolManager = workshopWorkerPoolManager;
        this.workTask = workTask;
        List<EntryToken<WorkshopProjectBuilder, WorkshopTime>> entryTokenList =new ArrayList<>();
        Integer durationInCycleSubspans = workTask.getType().getDurationInCycleSubspans();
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
        return tokenManager.getNextUnallocatedTask();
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
        ProviderRole providerRole = workshopTime.getServiceCompetency().getParty().getProviderRoles().stream().filter(providerRole1 -> providerRole1.getType().equals(workshopTime.getServiceCompetency().getProviderRoleType())).findFirst().orElseThrow();

        workerGroupingServiceProductMap.put(workerGrouping, workTask);
        tokenManager.setTokenCompleted(taskRequest.getEntryToken());
        workshopWorkerPoolManager.removeWorkshopTimeFromPool(workshopTime);

        Event scheduleWorkshopTime = workshopTime.getScheduleEvent();
        scheduleWorkshopTime.setEventReason(this.workTask);
        scheduleWorkshopTime.setCalendar(providerRole.getDefaultCalendar());
        scheduleWorkshopTime.setName("Workshop Job");
        scheduleWorkshopTime.setDescription(workTask.getType().getName());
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
        return tokenManager.peekUnusedTokenQueue().stream().anyMatch(token -> token.size() == tokenSize);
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
        List<EntryToken<WorkshopProjectBuilder, WorkshopTime>> entryTokenList = tokenManager.peekUnusedTokenQueue();
        return entryTokenList.isEmpty() ? 0 : entryTokenList.get(0).size();
    }

    @Override
    public int countTokensOfSize(int tokenSize) {
        return (int) tokenManager.peekUnusedTokenQueue().stream().filter(cycleFactoryEntryToken -> cycleFactoryEntryToken.size() == tokenSize).count();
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
