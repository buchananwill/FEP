package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility;

import com.futuredyme.Dto.DataSummaries.Feasibility.CycleSubspanGroupSnapshotDto;
import com.futuredyme.Dto.DataSummaries.Feasibility.NodeAssignmentFeasibilityDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@NamedEntityGraph(
        name = NodeAssignmentFeasibility.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "cycleSubspanRequirement"),
                @NamedAttributeNode(value = "feasibilityReport", subgraph = "feasibilityReport.subgraph"),
                @NamedAttributeNode(value = "workSchemaNodeAssignment"),
                @NamedAttributeNode(value = "cycleSubspanGroupSnapshots", subgraph = "cycleSubspanGroupSnapshots.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "cycleSubspanGroupSnapshots.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "allocationArea"),
                        }
                ),
                @NamedSubgraph(
                        name = "feasibilityReport.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "cycleSubspanCountSnapshot")
                        }
                ),
        }
)
@Entity
@Table(name = "node_assignment_feasibility")
public class NodeAssignmentFeasibility {
    public static final String GRAPH = "NodeAssignmentFeasibility.withFeasibilityReportAndCycleSubspanGroupSnapshots";
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "cycle_subspan_requirement", nullable = false)
    private Integer cycleSubspanRequirement;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "feasibility_report_id", nullable = false)
    private FeasibilityReport feasibilityReport;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "work_schema_node_assignment_id", nullable = false)
    private WorkSchemaNodeAssignment workSchemaNodeAssignment;

    @OneToMany(mappedBy = "nodeAssignmentFeasibility", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<CycleSubspanGroupSnapshot> cycleSubspanGroupSnapshots = new ArrayList<>();

    public NodeAssignmentFeasibility(WorkSchemaNodeAssignment workSchemaNodeAssignment, FeasibilityReport feasibilityReport) {
        this.workSchemaNodeAssignment = workSchemaNodeAssignment;
        this.feasibilityReport = feasibilityReport;
        this.feasibilityReport.getNodeAssignmentFeasibilities().add(this);
    }

    protected NodeAssignmentFeasibility() {
    }

    public void setNodeCycleSubspanGroupRequirements(List<CycleSubspanGroupSnapshot> cycleSubspanGroupSnapshots) {
        this.cycleSubspanGroupSnapshots = cycleSubspanGroupSnapshots;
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

    public FeasibilityReport getFeasibilityReport() {
        return feasibilityReport;
    }

    public void setFeasibilityReport(FeasibilityReport feasibilityReport) {
        this.feasibilityReport = feasibilityReport;
    }

    public Integer getCycleSubspanRequirement() {
        return cycleSubspanRequirement;
    }

    public List<CycleSubspanGroupSnapshot> getCycleSubspanGroupRequirements() {
        return cycleSubspanGroupSnapshots;
    }

    public Long getId() {
        return id;
    }

    public WorkSchemaNodeAssignment getWorkSchemaNodeAssignment() {
        return workSchemaNodeAssignment;
    }

    public void setWorkSchemaNodeAssignment(WorkSchemaNodeAssignment workSchemaNodeAssignment) {
        this.workSchemaNodeAssignment = workSchemaNodeAssignment;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setCycleSubspanRequirement(Integer cycleSubspanResidual) {
        this.cycleSubspanRequirement = cycleSubspanResidual;
    }

}