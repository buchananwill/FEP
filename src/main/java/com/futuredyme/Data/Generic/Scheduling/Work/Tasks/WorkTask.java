package com.futuredyme.Data.Generic.Scheduling.Work.Tasks;


import com.futuredyme.Data.Domain.WorkshopScheduling.ReasonInterface;
import com.futuredyme.Data.Generic.Calendar.EventReason;
import com.futuredyme.Data.Generic.MetaData.Enums.AbstractionLevel;
import com.futuredyme.Data.Generic.Physical.Asset.Asset;
import com.futuredyme.Data.Generic.Roles.Party.Role;
import com.futuredyme.Data.Generic.Roles.Party.UserRole;
import com.futuredyme.Data.Generic.Scheduling.Work.Projects.WorkProject;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "work_task")
@DiscriminatorValue("T")
@Audited
public class WorkTask extends EventReason implements ReasonInterface<WorkTask> {
    @Enumerated
    @Column(name = "abstraction_level", nullable = false)
    private AbstractionLevel abstractionLevel = AbstractionLevel.INSTANCE;
    @Column(name = "due_date", nullable = false)
    private LocalDateTime dueDate;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "work_task_type_id")
    private WorkTaskType workTaskType;


    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "target_asset_id")
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private Asset targetAsset;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "commissioning_user_id", nullable = false)
    private Role creator;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @Column(name = "completed_date")
    private LocalDateTime completedDate;

    @Column(name = "customer_order_number")
    private Long customerOrderNumber;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "notes")
    private String notes;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "work_project_id")
    private WorkProject workProject;

    @OneToMany(mappedBy = "workTask", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkTaskUtilization> workTaskUtilizations = new LinkedHashSet<>();

    public Set<WorkTaskUtilization> getWorkTaskUtilizations() {
        return workTaskUtilizations;
    }

    public void setWorkTaskUtilizations(Set<WorkTaskUtilization> workTaskUtilizations) {
        this.workTaskUtilizations = workTaskUtilizations;
    }


    public WorkTask() {
    }

    public WorkTask(LocalDateTime dueDate, WorkTaskType workTaskType, Asset targetAsset, UserRole creator) {
        this.workTaskType = workTaskType;
        this.dueDate = dueDate;
        this.createdDate = LocalDateTime.now();
        this.targetAsset = targetAsset;
        this.creator = creator;
    }

    public WorkTaskType getWorkTaskType() {
        return workTaskType;
    }

    public void setServiceProductType(WorkTaskType workTaskType) {
        this.workTaskType = workTaskType;
    }

    public AbstractionLevel getAbstractionLevel() {
        return abstractionLevel;
    }

    public void setAbstractionLevel(AbstractionLevel abstractionLevel) {

        this.abstractionLevel = abstractionLevel;

    }



    public WorkProject getWorkProject() {
        return workProject;
    }

    public void setWorkProject(WorkProject workProject) {
        this.workProject = workProject;
    }

    @Override
    public Float getNormalisedOutcomeMeasure() {
        return completedDate != null ? 1F : 0F;
    }

    public Long getCustomerOrderNumber() {
        return customerOrderNumber;
    }

    public void setCustomerOrderNumber(Long customerOrderNumber) {
        this.customerOrderNumber = customerOrderNumber;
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

    public Asset getTargetAsset() {
        return targetAsset;
    }

    public void setTargetAsset(Asset targetAsset) {
        this.targetAsset = targetAsset;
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
}
