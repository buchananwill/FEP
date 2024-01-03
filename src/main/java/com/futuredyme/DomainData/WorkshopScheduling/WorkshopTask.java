package com.futuredyme.DomainData.WorkshopScheduling;


import com.futuredyme.GenericData.PhysicalEntities.PhysicalAssets.Asset;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.GenericData.Schema.ServiceProductSeriesSchema;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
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
    @JoinColumn(name = "commissioning_role_id", nullable = false)
    private UserPartyRole commissioningRole;

    public UserPartyRole getCommissioningRole() {
        return commissioningRole;
    }

    public void setCommissioningRole(UserPartyRole commissioningRole) {
        this.commissioningRole = commissioningRole;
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
