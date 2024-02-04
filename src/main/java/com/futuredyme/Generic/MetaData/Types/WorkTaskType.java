package com.futuredyme.Generic.MetaData.Types;

import com.futuredyme.Generic.Data.WorkScheduling.WorkTask;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "work_task_type")
@Audited
public class WorkTaskType {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "work_task_definition_id", unique = true)
    private WorkTask workTaskDefinition;

    @Column(name = "name", length = 36, unique = true, nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    public WorkTaskType() {
    }

    public WorkTaskType(String name) {
    this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public WorkTask getWorkTaskDefinition() {
        return workTaskDefinition;
    }

    public void setWorkTaskDefinition(WorkTask workTaskDefinition) {
        this.workTaskDefinition = workTaskDefinition;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}