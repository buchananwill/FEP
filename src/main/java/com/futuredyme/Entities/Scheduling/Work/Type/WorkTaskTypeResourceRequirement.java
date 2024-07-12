package com.futuredyme.Entities.Scheduling.Work.Type;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "work_task_type_resource_requirement")
public class WorkTaskTypeResourceRequirement {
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

}