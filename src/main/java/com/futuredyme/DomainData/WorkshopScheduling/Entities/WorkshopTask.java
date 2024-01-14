package com.futuredyme.DomainData.WorkshopScheduling.Entities;


import com.futuredyme.DomainData.WorkshopScheduling.Logical.ReasonInterface;
import com.futuredyme.GenericData.PhysicalEntities.PhysicalAssets.Asset;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserRole;
import com.futuredyme.GenericData.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.Calendar.EventReason;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "workshop_task")
@DiscriminatorValue("T")
public class WorkshopTask extends EventReason implements ReasonInterface<WorkshopTask> {

    @OneToMany(mappedBy = "workshopTask", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ScheduleWorkshopTime> scheduleWorkshopTimes = new LinkedHashSet<>();
    @Column(name = "due_date", nullable = false)
    private LocalDateTime dueDate;
    @ManyToOne
    @JoinColumn(name = "service_product_series_schema_id")
    private ServiceProductSeriesSchema serviceProductSeriesSchema;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "target_asset_id", nullable = false)
    private Asset targetAsset;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "commissioning_user_id", nullable = false)
    private UserRole commissioningUser;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @Column(name = "completed_date")
    private LocalDateTime completedDate;

    @Column(name = "purchase_order_number")
    private Long purchaseOrderNumber;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "notes")
    private String notes;

    public WorkshopTask() {
    }

    public WorkshopTask(LocalDateTime dueDate, ServiceProductSeriesSchema serviceProductSeriesSchema, Asset targetAsset, UserRole commissioningUser) {
        this.dueDate = dueDate;
        this.createdDate = LocalDateTime.now();
        this.serviceProductSeriesSchema = serviceProductSeriesSchema;
        this.targetAsset = targetAsset;
        this.commissioningUser = commissioningUser;
    }

    public Long getPurchaseOrderNumber() {
        return purchaseOrderNumber;
    }

    public void setPurchaseOrderNumber(Long purchaseOrderNumber) {
        this.purchaseOrderNumber = purchaseOrderNumber;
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
    public WorkshopTask getReason() {
        return this;
    }

    public Set<ScheduleWorkshopTime> getScheduleWorkshopTimes() {
        return scheduleWorkshopTimes;
    }

    public void setScheduleWorkshopTimes(Set<ScheduleWorkshopTime> scheduleWorkshopTimes) {
        this.scheduleWorkshopTimes = scheduleWorkshopTimes;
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
