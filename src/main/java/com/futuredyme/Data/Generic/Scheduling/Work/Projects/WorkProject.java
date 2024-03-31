package com.futuredyme.Data.Generic.Scheduling.Work.Projects;

import com.futuredyme.Data.Generic.MetaData.Enums.AbstractionLevel;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTask;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.Collection;

@Entity
@Table(name = "work_project")
@Audited
public class WorkProject {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "name", length = 36)
    private String name;

    @Column(name = "description")
    private String description;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "work_project_type_id", nullable = false)
    private TaskSequenceSchema taskSequenceSchema;

    @OneToMany(mappedBy = "workProject")
    private Collection<WorkTask> workTasks;

    protected WorkProject() {
    }

    public WorkProject(TaskSequenceSchema taskSequenceSchema, WorkProject workProjectParent) {
        this.taskSequenceSchema = taskSequenceSchema;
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

    public TaskSequenceSchema getWorkProjectType() {
        return taskSequenceSchema;
    }

    public void setWorkProjectType(TaskSequenceSchema taskSequenceSchema) {
        this.taskSequenceSchema = taskSequenceSchema;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Collection<WorkTask> getWorkTasks() {
        return workTasks;
    }

    public void setWorkTasks(Collection<WorkTask> workTasks) {
        this.workTasks = workTasks;
    }
}