package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes;

import jakarta.persistence.*;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "work_task_type_name")
@Audited
public class WorkTaskTypeName {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue
    private Long id;

    @Column(name = "name")
    private String name;

    public WorkTaskTypeName() {
    }

    public WorkTaskTypeName(String name) {
        this.name = name;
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

}