package com.futuredyme.Entities.Scheduling.Work.Type;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.TaskTypeClassification;
import jakarta.persistence.*;

import java.util.*;

/**
 * We need a constraint or application check that no two entities have the exact same set of ResourceRequirementItem references.
 * I.e. for a given list of ProviderRoleTypes and AssetRoleTypes, there is a unique requirement representing that.
 * This allows us to guarantee that any WorkTaskType classification only references as a single Requirement.
 * Any WorkTaskType that were to reference a different Requirement would be guaranteed to have a different Item:PartySet map.
 * */
@Entity
@Table(name = "work_task_type_resource_requirement")
public class WorkTaskTypeResourceRequirement implements LongIdentifiable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToMany(mappedBy = "workTaskTypeResourceRequirement", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<ResourceRequirementItem> resourceRequirementItems = new ArrayList<>();

    @OneToMany(mappedBy = "workTaskTypeResourceRequirement", orphanRemoval = true)
    private List<WorkTaskType> workTaskTypes = new ArrayList<>();

    @OneToMany(mappedBy = "workTaskTypeResourceRequirement", orphanRemoval = true)
    private List<TaskTypeClassification> taskTypeClassifications = new ArrayList<>();

    public List<TaskTypeClassification> getTaskTypeClassifications() {
        return taskTypeClassifications;
    }

    public void setTaskTypeClassifications(List<TaskTypeClassification> taskTypeClassifications) {
        this.taskTypeClassifications = taskTypeClassifications;
    }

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
        return             getResourceRequirementItems().stream()
                .map(ResourceRequirementItem::getProviderRoleType)
                .filter(Objects::nonNull).toList();
    }

}