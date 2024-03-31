package com.futuredyme.Data.Generic.Scheduling.Work.Projects;

import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "task_sequence_schema_item")
@Audited
public class TaskSequenceSchemaItem {
    @Id
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "work_task_type_id")
    private WorkTaskType workTaskType;

    @Column(name = "sequence_position", nullable = false)
    private Integer sequencePosition;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "task_sequence_schema_id", nullable = false)
    private TaskSequenceSchema taskSequenceSchema;

    public Integer getSequencePosition() {
        return sequencePosition;
    }

    public void setSequencePosition(Integer sequencePosition) {
        this.sequencePosition = sequencePosition;
    }

    public TaskSequenceSchema getWorkProjectSchema() {
        return taskSequenceSchema;
    }

    public void setWorkProjectSchema(TaskSequenceSchema taskSequenceSchema) {
        this.taskSequenceSchema = taskSequenceSchema;
    }

    public WorkTaskType getWorkTaskType() {
        return workTaskType;
    }

    public void setWorkTaskType(WorkTaskType workTaskType) {
        this.workTaskType = workTaskType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}