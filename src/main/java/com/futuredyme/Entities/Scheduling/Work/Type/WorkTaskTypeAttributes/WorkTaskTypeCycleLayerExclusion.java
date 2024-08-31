package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleLayer;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "work_task_type_cycle_layer_exclusion", uniqueConstraints = {
        @UniqueConstraint(name = "uc_work_task_type_cycle_layer_exclusion", columnNames = {"work_task_type_id", "cycle_layer_id"})
})
@Audited
public class WorkTaskTypeCycleLayerExclusion {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_type_id", nullable = false)
    private WorkTaskType workTaskType;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cycle_layer_id", nullable = false)
    private CycleLayer cycleLayer;

    public CycleLayer getCycleLayer() {
        return cycleLayer;
    }

    public void setCycleLayer(CycleLayer cycleLayer) {
        this.cycleLayer = cycleLayer;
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