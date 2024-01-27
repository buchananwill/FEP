package com.futuredyme.GenericData.Processes;

import com.futuredyme.GenericData.PhysicalEntities.Resources.Resource;
import jakarta.persistence.*;

@Entity
@Table(name = "work_process_1")
public class WorkProcess {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne
    private WorkProcessType workProcessType;

    public WorkProcessType getWorkProcessType() {
        return workProcessType;
    }

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "resource_input_id", nullable = false)
    private Resource resourceInput;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "resource_output_id", nullable = false)
    private Resource resourceOutput;

    public Resource getResourceOutput() {
        return resourceOutput;
    }

    public void setResourceOutput(Resource resourceOutput) {
        this.resourceOutput = resourceOutput;
    }

    public Resource getResourceInput() {
        return resourceInput;
    }

    public void setResourceInput(Resource resourceInput) {
        this.resourceInput = resourceInput;
    }

    public void setWorkProcessType(WorkProcessType workProcessType) {
        this.workProcessType = workProcessType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}