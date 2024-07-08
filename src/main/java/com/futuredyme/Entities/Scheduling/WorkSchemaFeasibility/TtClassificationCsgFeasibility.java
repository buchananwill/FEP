package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility;

import com.futuredyme.Entities.Scheduling.Series.Schema.IntegerScalarProduct;
import jakarta.persistence.*;

@Entity
@Table(name = "tt_classification_csg_feasibility", uniqueConstraints = {
        @UniqueConstraint(name = "uc_tt_classification_csg_feasibility", columnNames = {"task_type_classification_feasibility_id", "size"})
})
public class TtClassificationCsgFeasibility {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "task_type_classification_feasibility_id", nullable = false)
    private TaskTypeClassificationFeasibility taskTypeClassificationFeasibility;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "dimensionX", column = @Column(name = "count")),
            @AttributeOverride(name = "dimensionY", column = @Column(name = "size"))
    })
    private IntegerScalarProduct cycleSubspanGroupResidual;

    public IntegerScalarProduct getCycleSubspanGroupResidual() {
        return cycleSubspanGroupResidual;
    }

    public void setCycleSubspanGroupResidual(IntegerScalarProduct cycleSubspanGroupResidual) {
        this.cycleSubspanGroupResidual = cycleSubspanGroupResidual;
    }

    public TaskTypeClassificationFeasibility getTaskTypeClassificationFeasibility() {
        return taskTypeClassificationFeasibility;
    }

    public void setTaskTypeClassificationFeasibility(TaskTypeClassificationFeasibility taskTypeClassificationFeasibility) {
        this.taskTypeClassificationFeasibility = taskTypeClassificationFeasibility;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}