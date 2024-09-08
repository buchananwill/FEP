package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes;

import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.Optional;

@Entity
//@Check(constraints = "((provider_role_type_id IS NOT NULL)::int + " +
//        "(asset_role_type_id IS NOT NULL)::int) " +
//        " = 1") TODO: I don't think this constraint is actually necessary? It actually seems perfectly valid if you need 1 AssetRoleType X and 1 ProviderRoleType Y that they can be stored on the same RequirementItem.
@Table(name = "resource_requirement_item", uniqueConstraints = {

})
@Audited
public class ResourceRequirementItem implements SelfSerializing<ResourceRequirementItem, ResourceRequirementItemDto, Long> {

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_type_id", nullable = false)
    private WorkTaskType workTaskType;

    @ManyToOne
    @JoinColumn(name = "provider_role_type_id")
    private ProviderRoleType providerRoleType;

    @ManyToOne
    @JoinColumn(name = "asset_role_type_id")
    private AssetRoleType assetRoleType;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    public WorkTaskType getWorkTaskType() {
        return workTaskType;
    }

    public void setWorkTaskType(WorkTaskType workTaskType) {
        this.workTaskType = workTaskType;
    }

    public ResourceRequirementItem(WorkTaskType workTaskType, ProviderRoleType providerRoleType, AssetRoleType assetRoleType) {
        this.workTaskType = workTaskType;
        this.providerRoleType = providerRoleType;
        this.assetRoleType = assetRoleType;
    }

    public ResourceRequirementItem(WorkTaskType workTaskType, AssetRoleType assetRoleType) {
        this.workTaskType = workTaskType;
        this.assetRoleType = assetRoleType;
    }

    public ResourceRequirementItem(WorkTaskType workTaskType, ProviderRoleType providerRoleType) {
        this.workTaskType = workTaskType;
        this.providerRoleType = providerRoleType;
    }

    protected ResourceRequirementItem() {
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


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public ResourceRequirementItemDto convertToDto() {
        return new ResourceRequirementItemDto(
                this.workTaskType.getId(),
                this.providerRoleType.convertToDto(),
                this.assetRoleType.convertToDto(),
                this.getId()
        );
    }

    public boolean matchAssetRoleType(AssetRoleType type) {
        return Optional.ofNullable(getAssetRoleType()).map(itemType -> itemType.equals(type)).orElse(type == null);
    }

    public boolean matchProviderRoleType(ProviderRoleType providerRoleType) {
        return Optional.ofNullable(getProviderRoleType()).map(type -> type.equals(providerRoleType)).orElse(providerRoleType == null);
    }


}