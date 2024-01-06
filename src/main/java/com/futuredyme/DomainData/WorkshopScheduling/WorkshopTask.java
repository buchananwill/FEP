package com.futuredyme.DomainData.WorkshopScheduling;


import com.futuredyme.GenericData.PhysicalEntities.PhysicalAssets.Asset;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserRole;
import com.futuredyme.GenericData.Schema.ServiceProductSeriesSchema;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "workshop_task")
public class WorkshopTask {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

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

    public WorkshopTask() {
    }

    public WorkshopTask(LocalDateTime dueDate, ServiceProductSeriesSchema serviceProductSeriesSchema, Asset targetAsset, UserRole commissioningUser) {
        this.dueDate = dueDate;
        this.serviceProductSeriesSchema = serviceProductSeriesSchema;
        this.targetAsset = targetAsset;
        this.commissioningUser = commissioningUser;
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

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }
}
