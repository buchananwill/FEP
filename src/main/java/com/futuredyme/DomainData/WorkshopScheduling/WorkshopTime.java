package com.futuredyme.DomainData.WorkshopScheduling;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.ServiceScheduling.Schedule;

import java.util.Set;

public class WorkshopTime implements WorkerGrouping<WorkshopSeriesBuilder, WorkshopTime> {

    private final Schedule schedule;

    private final ProviderPartyRole providerPartyRole;

    private final CycleSubspanGroup cycleSubspanGroup;

    public WorkshopTime(Schedule schedule, ProviderPartyRole providerPartyRole, CycleSubspanGroup cycleSubspanGroup) {
        this.schedule = schedule;
        this.providerPartyRole = providerPartyRole;
        this.cycleSubspanGroup = cycleSubspanGroup;
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public ProviderPartyRole getProviderPartyRole() {
        return providerPartyRole;
    }

    public CycleSubspanGroup getCycleSubspanGroup() {
        return cycleSubspanGroup;
    }

    @Override
    public Set<Worker<WorkshopSeriesBuilder, WorkshopTime>> getWorkers() {
        return null;
    }

    @Override
    public int getSize() {
        return 0;
    }

    @Override
    public void setScarcityFactor(double scarcityFactor) {

    }

    @Override
    public double getScarcityFactor() {
        return 0;
    }

    @Override
    public TaskCost calculateMaxWorkerCost(TaskRequest<WorkshopSeriesBuilder, WorkshopTime> taskRequest) {
        return null;
    }

    @Override
    public TaskCost calculateMinWorkerCost(TaskRequest<WorkshopSeriesBuilder, WorkshopTime> taskRequest) {
        return null;
    }

    @Override
    public TaskCost calculateTotalCost(TaskRequest<WorkshopSeriesBuilder, WorkshopTime> taskRequest) {
        return null;
    }

    @Override
    public WorkshopTime unboxWorkerGrouping(TaskRequest<WorkshopSeriesBuilder, WorkshopTime> taskRequest) {
        return null;
    }
}
