package com.futuredyme.Generic.Data.WorkScheduling;

import com.futuredyme.Generic.MetaData.Types.WorkProjectType;
import jakarta.persistence.*;

@Entity
@Table(name = "work_project")
public class WorkProject {
    @Id
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "work_project_type_id")
    private WorkProjectType workProjectType;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "work_project_parent_id")
    private WorkProject workProjectParent;

    public WorkProject getWorkProjectParent() {
        return workProjectParent;
    }

    public void setWorkProjectParent(WorkProject workProjectParent) {
        this.workProjectParent = workProjectParent;
    }

    public WorkProjectType getWorkProjectType() {
        return workProjectType;
    }

    public void setWorkProjectType(WorkProjectType workProjectType) {
        this.workProjectType = workProjectType;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}