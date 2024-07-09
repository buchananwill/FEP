package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification;

import com.futuredyme.Dto.DataSummaries.Feasibility.TaskTypeClassificationItemDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import jakarta.persistence.*;

@Entity
@Table(name = "task_type_classification_item", uniqueConstraints = {
        @UniqueConstraint(name = "uc_task_type_classification_item", columnNames = {"task_type_classification_id", "work_task_type_id"})
})
public class TaskTypeClassificationItem {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "task_type_classification_id", nullable = false)
    private TaskTypeClassification taskTypeClassification;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_type_id", nullable = false)
    private WorkTaskType workTaskType;

    public TaskTypeClassificationItem(TaskTypeClassification taskTypeClassification, WorkTaskType workTaskType) {
        this.taskTypeClassification = taskTypeClassification;
        this.workTaskType = workTaskType;
        taskTypeClassification.getTaskTypeClassificationItems().add(this);
    }

    protected TaskTypeClassificationItem() {
    }

    public TaskTypeClassification getTaskTypeClassification() {
        return taskTypeClassification;
    }

    public void setTaskTypeClassification(TaskTypeClassification taskTypeClassification) {
        this.taskTypeClassification = taskTypeClassification;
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

    public TaskTypeClassificationItemDto convertToDto() {
        return new TaskTypeClassificationItemDto(
                getId(),
                getTaskTypeClassification().getId(),
                getWorkTaskType().getId()
        );
    }

}