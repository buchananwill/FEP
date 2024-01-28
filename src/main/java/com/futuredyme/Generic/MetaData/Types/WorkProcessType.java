package com.futuredyme.Generic.MetaData.Types;

import jakarta.persistence.*;

import java.util.Collection;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public class WorkProcessType {
    @Column(name = "summary", nullable = false, length = 36)
    private String summary;

    @Column(name = "description", unique = true)
    protected String description;
    @OneToMany(mappedBy = "workProcessType")
    protected Collection<RoleTypeFunction> roleTypeFunctions;
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "input_resource_type_id")
    private ResourceType inputResourceType;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "output_resource_type_id")
    private ResourceType outputResourceType;

    @Column(name = "duration_in_seconds", nullable = false)
    private Long durationInSeconds;

    public Long getDurationInSeconds() {
        return durationInSeconds;
    }

    public void setDurationInSeconds(Long durationInSeconds) {
        this.durationInSeconds = durationInSeconds;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getDescription() {
        return description;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ResourceType getInputResourceType() {
        return inputResourceType;
    }

    public void setInputResourceType(ResourceType inputResourceType) {
        this.inputResourceType = inputResourceType;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ResourceType getOutputResourceType() {
        return outputResourceType;
    }

    public void setOutputResourceType(ResourceType outputResourceType) {
        this.outputResourceType = outputResourceType;
    }

    public Collection<RoleTypeFunction> getRoleFunctions() {
        return roleTypeFunctions;
    }

    public void setRoleFunctions(Collection<RoleTypeFunction> roleTypeFunctions) {
        this.roleTypeFunctions = roleTypeFunctions;
    }
}
