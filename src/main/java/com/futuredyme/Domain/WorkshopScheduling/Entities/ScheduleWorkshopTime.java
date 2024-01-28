package com.futuredyme.Domain.WorkshopScheduling.Entities;

import com.futuredyme.Generic.Timetables.Models.CycleSubspanGroup;
import com.futuredyme.Generic.Calendar.Schedule;
import com.futuredyme.Generic.Calendar.ScheduleEvent;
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
