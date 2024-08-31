package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes;

import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

@Entity
//@Check(constraints = "((provider_role_type_id IS NOT NULL)::int + " +
//        "(asset_role_type_id IS NOT NULL)::int) " +
//        " = 1") TODO: I don't think this constraint is actually necessary? It actually seems perfectly valid if you need 1 AssetRoleType X and 1 ProviderRoleType Y that they can be stored on the same RequirementItem.
@Table(name = "resource_requirement_item", uniqueConstraints = {
        @UniqueConstraint(name = "uc_resource_requirement_item_provider", columnNames = {"work_task_type_resource_requirement_id", "provider_role_type_id"}),
        @UniqueConstraint(name = "uc_resource_requirement_item_asset", columnNames = {"work_task_type_resource_requirement_id", "asset_role_type_id"})
})
@Audited
public class ResourceRequirementItem implements SelfSerializing<ResourceRequirementItem, ResourceRequirementItemDto, Long> {
    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_type_resource_requirement_id", nullable = false)
    private WorkTaskTypeResourceRequirement workTaskTypeResourceRequirement;

    @ManyToOne
    @JoinColumn(name = "provider_role_type_id")
    private ProviderRoleType providerRoleType;

    @ManyToOne
    @JoinColumn(name = "asset_role_type_id")
    private AssetRoleType assetRoleType;
    @Column(name = "number_required", nullable = false)
    private Integer numberRequired = 1;
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    public ResourceRequirementItem(WorkTaskTypeResourceRequirement workTaskTypeResourceRequirement, AssetRoleType assetRoleType) {
        this.workTaskTypeResourceRequirement = workTaskTypeResourceRequirement;
        this.assetRoleType = assetRoleType;
    }

    public ResourceRequirementItem(WorkTaskTypeResourceRequirement workTaskTypeResourceRequirement, ProviderRoleType providerRoleType) {
        this.workTaskTypeResourceRequirement = workTaskTypeResourceRequirement;
        this.providerRoleType = providerRoleType;
    }

    public ResourceRequirementItem(WorkTaskTypeResourceRequirement workTaskTypeResourceRequirement, ProviderRoleType providerRoleType, AssetRoleType assetRoleType) {
        this.workTaskTypeResourceRequirement = workTaskTypeResourceRequirement;
        this.providerRoleType = providerRoleType;
        this.assetRoleType = assetRoleType;
    }

    public ResourceRequirementItem(ProviderRoleType providerRoleType, AssetRoleType assetRoleType, Integer numberRequired) {
        this.providerRoleType = providerRoleType;
        this.assetRoleType = assetRoleType;
        this.numberRequired = numberRequired;
    }

    protected ResourceRequirementItem() {
    }

    public Integer getNumberRequired() {
        return numberRequired;
    }

    public void setNumberRequired(Integer numberRequired) {
        this.numberRequired = numberRequired;
    }

    public AssetRoleType getAssetRoleType() {
        return assetRoleType;
    }

    public void setAssetRoleType(AssetRoleType assetRoleType) {
        this.assetRoleType = assetRoleType;
    }

    public ProviderRoleType getProviderRoleType() {
        return providerRoleType;
    }

    public void setProviderRoleType(ProviderRoleType providerRoleType) {
        this.providerRoleType = providerRoleType;
    }

    public WorkTaskTypeResourceRequirement getWorkTaskTypeResourceRequirement() {
        return workTaskTypeResourceRequirement;
    }

    public void setWorkTaskTypeResourceRequirement(WorkTaskTypeResourceRequirement workTaskTypeResourceRequirement) {
        if (this.workTaskTypeResourceRequirement != null) {
            this.workTaskTypeResourceRequirement.getResourceRequirementItems().remove(this);
        }
        this.workTaskTypeResourceRequirement = workTaskTypeResourceRequirement;
        if (workTaskTypeResourceRequirement != null) {
            workTaskTypeResourceRequirement.getResourceRequirementItems().add(this);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public ResourceRequirementItemDto convertToDto() {
        return new ResourceRequirementItemDto(
                this.workTaskTypeResourceRequirement.getId(),
                this.providerRoleType.convertToDto(),
                this.assetRoleType.convertToDto(),
                this.numberRequired,
                this.getId()
        );
    }
}