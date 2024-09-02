package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.*;

/**
 * We need a constraint or application check that no two entities have the exact same set of ResourceRequirementItem references.
 * I.e. for a given list of ProviderRoleTypes and AssetRoleTypes, there is a unique requirement representing that.
 * This allows us to guarantee that any WorkTaskType classification only references as a single Requirement.
 * Any WorkTaskType that were to reference a different Requirement would be guaranteed to have a different Item:PartySet map.
 * */
@Entity
@Table(name = "work_task_type_resource_requirement")
@Audited
public class WorkTaskTypeResourceRequirement implements LongIdentifiable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToMany(mappedBy = "workTaskTypeResourceRequirement", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<ResourceRequirementItem> resourceRequirementItems = new ArrayList<>();

    @OneToMany(mappedBy = "workTaskTypeResourceRequirement", orphanRemoval = true)
    private List<WorkTaskType> workTaskTypes = new ArrayList<>();

    public List<WorkTaskType> getWorkTaskTypes() {
        return workTaskTypes;
    }

    public void setWorkTaskTypes(List<WorkTaskType> workTaskTypes) {
        this.workTaskTypes = workTaskTypes;
    }

    public List<ResourceRequirementItem> getResourceRequirementItems() {
        return resourceRequirementItems;
    }

    public void setResourceRequirementItems(List<ResourceRequirementItem> resourceRequirementItems) {
        this.resourceRequirementItems = resourceRequirementItems;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public boolean matchSuitability(ProviderRoleTypeWorkTaskTypeSuitability providerRoleTypeWorkTaskTypeSuitability) {
        Set<ProviderRoleType> providerRoleTypes = new HashSet<>(getProviderRoleTypes());
        if (!providerRoleTypes.contains(providerRoleTypeWorkTaskTypeSuitability.getProviderRoleType())) return false;
        Set<WorkTaskType> workTaskTypeHashSet = new HashSet<>(getWorkTaskTypes());
        return workTaskTypeHashSet.contains(providerRoleTypeWorkTaskTypeSuitability.getWorkTaskType());
    }
    public ResourceRequirementItem mapSuitabilityToItem(ProviderRoleTypeWorkTaskTypeSuitability providerRoleTypeWorkTaskTypeSuitability) {
        Set<ProviderRoleType> providerRoleTypes = new HashSet<>(getProviderRoleTypes());
        if (!providerRoleTypes.contains(providerRoleTypeWorkTaskTypeSuitability.getProviderRoleType())) return null;
        if (!matchSuitability(providerRoleTypeWorkTaskTypeSuitability)) return null;
        for (ResourceRequirementItem resourceRequirementItem : getResourceRequirementItems()) {
            if (resourceRequirementItem.getProviderRoleType().equals(providerRoleTypeWorkTaskTypeSuitability.getProviderRoleType())) return resourceRequirementItem;
        }
        return null;
    }

    public List<ProviderRoleType> getProviderRoleTypes() {
        return getResourceRequirementItems().stream()
                .map(ResourceRequirementItem::getProviderRoleType)
                .filter(Objects::nonNull).toList();
    }

    public List<AssetRoleType> getAssetRoleTypes() {
        return getResourceRequirementItems().stream()
                .map(ResourceRequirementItem::getAssetRoleType)
                .filter(Objects::nonNull).toList();
    }

    public boolean matchProviderRoleType(ProviderRoleType providerRoleType) {
        return getResourceRequirementItems().stream().anyMatch(resourceRequirementItem -> resourceRequirementItem.getProviderRoleType().equals(providerRoleType));
    }

    public ResourceRequirementItem mapProviderRoleType(ProviderRoleType providerRoleType) {
        return getResourceRequirementItems().stream().filter(rri -> rri.getProviderRoleType().equals(providerRoleType)).findFirst().orElse(null);
    }

    public ResourceRequirementItem mapAssetRoleType(AssetRoleType assetRoleType) {
        return getResourceRequirementItems().stream().filter(rri -> rri.getAssetRoleType().equals(assetRoleType)).findFirst().orElse(null);

    }

    public boolean matchAssetRoleType(AssetRoleType type) {
         return getResourceRequirementItems().stream().anyMatch(resourceRequirementItem -> Optional.ofNullable(resourceRequirementItem.getAssetRoleType()).map(itemType -> itemType.equals(type)).orElse(type == null));
    }
}