package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility;

import com.futuredyme.Dto.DataSummaries.Feasibility.WorkSchemaNodeFeasibilityDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "node_cycle_feasibility", uniqueConstraints = {
        @UniqueConstraint(name = "uc_node_cycle_feasibility", columnNames = {"work_schema_node_id", "feasibility_report_id"})
})

public class WorkSchemaNodeFeasibility {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "work_schema_node_id", nullable = false)
    private WorkSchemaNode workSchemaNode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private WorkSchemaNodeFeasibility parent;

    @ManyToOne(optional = false)
    @JoinColumn(name = "feasibility_report_id", nullable = false)
    private FeasibilityReport feasibilityReport;

    @Column(name = "cycle_subspan_requirement", nullable = false)
    private Integer cycleSubspansRequirement = 0;

    @OneToMany(mappedBy = "workSchemaNodeFeasibility", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<CycleSubspanGroupSnapshot> cycleSubspanGroupRequirements = new ArrayList<>();

    @OneToMany(mappedBy = "parent", cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
    private List<WorkSchemaNodeFeasibility> children = new ArrayList<>();

    protected WorkSchemaNodeFeasibility() {
    }

    public WorkSchemaNodeFeasibility(WorkSchemaNode workSchemaNode, FeasibilityReport feasibilityReport) {
        this.workSchemaNode = workSchemaNode;
        this.feasibilityReport = feasibilityReport;
        feasibilityReport.getNodeCycleFeasibilities().add(this);
    }

    public WorkSchemaNodeFeasibility getParent() {
        return parent;
    }

    public void setParent(WorkSchemaNodeFeasibility parent) {
        this.parent = parent;
        parent.getChildren().add(this);
    }

    public WorkSchemaNodeFeasibilityDto convertToDto() {
        return new WorkSchemaNodeFeasibilityDto(
                getId(),
                getWorkSchemaNode().getId(),
                getFeasibilityReport().getId(),
                getCycleSubspansRequirement(),
                getCycleSubspanGroupRequirements().stream().map(CycleSubspanGroupSnapshot::convertToDto).toList(),
                getCycleSubspanResidual(),
                getPasses(),
                MappingFunctions.listToOtherList(getChildren(), WorkSchemaNodeFeasibility::convertToDto)
        );
    }

    public Long getId() {
        return id;
    }

    public WorkSchemaNode getWorkSchemaNode() {
        return workSchemaNode;
    }

    public FeasibilityReport getFeasibilityReport() {
        return feasibilityReport;
    }

    public void setFeasibilityReport(FeasibilityReport feasibilityReport) {
        this.feasibilityReport = feasibilityReport;
    }

    public Integer getCycleSubspansRequirement() {
        return cycleSubspansRequirement;
    }

    public List<CycleSubspanGroupSnapshot> getCycleSubspanGroupRequirements() {
        return cycleSubspanGroupRequirements;
    }

    public Integer getCycleSubspanResidual() {
        return feasibilityReport.getCycleSubspanCountSnapshot() - cycleSubspansRequirement;
    }

    public boolean getPasses() {
        return getCycleSubspanResidual() > 0
                && getCycleSubspanGroupRequirements()
                .stream()
                .map(CycleSubspanGroupSnapshot::getResidual)
                .allMatch(residual -> residual >= 0);
    }

    public void setCycleSubspanGroupRequirements(List<CycleSubspanGroupSnapshot> cycleSubspanGroupRequirements) {
        this.cycleSubspanGroupRequirements = cycleSubspanGroupRequirements;
    }

    public void setCycleSubspansRequirement(Integer cycleSubspansRequirement) {
        this.cycleSubspansRequirement = cycleSubspansRequirement;
    }

    public void setWorkSchemaNode(WorkSchemaNode workSchemaNode) {
        this.workSchemaNode = workSchemaNode;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public List<WorkSchemaNodeFeasibility> getChildren() {
        return children;
    }


    public boolean hasNoParent() {
        return parent == null;
    }

    @Override
    public String toString() {
        return "WorkSchemaNodeFeasibility{" +
                "workSchemaNode=" + workSchemaNode.getOrGenerateName() +
                ", cycleSubspansRequirement=" + cycleSubspansRequirement +
                ", feasibilityReport=" + feasibilityReport.getId() +
                ", cycleSubspanGroupRequirements=" + cycleSubspanGroupRequirements.size() +
                '}';
    }
}