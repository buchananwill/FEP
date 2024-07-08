package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "work_schema_node_cycle_feasibility")
public class NodeCycleFeasibility {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_schema_node_id", nullable = false)
    private WorkSchemaNode workSchemaNode;

    @ManyToOne(optional = false)
    @JoinColumn(name = "feasibility_report_id", nullable = false)
    private FeasibilityReport feasibilityReport;

    @Column(name = "cycle_subspan_residual", nullable = false)
    private Integer cycleSubspanResidual;

    @OneToMany(mappedBy = "nodeCycleFeasibility", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<NodeCycleSubspanGroupFeasibility> workSchemaNodeCycleSubspanGroupFeasibilities = new ArrayList<>();

    public FeasibilityReport getFeasibilityReport() {
        return feasibilityReport;
    }

    public void setFeasibilityReport(FeasibilityReport feasibilityReport) {
        this.feasibilityReport = feasibilityReport;
    }

    public List<NodeCycleSubspanGroupFeasibility> getWorkSchemaNodeCycleSubspanGroupFeasibilities() {
        return workSchemaNodeCycleSubspanGroupFeasibilities;
    }

    public void setWorkSchemaNodeCycleSubspanGroupFeasibilities(List<NodeCycleSubspanGroupFeasibility> workSchemaNodeCycleSubspanGroupFeasibilities) {
        this.workSchemaNodeCycleSubspanGroupFeasibilities = workSchemaNodeCycleSubspanGroupFeasibilities;
    }

    public Integer getCycleSubspanResidual() {
        return cycleSubspanResidual;
    }

    public void setCycleSubspanResidual(Integer cycleSubspanResidual) {
        this.cycleSubspanResidual = cycleSubspanResidual;
    }

    public WorkSchemaNode getWorkSchemaNode() {
        return workSchemaNode;
    }

    public void setWorkSchemaNode(WorkSchemaNode workSchemaNode) {
        this.workSchemaNode = workSchemaNode;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}