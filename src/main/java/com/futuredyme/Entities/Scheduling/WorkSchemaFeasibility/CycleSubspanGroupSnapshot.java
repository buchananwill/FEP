package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility;

import com.futuredyme.Entities.Scheduling.Series.Schema.IntegerScalarProduct;
import jakarta.persistence.*;

@Entity
@Table(name = "cycle_subspan_group_snapshot")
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
    private IntegerScalarProduct availableAllocationArea;

    @ManyToOne(optional = false)
    @JoinColumn(name = "feasibility_report_id", nullable = false)
    private FeasibilityReport feasibilityReport;

    public CycleSubspanGroupSnapshot(FeasibilityReport feasibilityReport, IntegerScalarProduct availableAllocationArea) {
        this.feasibilityReport = feasibilityReport;
        this.availableAllocationArea = availableAllocationArea;
        feasibilityReport.getCycleSubspanGroupSnapshots().add(this);
    }

    protected CycleSubspanGroupSnapshot() {
    }

    public Integer getCount() {
        return getAvailableAllocationArea().getDimensionX();
    }
    public Integer getSize() {
        return getAvailableAllocationArea().getDimensionY();
    }

    public FeasibilityReport getFeasibilityReport() {
        return feasibilityReport;
    }

    public void setFeasibilityReport(FeasibilityReport feasibilityReport) {
        this.feasibilityReport = feasibilityReport;
    }

    public IntegerScalarProduct getAvailableAllocationArea() {
        return availableAllocationArea;
    }

    public void setAvailableAllocationArea(IntegerScalarProduct availableAllocationArea) {
        this.availableAllocationArea = availableAllocationArea;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CycleSubspanGroupSnapshotDto convertToDto() {
        return new CycleSubspanGroupSnapshotDto(getId(), getAvailableAllocationArea().getDimensionX(), getAvailableAllocationArea().getDimensionY(), getFeasibilityReport().getId());
    }
}