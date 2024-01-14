package com.futuredyme.DomainData.WorkshopScheduling.Logical;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.DomainData.EducationScheduling.Cycle.EntryTokenManager;
import com.futuredyme.GenericData.Calendar.ScheduleEvent;
import com.futuredyme.DomainData.WorkshopScheduling.Entities.ScheduleWorkshopTime;
import com.futuredyme.DomainData.WorkshopScheduling.Entities.WorkshopTask;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderRole;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.ServiceScheduling.Schema.DeliveryAllocation;
import com.futuredyme.GenericData.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.Calendar.Schedule;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProduct;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.GenericData.Services.ServiceProductType;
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
        return serviceProductSeries.getServiceProductCycleSchema().getServiceProductType();
    }

    private final Map<ServiceProduct, ScheduleEvent> productScheduleEventMap = new HashMap<>();


    private final ServiceProductSeries serviceProductSeries;

    private final WorkshopTask workshopTask;

    Map<WorkerGrouping<WorkshopSeriesBuilder, WorkshopTime>, ServiceProduct> workerGroupingServiceProductMap = new HashMap<>();

    private final EntryTokenManager<WorkshopSeriesBuilder, WorkshopTime> tokenManager = new EntryTokenManager<>(this);

    public WorkshopSeriesBuilder(WorkshopWorkerPoolManager workshopWorkerPoolManager, WorkshopTask workshopTask) {
        this.workshopWorkerPoolManager = workshopWorkerPoolManager;
        this.workshopTask = workshopTask;
        ServiceProductSeriesSchema serviceProductSeriesSchema = workshopTask.getServiceProductSeriesSchema();
        serviceProductSeries = new ServiceProductSeries(serviceProductSeriesSchema);
        List<DeliveryAllocation> deliveryAllocations = serviceProductSeriesSchema.getDeliveryAllocations();
        List<EntryToken<WorkshopSeriesBuilder, WorkshopTime>> entryTokenList = deliveryAllocations.stream().flatMap(deliveryAllocation -> Stream.generate(() -> new EntryToken<WorkshopSeriesBuilder, WorkshopTime>(deliveryAllocation.getSize())).limit(deliveryAllocation.getCount())).toList();
        tokenManager.addAll(entryTokenList);
    }

    public ServiceProductSeries build() {
        if (!serviceProductSeries.getCompletedStatus()) throw new IllegalStateException("Attempting to build incomplete ServiceProductSeries: " + serviceProductSeries);
        return serviceProductSeries;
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
        ServiceProduct serviceProduct = new ServiceProduct(cycleSubspanGroup, providerRole, this.serviceProductSeries);
        serviceProduct.setSchedule(schedule);
        serviceProductSeries.addProduct(serviceProduct);
        workerGroupingServiceProductMap.put(workerGrouping, serviceProduct);
        tokenManager.setTokenCompleted(taskRequest.getEntryToken());
        workshopWorkerPoolManager.removeWorkshopTimeFromPool(workshopTime);
        if (tokenManager.hasNoUnusedTokens() && tokenManager.hasNoPendingTokens()) {
            this.serviceProductSeries.setCompletedStatus(true);
        }
        ScheduleWorkshopTime scheduleWorkshopTime = workshopTime.getScheduleWorkshopTime();
        scheduleWorkshopTime.setWorkshopTask(this.workshopTask);
        scheduleWorkshopTime.setCalendar(providerRole.getDefaultCalendar());
        scheduleWorkshopTime.setName("Workshop Job");
        scheduleWorkshopTime.setDescription(workshopTask.getServiceProductSeriesSchema().getName());
        productScheduleEventMap.put(serviceProduct, scheduleWorkshopTime);
    }

    @Override
    public void recallWorkerGrouping(@NotNull WorkerGrouping<WorkshopSeriesBuilder, WorkshopTime> workerGrouping, @NotNull TaskRequest<WorkshopSeriesBuilder, WorkshopTime> taskRequest) {
        ServiceProduct serviceProduct = workerGroupingServiceProductMap.get(workerGrouping);
        serviceProductSeries.getServiceProducts().remove(serviceProduct);
        tokenManager.undoCompletedToken(taskRequest);
        WorkshopTime workshopTime = workerGrouping.unboxWorkerGrouping(taskRequest);
        workshopWorkerPoolManager.returnWorkshopTimeToPool(workshopTime);
        this.serviceProductSeries.setCompletedStatus(false);
        productScheduleEventMap.remove(serviceProduct);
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

    public WorkshopTask getWorkshopTask() {
        return workshopTask;
    }

    public Collection<ScheduleEvent> getScheduleEvents() {
        return productScheduleEventMap.values();
    }
}
