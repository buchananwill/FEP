package com.futuredyme.Generic.Data.WorkScheduling;


import com.futuredyme.DomainData.WorkshopScheduling.Logical.ReasonInterface;
import com.futuredyme.Generic.Data.PhysicalAssets.Asset;
import com.futuredyme.Generic.Data.Roles.UserRole;
import com.futuredyme.Generic.Data.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import com.futuredyme.Generic.Data.Calendar.EventReason;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.time.LocalDateTime;

@Entity
@Table(name = "work_task")
@DiscriminatorValue("T")
@Audited
public class WorkTask extends EventReason implements ReasonInterface<WorkTask> {



    @Column(name = "due_date", nullable = false)
    private LocalDateTime dueDate;
    @ManyToOne
    @JoinColumn(name = "service_product_series_schema_id")
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private ServiceProductSeriesSchema serviceProductSeriesSchema;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "target_asset_id", nullable = false)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private Asset targetAsset;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "commissioning_user_id", nullable = false)

    private UserRole commissioningUser;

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

    @ManyToOne
    @JoinColumn(name = "work_project_id")
    private WorkProject workProject;

    public WorkProject getWorkProject() {
        return workProject;
    }

    public void setWorkProject(WorkProject workProject) {
        this.workProject = workProject;
    }

    public WorkTask() {
    }


    @Override
    public Float getNormalisedOutcomeMeasure() {
        return completedDate != null ? 1F : 0F;
    }

    public WorkTask(LocalDateTime dueDate, ServiceProductSeriesSchema serviceProductSeriesSchema, Asset targetAsset, UserRole commissioningUser) {
        this.dueDate = dueDate;
        this.createdDate = LocalDateTime.now();
        this.serviceProductSeriesSchema = serviceProductSeriesSchema;
        this.targetAsset = targetAsset;
        this.commissioningUser = commissioningUser;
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

    public UserRole getCommissioningUser() {
        return commissioningUser;
    }

    public void setCommissioningUser(UserRole commissioningUser) {
        this.commissioningUser = commissioningUser;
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
