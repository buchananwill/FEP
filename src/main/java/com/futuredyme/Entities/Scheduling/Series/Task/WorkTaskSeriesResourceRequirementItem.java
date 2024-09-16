package com.futuredyme.Entities.Scheduling.Series.Task;

import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "work_task_series_resource_requirement_item", uniqueConstraints = {
        @UniqueConstraint(name = "uc_work_task_series_resource_requirement_item_provider", columnNames = {"work_task_series_id", "provider_role_fulfillment_id"}),
        @UniqueConstraint(name = "uc_work_task_series_resource_requirement_item_asset", columnNames = {"work_task_series_id", "asset_role_fulfillment_id"})
})
@Audited
public class WorkTaskSeriesResourceRequirementItem {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_series_id", nullable = false)
    private WorkTaskSeries workTaskSeries;

    @ManyToOne
    @JoinColumn(name = "asset_role_type_id")
    private AssetRoleType assetRoleType;

    @ManyToOne
    @JoinColumn(name = "provider_role_type_id")
    private ProviderRoleType providerRoleType;

    @ManyToOne
    @JoinColumn(name = "asset_role_fulfillment_id")
    private AssetRole assetRoleFulfillment;

    @ManyToOne
    @JoinColumn(name = "provider_role_fulfillment_id")
    private ProviderRole providerRoleFulfillment;

    @Nullable
    public AssetRole getAssetRoleFulfillment() {
        return assetRoleFulfillment;
    }

    public void setAssetRoleFulfillment(AssetRole assetRoleFulfillment) {
        this.assetRoleFulfillment = assetRoleFulfillment;
        assetRoleFulfillment.getWorkTaskSeriesResourceRequirementItems().add(this);
    }

    @Nullable
    public ProviderRole getProviderRoleFulfillment() {
        return providerRoleFulfillment;
    }

    public void setProviderRoleFulfillment(ProviderRole providerRoleFulfillment) {
        this.providerRoleFulfillment = providerRoleFulfillment;
        providerRoleFulfillment.getWorkTaskSeriesResourceRequirementItems().add(this);
    }

    public WorkTaskSeriesResourceRequirementItem() {
    }

    public WorkTaskSeriesResourceRequirementItem(WorkTaskSeries workTaskSeries, ResourceRequirementItem resourceRequirementItem) {
        setAssetRoleType(resourceRequirementItem.getAssetRoleType());
        setProviderRoleType(resourceRequirementItem.getProviderRoleType());
        setWorkTaskSeries(workTaskSeries);
    }

    @Nullable
    public AssetRoleType getAssetRoleType() {
        return assetRoleType;
    }

    public void setAssetRoleType(AssetRoleType assetRoleType) {
        this.assetRoleType = assetRoleType;
    }

    @Nullable
    public ProviderRoleType getProviderRoleType() {
        return providerRoleType;
    }

    public void setProviderRoleType(ProviderRoleType providerRoleType) {
        this.providerRoleType = providerRoleType;
    }

    public WorkTaskSeries getWorkTaskSeries() {
        return workTaskSeries;
    }

    public void setWorkTaskSeries(WorkTaskSeries workTaskSeries) {
        this.workTaskSeries = workTaskSeries;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Schedule getSchedule() {
        return getWorkTaskSeries().getSchedule();
    }
}