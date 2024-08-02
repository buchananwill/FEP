package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility;

import com.futuredyme.Dto.DataSummaries.Feasibility.CycleSubspanGroupSnapshotDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.IntegerScalarProduct;
import jakarta.persistence.*;
import org.hibernate.annotations.Check;

import java.util.List;

import static com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.CsgSnapshotRelationships.*;

@Entity
@Table(name = "cycle_subspan_group_snapshot", uniqueConstraints = {
        @UniqueConstraint(name = "uc_node_cycle_size_constraint", columnNames = {"node_cycle_feasibility_id", "size"}),
        @UniqueConstraint(name = "uc_node_assignment_size_constraint", columnNames = {"node_assignment_feasibility_id", "size"}),
        @UniqueConstraint(name = "uc_feasibility_report_size_constraint", columnNames = {"feasibility_report_id", "size"})
})
@Check(constraints = "((node_cycle_feasibility_id IS NOT NULL)::int + " +
        "(node_assignment_feasibility_id IS NOT NULL)::int + " +
        "(feasibility_report_id IS NOT NULL)::int) " +
        " = 1")
public class CycleSubspanGroupSnapshot {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "dimensionX", column = @Column(name = "count")),
            @AttributeOverride(name = "dimensionY", column = @Column(name = "size"))
    })
    private IntegerScalarProduct allocationArea;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "node_cycle_feasibility_id")
    private WorkSchemaNodeFeasibility workSchemaNodeFeasibility;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "node_assignment_feasibility_id")
    private NodeAssignmentFeasibility nodeAssignmentFeasibility;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "feasibility_report_id")
    private FeasibilityReport feasibilityReport;

    protected CycleSubspanGroupSnapshot() {
    }

    public CycleSubspanGroupSnapshot(IntegerScalarProduct allocationArea, WorkSchemaNodeFeasibility workSchemaNodeFeasibility) {
        this.workSchemaNodeFeasibility = workSchemaNodeFeasibility;
        this.allocationArea = allocationArea;
        workSchemaNodeFeasibility.getCycleSubspanGroupRequirements().add(this);
    }

    public CycleSubspanGroupSnapshot(IntegerScalarProduct allocationArea, NodeAssignmentFeasibility nodeAssignmentFeasibility) {
        this.allocationArea = allocationArea;
        this.nodeAssignmentFeasibility = nodeAssignmentFeasibility;
        nodeAssignmentFeasibility.getCycleSubspanGroupRequirements().add(this);
    }

    public CycleSubspanGroupSnapshot(IntegerScalarProduct allocationArea, FeasibilityReport feasibilityReport) {
        this.allocationArea = allocationArea;
        this.feasibilityReport = feasibilityReport;
        feasibilityReport.getFeasibilityReportCsgSnapshots().add(this);
    }

    public FeasibilityReport getFeasibilityReport() {
        return feasibilityReport;
    }

    public void setFeasibilityReport(FeasibilityReport feasibilityReport) {
        this.feasibilityReport = feasibilityReport;
    }

    public NodeAssignmentFeasibility getNodeAssignmentFeasibility() {
        return nodeAssignmentFeasibility;
    }

    public void setNodeAssignmentFeasibility(NodeAssignmentFeasibility nodeAssignmentFeasibility) {
        this.nodeAssignmentFeasibility = nodeAssignmentFeasibility;
    }

    public Integer getCycleSubspanGroupResidual() {
        return workSchemaNodeFeasibility.getFeasibilityReport().getFeasibilityReportCsgSnapshots()
                .stream()
                .filter(group -> group.getAllocationArea().getDimensionY().equals(getAllocationArea().getDimensionY()))
                .findFirst()
                .map(CycleSubspanGroupSnapshot::getAllocationArea)
                .map(IntegerScalarProduct::getDimensionX)
                .orElse(0) - allocationArea.getDimensionX();
    }

    public IntegerScalarProduct getAllocationArea() {
        return allocationArea;
    }

    public void setAllocationArea(IntegerScalarProduct allocationArea) {
        this.allocationArea = allocationArea;
    }

    public WorkSchemaNodeFeasibility getWorkSchemaNodeFeasibility() {
        return workSchemaNodeFeasibility;
    }

    public void setWorkSchemaNodeCycleFeasibility(WorkSchemaNodeFeasibility workSchemaNodeFeasibility) {
        this.workSchemaNodeFeasibility = workSchemaNodeFeasibility;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CycleSubspanGroupSnapshotDto convertToDto() {
        return new CycleSubspanGroupSnapshotDto(
                getId(),
                this.getCount(),
                this.getSize(),
                this.getOwnerId(),
                this.getOwnerType().name(),
                getResidual()
        );
    }

    public int getResidual() {
        switch (getOwnerType()) {
            case NODE_CYCLE_FEASIBILITY -> {
                return checkAgainstThisList(getWorkSchemaNodeFeasibility().getFeasibilityReport().getFeasibilityReportCsgSnapshots());
            }
            case NODE_ASSIGNMENT_FEASIBILITY -> {
                return checkAgainstThisList(getNodeAssignmentFeasibility().getFeasibilityReport().getFeasibilityReportCsgSnapshots());
            }
        }
        return 0;
    }

    private int checkAgainstThisList(List<CycleSubspanGroupSnapshot> comparisonList) {
        return comparisonList.stream()
                .filter(snapshot -> snapshot.getAllocationArea().getDimensionY().equals(getAllocationArea().getDimensionY()))
                .findFirst()
                .map(snapshot -> snapshot.getAllocationArea().getDimensionX())
                .orElse(0)
                - getAllocationArea().getDimensionX();
    }

    private Long getOwnerId() {
        return feasibilityReport != null ? feasibilityReport.getId() :
                workSchemaNodeFeasibility != null ? workSchemaNodeFeasibility.getId() :
                        nodeAssignmentFeasibility.getId();
    }

    private CsgSnapshotRelationships getOwnerType() {
        return feasibilityReport != null ? FEASIBILITY_REPORT :
                workSchemaNodeFeasibility != null ? NODE_CYCLE_FEASIBILITY :
                        NODE_ASSIGNMENT_FEASIBILITY;
    }

    private Integer getSize() {
        return getAllocationArea().getDimensionY();
    }

    private Integer getCount() {
        return getAllocationArea().getDimensionX();
    }
}