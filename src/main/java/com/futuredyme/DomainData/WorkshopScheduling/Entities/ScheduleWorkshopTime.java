package com.futuredyme.DomainData.WorkshopScheduling.Entities;

import com.futuredyme.GenericData.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.ServiceScheduling.Schedule;
import com.futuredyme.GenericData.ServiceScheduling.ScheduleEvent;
import jakarta.persistence.*;

@Entity
@Table(name = "schedule_workshop_time")
public class ScheduleWorkshopTime extends ScheduleEvent {
    @ManyToOne(optional = false, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "workshop_task_id")
    private WorkshopTask workshopTask;

    public WorkshopTask getWorkshopTask() {
        return workshopTask;
    }

    public void setWorkshopTask(WorkshopTask workshopTask) {
        this.setEventReason(workshopTask);
        this.workshopTask = workshopTask;
    }




    public ScheduleWorkshopTime() {
        super();
    }

    public ScheduleWorkshopTime(Schedule schedule, CycleSubspanGroup cycleSubspanGroup) {
        super(schedule, cycleSubspanGroup);
    }
}
