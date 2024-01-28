package com.futuredyme.Generic.Processes;

import com.futuredyme.Generic.MetaData.Types.WorkProcessType;
import com.futuredyme.Generic.Data.Resources.Resource;
import jakarta.persistence.*;

@Entity
@Table(name = "work_process")
public class WorkProcess {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne
    private WorkProcessType transformerProcessType;

    public WorkProcessType getWorkProcessType() {
        return transformerProcessType;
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

    public void setWorkProcessType(WorkProcessType transformerProcessType) {
        this.transformerProcessType = transformerProcessType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}