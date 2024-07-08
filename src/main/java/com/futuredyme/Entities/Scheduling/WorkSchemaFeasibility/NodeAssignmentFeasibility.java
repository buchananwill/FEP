package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "work_schema_node_assignment_feasibility")
public class NodeAssignmentFeasibility {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "cycle_subspan_residual", nullable = false)
    private Integer cycleSubspanResidual;

    @ManyToOne(optional = false)
    @JoinColumn(name = "feasibility_report_id", nullable = false)
    private FeasibilityReport feasibilityReport;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_schema_node_assignment_id", nullable = false)
    private WorkSchemaNodeAssignment workSchemaNodeAssignment;

    @OneToMany(mappedBy = "nodeAssignmentFeasibility", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<NodeAssignmentCycleSubspanGroupFeasibility> assignmentCycleSubspanGroupFeasibilities = new ArrayList<>();

    public FeasibilityReport getFeasibilityReport() {
        return feasibilityReport;
    }

    public void setFeasibilityReport(FeasibilityReport feasibilityReport) {
        this.feasibilityReport = feasibilityReport;
    }

    public List<NodeAssignmentCycleSubspanGroupFeasibility> getAssignmentCycleSubspanGroupFeasibilities() {
        return assignmentCycleSubspanGroupFeasibilities;
    }

    public void setAssignmentCycleSubspanGroupFeasibilities(List<NodeAssignmentCycleSubspanGroupFeasibility> assignmentCycleSubspanGroupFeasibilities) {
        this.assignmentCycleSubspanGroupFeasibilities = assignmentCycleSubspanGroupFeasibilities;
    }

    public Integer getCycleSubspanResidual() {
        return cycleSubspanResidual;
    }

    public void setCycleSubspanResidual(Integer cycleSubspanResidual) {
        this.cycleSubspanResidual = cycleSubspanResidual;
    }

    public WorkSchemaNodeAssignment getWorkSchemaNodeAssignment() {
        return workSchemaNodeAssignment;
    }

    public void setWorkSchemaNodeAssignment(WorkSchemaNodeAssignment workSchemaNodeAssignment) {
        this.workSchemaNodeAssignment = workSchemaNodeAssignment;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}