package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "node_cycle_feasibility", uniqueConstraints = {
        @UniqueConstraint(name = "uc_node_cycle_feasibility", columnNames = {"work_schema_node_id", "feasibility_report_id"})
})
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

    @Column(name = "cycle_subspan_requirement", nullable = false)
    private Integer cycleSubspansRequirement;

    @OneToMany(mappedBy = "nodeCycleFeasibility", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<NodeCycleSubspanGroupRequirement> workSchemaNodeCycleSubspanGroupFeasibilities = new ArrayList<>();

    protected NodeCycleFeasibility() {
    }

    public NodeCycleFeasibility(WorkSchemaNode workSchemaNode, FeasibilityReport feasibilityReport) {
        this.workSchemaNode = workSchemaNode;
        this.feasibilityReport = feasibilityReport;
        feasibilityReport.getNodeCycleFeasibilities().add(this);
    }

    public Integer getCycleSubspanResidual() {
        return feasibilityReport.getCycleSubspanCountSnapshot() - cycleSubspansRequirement;
    }

    public FeasibilityReport getFeasibilityReport() {
        return feasibilityReport;
    }

    public void setFeasibilityReport(FeasibilityReport feasibilityReport) {
        this.feasibilityReport = feasibilityReport;
    }

    public List<NodeCycleSubspanGroupRequirement> getNodeCycleSubspanGroupFeasibilities() {
        return workSchemaNodeCycleSubspanGroupFeasibilities;
    }

    public void setWorkSchemaNodeCycleSubspanGroupFeasibilities(List<NodeCycleSubspanGroupRequirement> workSchemaNodeCycleSubspanGroupFeasibilities) {
        this.workSchemaNodeCycleSubspanGroupFeasibilities = workSchemaNodeCycleSubspanGroupFeasibilities;
    }

    public Integer getCycleSubspansRequirement() {
        return cycleSubspansRequirement;
    }

    public void setCycleSubspansRequirement(Integer cycleSubspansRequirement) {
        this.cycleSubspansRequirement = cycleSubspansRequirement;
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