package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "task_type_classification_feasibility")
public class TaskTypeClassificationFeasibility {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "feasibility_report_id", nullable = false)
    private FeasibilityReport feasibilityReport;

    @ManyToOne(optional = false)
    @JoinColumn(name = "task_type_classification_id", nullable = false)
    private TaskTypeClassification taskTypeClassification;

    @Column(name = "cycle_subspan_residual", nullable = false)
    private Integer cycleSubspanRequirement;

    @OneToMany(mappedBy = "taskTypeClassificationFeasibility", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<TtClassificationCsgFeasibility> ttClassificationCsgFeasibilities = new ArrayList<>();

    public List<TtClassificationCsgFeasibility> getTtClassificationCsgFeasibilities() {
        return ttClassificationCsgFeasibilities;
    }

    public void setTtClassificationCsgFeasibilities(List<TtClassificationCsgFeasibility> ttClassificationCsgFeasibilities) {
        this.ttClassificationCsgFeasibilities = ttClassificationCsgFeasibilities;
    }


    public Integer getCycleSubspanRequirement() {
        return cycleSubspanRequirement;
    }

    public void setCycleSubspanRequirement(Integer cycleSubspanRequirement) {
        this.cycleSubspanRequirement = cycleSubspanRequirement;
    }

    public TaskTypeClassification getTaskTypeClassification() {
        return taskTypeClassification;
    }

    public void setTaskTypeClassification(TaskTypeClassification taskTypeClassification) {
        this.taskTypeClassification = taskTypeClassification;
    }

    public FeasibilityReport getFeasibilityReport() {
        return feasibilityReport;
    }

    public void setFeasibilityReport(FeasibilityReport feasibilityReport) {
        this.feasibilityReport = feasibilityReport;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}