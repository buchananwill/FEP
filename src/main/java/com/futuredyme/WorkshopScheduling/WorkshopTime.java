package com.futuredyme.WorkshopScheduling;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Entities.Calendar.Event;
import com.futuredyme.Entities.Calendar.EventAttendance;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Calendar.Schedule;

import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WorkshopTime implements WorkerGrouping<WorkshopProjectBuilder, WorkshopTime> {

    private final Schedule schedule;

    private final ProviderRoleTypeWorkTaskTypeSuitability providerRoleTypeWorkTaskTypeSuitability;

    private final CycleSubspanGroup cycleSubspanGroup;

    private final Event event;
    private final Set<Worker<WorkshopProjectBuilder, WorkshopTime>> workerSet = new HashSet<>();
    private final EventAttendance eventAttendance;

    public WorkshopTime(Schedule schedule, ProviderRoleTypeWorkTaskTypeSuitability providerRoleTypeWorkTaskTypeSuitability, CycleSubspanGroup cycleSubspanGroup, List<ProviderRoleAvailability> providerRoleAvailabilityList) {
        this.schedule = schedule;
        this.providerRoleTypeWorkTaskTypeSuitability = providerRoleTypeWorkTaskTypeSuitability;
        this.cycleSubspanGroup = cycleSubspanGroup;
        event = new Event(schedule, cycleSubspanGroup);
        eventAttendance = new EventAttendance(event, providerRoleTypeWorkTaskTypeSuitability.getParty());
        providerRoleAvailabilityList.stream().map(WorkshopTimeUnit::new).forEach(workerSet::add);
    }

    public Schedule getSchedule() {
        return schedule;
    }




    public CycleSubspanGroup getCycleSubspanGroup() {
        return cycleSubspanGroup;
    }

    @Override
    public Set<Worker<WorkshopProjectBuilder, WorkshopTime>> getWorkers() {
        return Set.copyOf(workerSet);
    }

    @Override
    public int getSize() {
        return cycleSubspanGroup.getSize();
    }

    @Override
    public void setScarcityFactor(double scarcityFactor) {

    }

    @Override
    public double getScarcityFactor() {
        return 1;
    }

    @Override
    public TaskCost calculateMaxWorkerCost(TaskRequest<WorkshopProjectBuilder, WorkshopTime> taskRequest) {
        return new TaskCost(this.event.getEventEnd().toEpochSecond(ZoneOffset.ofHours(0)));
    }

    @Override
    public TaskCost calculateMinWorkerCost(TaskRequest<WorkshopProjectBuilder, WorkshopTime> taskRequest) {
        return new TaskCost(this.event.getEventEnd().toEpochSecond(ZoneOffset.ofHours(0)));
    }

    @Override
    public TaskCost calculateTotalCost(TaskRequest<WorkshopProjectBuilder, WorkshopTime> taskRequest) {
        TaskCost taskCost = new TaskCost(this.event.getEventEnd().toEpochSecond(ZoneOffset.ofHours(0)));
        taskCost.modifyProduct(1 / (getServiceCompetency().getRating()));
        return taskCost;
    }

    @Override
    public WorkshopTime unboxWorkerGrouping(TaskRequest<WorkshopProjectBuilder, WorkshopTime> taskRequest) {
        return this;
    }

    @Override
    public boolean boxedWorkerGroupingIsEqual(WorkshopTime workerGroup) {
        return this.equals(workerGroup);
    }

    public ProviderRoleTypeWorkTaskTypeSuitability getServiceCompetency() {
        return providerRoleTypeWorkTaskTypeSuitability;
    }

    public Event getScheduleEvent() {
        return event;
    }

    public EventAttendance getScheduleEventAttendance() {
        return eventAttendance;
    }
}
