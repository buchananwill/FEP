package com.futuredyme.Entities.Scheduling.Work.Tasks;


import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Calendar.Event;
import com.futuredyme.Entities.Calendar.EventReason;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Roles.Party.Role;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Scheduling.Work.Projects.WorkProject;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "work_task")
@DiscriminatorValue("T")
@Audited
public class WorkTask extends EventReason implements ReasonInterface<WorkTask>, EntityWithType<WorkTask, WorkTaskType, WorkTaskTypeDto> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    protected Long id;
    @Column(name = "due_date", nullable = false)
    private LocalDateTime dueDate;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "type_id")
    private WorkTaskType type;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "commissioning_user_id", nullable = false)
    private Role creator;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @Column(name = "completed_date")
    private LocalDateTime completedDate;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "notes")
    private String notes;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "work_project_id")
    private WorkProject workProject;

    @OneToMany(mappedBy = "workTask", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkTaskUtilization> workTaskUtilizations = new LinkedHashSet<>();
    @OneToMany(mappedBy = "eventReason", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Event> events = new LinkedHashSet<>();

    public Set<WorkTaskUtilization> getWorkTaskUtilizations() {
        return workTaskUtilizations;
    }

    public void setWorkTaskUtilizations(Set<WorkTaskUtilization> workTaskUtilizations) {
        this.workTaskUtilizations = workTaskUtilizations;
    }


    public WorkTask() {
    }

    public WorkTask(LocalDateTime dueDate, WorkTaskType type, UserRole creator) {
        this.type = type;
        this.dueDate = dueDate;
        this.createdDate = LocalDateTime.now();
        this.creator = creator;
    }

    public WorkTaskType getType() {
        return type;
    }

    @Override
    public void setType(WorkTaskType type) {
        this.type = type;
    }

    public void setServiceProductType(WorkTaskType workTaskType) {
        this.type = workTaskType;
    }


    public WorkProject getWorkProject() {
        return workProject;
    }

    public void setWorkProject(WorkProject workProject) {
        this.workProject = workProject;
    }

    public Float getNormalisedOutcomeMeasure() {
        return completedDate != null ? 1F : 0F;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCompletedDate() {
        return completedDate;
    }

    public void setCompletedDate(LocalDateTime completedDate) {
        this.completedDate = completedDate;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    @Override
    public WorkTask getReason() {
        return this;
    }

    public Role getCreator() {
        return creator;
    }

    public void setCreator(UserRole creator) {
        this.creator = creator;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    public Set<Event> getEvents() {
        return events;
    }

    public void setScheduleEvents(Set<Event> events) {
        this.events = events;
    }

    public Long getId() {
        return id;
    }
}
