package com.futuredyme.DomainData.WorkshopScheduling.Logical;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.GenericData.Calendar.ScheduleEvent;
import com.futuredyme.GenericData.Calendar.ScheduleEventAttendance;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderAvailability;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ServiceCompetency;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.Calendar.Schedule;

import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WorkshopTime implements WorkerGrouping<WorkshopSeriesBuilder, WorkshopTime> {

    private final Schedule schedule;

    private final ServiceCompetency serviceCompetency;

    private final CycleSubspanGroup cycleSubspanGroup;

    private final ScheduleEvent scheduleEvent;
    private final Set<Worker<WorkshopSeriesBuilder, WorkshopTime>> workerSet = new HashSet<>();
    private final ScheduleEventAttendance scheduleEventAttendance;

    public WorkshopTime(Schedule schedule, ServiceCompetency serviceCompetency, CycleSubspanGroup cycleSubspanGroup, List<ProviderAvailability> providerAvailabilityList) {
        this.schedule = schedule;
        this.serviceCompetency = serviceCompetency;
        this.cycleSubspanGroup = cycleSubspanGroup;
        scheduleEvent = new ScheduleEvent(schedule, cycleSubspanGroup);
        scheduleEventAttendance = new ScheduleEventAttendance(scheduleEvent, serviceCompetency.getProviderRole().getParty());
        providerAvailabilityList.stream().map(WorkshopTimeUnit::new).forEach(workerSet::add);
    }

    public Schedule getSchedule() {
        return schedule;
    }




    public CycleSubspanGroup getCycleSubspanGroup() {
        return cycleSubspanGroup;
    }

    @Override
    public Set<Worker<WorkshopSeriesBuilder, WorkshopTime>> getWorkers() {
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
    public TaskCost calculateMaxWorkerCost(TaskRequest<WorkshopSeriesBuilder, WorkshopTime> taskRequest) {
        return new TaskCost(this.scheduleEvent.getEventEnd().toEpochSecond(ZoneOffset.ofHours(0)));
    }

    @Override
    public TaskCost calculateMinWorkerCost(TaskRequest<WorkshopSeriesBuilder, WorkshopTime> taskRequest) {
        return new TaskCost(this.scheduleEvent.getEventEnd().toEpochSecond(ZoneOffset.ofHours(0)));
    }

    @Override
    public TaskCost calculateTotalCost(TaskRequest<WorkshopSeriesBuilder, WorkshopTime> taskRequest) {
        TaskCost taskCost = new TaskCost(this.scheduleEvent.getEventEnd().toEpochSecond(ZoneOffset.ofHours(0)));
        taskCost.modifyProduct(1 / (getServiceCompetency().getCompetencyRating()));
        return taskCost;
    }

    @Override
    public WorkshopTime unboxWorkerGrouping(TaskRequest<WorkshopSeriesBuilder, WorkshopTime> taskRequest) {
        return this;
    }

    public ServiceCompetency getServiceCompetency() {
        return serviceCompetency;
    }

    public ScheduleEvent getScheduleEvent() {
        return scheduleEvent;
    }

    public ScheduleEventAttendance getScheduleEventAttendance() {
        return scheduleEventAttendance;
    }
}
