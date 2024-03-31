package com.futuredyme.Data.Generic.Scheduling.Work.Projects;

import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTask;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.ArrayList;
import java.util.Collection;

@Entity
@Table(name = "work_project")
@Audited
public class WorkProject {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "name")
    private String name;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "notes")
    private String notes;

    @OneToMany(mappedBy = "workProject")
    private Collection<WorkTask> workTasks = new ArrayList<>();

    protected WorkProject() {
    }

    public WorkProject(String name) {
        this.name = name;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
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

    public Collection<WorkTask> getWorkTasks() {
        return workTasks;
    }

    public void setWorkTasks(Collection<WorkTask> workTasks) {
        this.workTasks = workTasks;
    }
}