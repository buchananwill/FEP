package com.futuredyme.DomainData.WorkshopScheduling.Logical;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.DomainData.EducationScheduling.Cycle.EntryTokenManager;
import com.futuredyme.Generic.Data.Calendar.Event;
import com.futuredyme.Generic.Data.WorkScheduling.WorkTask;
import com.futuredyme.Generic.Data.Roles.ProviderRole;
import com.futuredyme.Generic.Data.Models.CycleSubspanGroup;
import com.futuredyme.Generic.Data.ServiceScheduling.Schema.DeliveryAllocation;
import com.futuredyme.Generic.Data.ServiceScheduling.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Generic.Data.Calendar.Schedule;
import com.futuredyme.Generic.Data.ServiceScheduling.WorkTaskSeries;
import com.futuredyme.Generic.Data.ServiceScheduling.WorkProjectSeries;
import com.futuredyme.Generic.Data.Services.ServiceProductType;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Stream;

/**
 * Corresponds to single product output, e.g. a finished bike.
 * This product may comprise a series of tasks which can be separately scheduled and executed.
 * */
public class WorkshopSeriesBuilder implements TaskSource<WorkshopSeriesBuilder, WorkshopTime> {

    private final WorkshopWorkerPoolManager workshopWorkerPoolManager;

    public ServiceProductType getServiceProductType() {
        return workProjectSeries.getServiceProductCycleSchema().getServiceProductType();
    }

    private final Map<WorkTaskSeries, Event> productScheduleEventMap = new HashMap<>();


    private final WorkProjectSeries workProjectSeries;

    private final WorkTask workTask;

    Map<WorkerGrouping<WorkshopSeriesBuilder, WorkshopTime>, WorkTaskSeries> workerGroupingServiceProductMap = new HashMap<>();

    private final EntryTokenManager<WorkshopSeriesBuilder, WorkshopTime> tokenManager = new EntryTokenManager<>(this);

    public WorkshopSeriesBuilder(WorkshopWorkerPoolManager workshopWorkerPoolManager, WorkTask workTask) {
        this.workshopWorkerPoolManager = workshopWorkerPoolManager;
        this.workTask = workTask;
        WorkProjectSeriesSchema workProjectSeriesSchema = workTask.getServiceProductSeriesSchema();
        workProjectSeries = new WorkProjectSeries(workProjectSeriesSchema);
        List<DeliveryAllocation> deliveryAllocations = workProjectSeriesSchema.getDeliveryAllocations();
        List<EntryToken<WorkshopSeriesBuilder, WorkshopTime>> entryTokenList = deliveryAllocations.stream().flatMap(deliveryAllocation -> Stream.generate(() -> new EntryToken<WorkshopSeriesBuilder, WorkshopTime>(deliveryAllocation.getSize())).limit(deliveryAllocation.getCount())).toList();
        tokenManager.addAll(entryTokenList);
    }

    public WorkProjectSeries build() {
        if (!workProjectSeries.getCompletedStatus()) throw new IllegalStateException("Attempting to build incomplete ServiceProductSeries: " + workProjectSeries);
        return workProjectSeries;
    }

    @Override
    public TaskRequest<WorkshopSeriesBuilder, WorkshopTime> getLargestUnallocatedTask() {
        return tokenManager.getLargestUnallocatedTask();
    }

    @Override
    public TaskRequest<WorkshopSeriesBuilder, WorkshopTime> getTaskOfSize(int size) {
        return tokenManager.getTaskOfSize(size);
    }

    @Override
    public void receiveWorkerGrouping(@NotNull WorkerGrouping<WorkshopSeriesBuilder, WorkshopTime> workerGrouping, @NotNull TaskRequest<WorkshopSeriesBuilder, WorkshopTime> taskRequest) {
        WorkshopTime workshopTime = workerGrouping.unboxWorkerGrouping(taskRequest);
        CycleSubspanGroup cycleSubspanGroup = workshopTime.getCycleSubspanGroup();
        Schedule schedule = workshopTime.getSchedule();
        ProviderRole providerRole = workshopTime.getServiceCompetency().getProviderRole();
        WorkTaskSeries workTaskSeries = new WorkTaskSeries(cycleSubspanGroup, providerRole, this.workProjectSeries);
        workTaskSeries.setSchedule(schedule);
        workProjectSeries.addProduct(workTaskSeries);
        workerGroupingServiceProductMap.put(workerGrouping, workTaskSeries);
        tokenManager.setTokenCompleted(taskRequest.getEntryToken());
        workshopWorkerPoolManager.removeWorkshopTimeFromPool(workshopTime);
        if (tokenManager.hasNoUnusedTokens() && tokenManager.hasNoPendingTokens()) {
            this.workProjectSeries.setCompletedStatus(true);
        }
        Event scheduleWorkshopTime = workshopTime.getScheduleEvent();
        scheduleWorkshopTime.setEventReason(this.workTask);
        scheduleWorkshopTime.setCalendar(providerRole.getDefaultCalendar());
        scheduleWorkshopTime.setName("Workshop Job");
        scheduleWorkshopTime.setDescription(workTask.getServiceProductSeriesSchema().getName());
        productScheduleEventMap.put(workTaskSeries, scheduleWorkshopTime);
    }

    @Override
    public void recallWorkerGrouping(@NotNull WorkerGrouping<WorkshopSeriesBuilder, WorkshopTime> workerGrouping, @NotNull TaskRequest<WorkshopSeriesBuilder, WorkshopTime> taskRequest) {
        WorkTaskSeries workTaskSeries = workerGroupingServiceProductMap.get(workerGrouping);
        workProjectSeries.getServiceProducts().remove(workTaskSeries);
        tokenManager.undoCompletedToken(taskRequest);
        WorkshopTime workshopTime = workerGrouping.unboxWorkerGrouping(taskRequest);
        workshopWorkerPoolManager.returnWorkshopTimeToPool(workshopTime);
        this.workProjectSeries.setCompletedStatus(false);
        productScheduleEventMap.remove(workTaskSeries);
    }

    @Override
    public WorkshopSeriesBuilder unboxSource() {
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
    public Set<WorkerDomain<WorkshopSeriesBuilder, WorkshopTime>> getUnusedDomains() {
        return null;
    }

    @Override
    public List<WorkshopSeriesBuilder> getNodeLinks() {
        return null;
    }

    public WorkTask getWorkshopTask() {
        return workTask;
    }

    public Collection<Event> getScheduleEvents() {
        return productScheduleEventMap.values();
    }
}
