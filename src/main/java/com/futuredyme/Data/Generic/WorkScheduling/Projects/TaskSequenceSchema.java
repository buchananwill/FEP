package com.futuredyme.Data.Generic.WorkScheduling.Projects;

import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "work_project_type")
@Audited
public class TaskSequenceSchema {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "name", length = 36, unique = true)
    private String name;

    @Column(name = "description")
    private String description;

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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @OneToMany(mappedBy = "taskSequenceSchema")
    @OrderBy("sequencePosition")
    private List<TaskSequenceSchemaItem> taskSequenceSchemaItems;

    public Collection<TaskSequenceSchemaItem> getTaskSequenceSchemaItems() {
        return taskSequenceSchemaItems;
    }

    public void setTaskSequenceSchemaItems(List<TaskSequenceSchemaItem> taskSequenceSchemaItems) {
        this.taskSequenceSchemaItems = taskSequenceSchemaItems;
    }
}