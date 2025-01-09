package com.futuredyme.Entities.Scheduling.Work.Projects;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "task_sequence_schema_item")
@Audited
public class TaskSequenceSchemaItem {
    @Setter
    @Getter
    @Id
    @Column(name = "id", nullable = false)
    private Long id;

    @Setter
    @Getter
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "work_task_type_id")
    private WorkType workType;

    @Setter
    @Getter
    @Column(name = "sequence_position", nullable = false)
    private Integer sequencePosition;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "task_sequence_schema_id", nullable = false)
    private TaskSequenceSchema taskSequenceSchema;

    public TaskSequenceSchema getWorkProjectSchema() {
        return taskSequenceSchema;
    }

    public void setWorkProjectSchema(TaskSequenceSchema taskSequenceSchema) {
        this.taskSequenceSchema = taskSequenceSchema;
    }

}