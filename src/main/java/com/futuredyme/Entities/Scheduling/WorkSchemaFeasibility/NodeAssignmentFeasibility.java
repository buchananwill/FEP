package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility;

import com.futuredyme.Dto.DataSummaries.Feasibility.CycleSubspanGroupSnapshotDto;
import com.futuredyme.Dto.DataSummaries.Feasibility.NodeAssignmentFeasibilityDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "node_assignment_feasibility")
public class NodeAssignmentFeasibility {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "cycle_subspan_requirement", nullable = false)
    private Integer cycleSubspanRequirement;

    @ManyToOne(optional = false)
    @JoinColumn(name = "feasibility_report_id", nullable = false)
    private FeasibilityReport feasibilityReport;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_schema_node_assignment_id", nullable = false)
    private WorkSchemaNodeAssignment workSchemaNodeAssignment;

    @OneToMany(mappedBy = "nodeAssignmentFeasibility", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<CycleSubspanGroupSnapshot> cycleSubspanGroupSnapshots = new ArrayList<>();

    public List<CycleSubspanGroupSnapshot> getCycleSubspanGroupRequirements() {
        return cycleSubspanGroupSnapshots;
    }

    public void setNodeCycleSubspanGroupRequirements(List<CycleSubspanGroupSnapshot> cycleSubspanGroupSnapshots) {
        this.cycleSubspanGroupSnapshots = cycleSubspanGroupSnapshots;
    }

    public NodeAssignmentFeasibility(WorkSchemaNodeAssignment workSchemaNodeAssignment, FeasibilityReport feasibilityReport) {
        this.workSchemaNodeAssignment = workSchemaNodeAssignment;
        this.feasibilityReport = feasibilityReport;
        this.feasibilityReport.getNodeAssignmentFeasibilities().add(this);
    }

    protected NodeAssignmentFeasibility() {
    }

    public FeasibilityReport getFeasibilityReport() {
        return feasibilityReport;
    }

    public void setFeasibilityReport(FeasibilityReport feasibilityReport) {
        this.feasibilityReport = feasibilityReport;
    }

    public Integer getCycleSubspanRequirement() {
        return cycleSubspanRequirement;
    }

    public void setCycleSubspanRequirement(Integer cycleSubspanResidual) {
        this.cycleSubspanRequirement = cycleSubspanResidual;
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

    public NodeAssignmentFeasibilityDto convertToDto() {
        int residual = getFeasibilityReport().getCycleSubspanCountSnapshot() - getCycleSubspanRequirement();
        List<CycleSubspanGroupSnapshotDto> groupSnapshotDtos = getCycleSubspanGroupRequirements().stream().map(CycleSubspanGroupSnapshot::convertToDto).toList();
        return new NodeAssignmentFeasibilityDto(
                getId(),
                getCycleSubspanRequirement(),
                residual,
                getFeasibilityReport().getId(),
                getWorkSchemaNodeAssignment().getId(),
                groupSnapshotDtos,
                groupSnapshotDtos.stream().allMatch(dto -> dto.residual() >= 0) && residual >=0
        );
    }

}