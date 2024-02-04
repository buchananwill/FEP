package com.futuredyme.Generic.MetaData.Types;

import com.futuredyme.Generic.Data.WorkScheduling.WorkProject;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "work_project_type")
@Audited
public class WorkProjectType {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "name", length = 36, unique = true)
    private String name;

    @Column(name = "description")
    private String description;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "work_project_definition_id", unique = true)
    private WorkProject workProjectDefinition;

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

    public WorkProject getWorkProjectDefinition() {
        return workProjectDefinition;
    }

    public void setWorkProjectDefinition(WorkProject workProjectDefinition) {
        this.workProjectDefinition = workProjectDefinition;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}