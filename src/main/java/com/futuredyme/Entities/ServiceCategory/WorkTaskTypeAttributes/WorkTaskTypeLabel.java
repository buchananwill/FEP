package com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "work_task_type_label")
public class WorkTaskTypeLabel {
    @Id
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "label")
    private String label;

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}