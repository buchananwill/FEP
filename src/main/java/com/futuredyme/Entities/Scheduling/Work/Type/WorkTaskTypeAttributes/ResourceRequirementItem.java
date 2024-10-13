package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes;

import com.futuredyme.Dto.ResourceRequirementItemDto;
import com.futuredyme.Dto.mapping.ResourceRequirementItemMapper;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.Config.MapperProvider;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.util.Optional;

@Getter
@Entity
@Table(name = "resource_requirement_item")
@Audited
public class ResourceRequirementItem implements SelfSerializing<ResourceRequirementItem, ResourceRequirementItemDto, Long> {

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_type_id", nullable = false)
    private WorkTaskType workTaskType;

    @Setter
    @ManyToOne
    @JoinColumn(name = "provider_role_type_id")
    private ProviderRoleType providerRoleType;

    @Setter
    @ManyToOne
    @JoinColumn(name = "asset_role_type_id")
    private AssetRoleType assetRoleType;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    /**
     *  For Hibernate
     * */
    protected void setWorkTaskType(WorkTaskType workTaskType) {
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

    /**
     *  For Hibernate
     * */
    protected void setId(Long id) {
        this.id = id;
    }

    @Override
    public ResourceRequirementItemDto convertToDto() {
        return MapperProvider.getMapper(ResourceRequirementItemMapper.class).toDto(this);
    }

    public boolean matchAssetRoleType(AssetRoleType type) {
        return Optional.ofNullable(getAssetRoleType()).map(itemType -> itemType.equals(type)).orElse(type == null);
    }

    public boolean matchProviderRoleType(ProviderRoleType providerRoleType) {
        return Optional.ofNullable(getProviderRoleType()).map(type -> type.equals(providerRoleType)).orElse(providerRoleType == null);
    }


}