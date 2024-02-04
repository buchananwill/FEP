package com.futuredyme.Generic.Data.WorkScheduling;


import com.futuredyme.DomainData.WorkshopScheduling.Logical.ReasonInterface;
import com.futuredyme.Generic.Data.PhysicalAssets.Asset;
import com.futuredyme.Generic.Data.Roles.Role;
import com.futuredyme.Generic.Data.Roles.UserRole;
import com.futuredyme.Generic.Data.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import com.futuredyme.Generic.Data.Calendar.EventReason;
import com.futuredyme.Generic.MetaData.Enums.AbstractionLevel;
import com.futuredyme.Generic.MetaData.Types.WorkProjectType;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.time.LocalDateTime;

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
    @JoinColumn(name = "service_product_series_schema_id")
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private ServiceProductSeriesSchema serviceProductSeriesSchema;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "target_asset_id", nullable = false)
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

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "work_task_type_id")
    private WorkTaskType workTaskType;

    @Column(name = "duration_in_cycle_subspans", nullable = false)
    private Integer durationInCycleSubspans = 1;

    public WorkTask() {
    }

    public WorkTask(LocalDateTime dueDate, ServiceProductSeriesSchema serviceProductSeriesSchema, Asset targetAsset, UserRole creator, WorkTaskType workTaskType) {
        this.workTaskType = workTaskType;
        this.dueDate = dueDate;
        this.createdDate = LocalDateTime.now();
        this.serviceProductSeriesSchema = serviceProductSeriesSchema;
        this.targetAsset = targetAsset;
        this.creator = creator;
    }

    public Integer getDurationInCycleSubspans() {
        return durationInCycleSubspans;
    }

    public void setDurationInCycleSubspans(Integer durationInCycleSubspans) {
        this.durationInCycleSubspans = durationInCycleSubspans;
    }

    public AbstractionLevel getAbstractionLevel() {
        return abstractionLevel;
    }

    public void setAbstractionLevel(AbstractionLevel abstractionLevel) {
        WorkTaskType workProjectType = getWorkTaskType();
        if (abstractionLevel.equals(AbstractionLevel.DEFINITION)) {
            WorkTask workProjectDefinition = workProjectType.getWorkTaskDefinition();
            if (workProjectDefinition != null ) {
                String errorMessage = String.format("Work Project Type {%s} already has definition: {%s}. Set a lower abstraction level or create a new type.", workProjectType, workProjectDefinition);
                throw new IllegalArgumentException(errorMessage);
            } else {
                workProjectType.setWorkTaskDefinition(this);
            }
        }
        this.abstractionLevel = abstractionLevel;

    }

    public WorkTaskType getWorkTaskType() {
        return workTaskType;
    }

    public void setWorkTaskType(WorkTaskType workTaskType) {
        this.workTaskType = workTaskType;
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

    public ServiceProductSeriesSchema getServiceProductSeriesSchema() {
        return serviceProductSeriesSchema;
    }

    public void setServiceProductSeriesSchema(ServiceProductSeriesSchema serviceProductSeriesSchema) {
        this.serviceProductSeriesSchema = serviceProductSeriesSchema;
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
