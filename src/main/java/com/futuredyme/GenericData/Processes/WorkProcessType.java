package com.futuredyme.GenericData.Processes;

import com.futuredyme.GenericData.PhysicalEntities.Resources.ResourceType;
import com.futuredyme.GenericData.PhysicalEntities.Roles.RoleFunction;
import jakarta.persistence.*;

import java.util.Collection;

@Entity
@Table(name = "work_process")
public class WorkProcessType {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "input_resource_type_id")
    private ResourceType inputResourceType;
    @Column(name = "description", unique = true)
    private String description;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "output_resource_type_id")
    private ResourceType expectedOutputResourceType;

    public ResourceType getInputResourceType() {
        return inputResourceType;
    }

    public void setInputResourceType(ResourceType inputResourceType) {
        this.inputResourceType = inputResourceType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ResourceType getExpectedOutputResourceType() {
        return expectedOutputResourceType;
    }

    public void setExpectedOutputResourceType(ResourceType expectedOutputResourceType) {
        this.expectedOutputResourceType = expectedOutputResourceType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @OneToMany(mappedBy = "workProcessType")
    private Collection<RoleFunction> roleFunctions;

    public Collection<RoleFunction> getRoleFunctions() {
        return roleFunctions;
    }

    public void setRoleFunctions(Collection<RoleFunction> roleFunctions) {
        this.roleFunctions = roleFunctions;
    }
}