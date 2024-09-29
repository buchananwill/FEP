package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes;

import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.ui.Color;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "work_task_type_name")
@Audited
public class WorkTaskTypeName implements SelfSerializing<WorkTaskTypeName, WorkTaskTypeNameDto, Long> {
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue
    private Long id;

    @Column(name = "name")
    private String name;

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "color_id")
    private Color color;

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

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

    @Override
    public WorkTaskTypeNameDto convertToDto() {
        return WorkTaskTypeNameDto.extract(this);
    }
}