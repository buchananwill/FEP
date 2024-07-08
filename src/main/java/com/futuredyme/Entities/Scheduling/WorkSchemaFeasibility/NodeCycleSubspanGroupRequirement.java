package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility;

import com.futuredyme.Entities.Scheduling.Series.Schema.IntegerScalarProduct;
import jakarta.persistence.*;

@Entity
@Table(name = "node_cycle_subspan_group_feasibility", uniqueConstraints = {
        @UniqueConstraint(name = "uc_work_schema_node_cycle_subspan_group_feasibility", columnNames = {"work_schema_node_cycle_feasibility_id", "size"})
})
public class NodeCycleSubspanGroupRequirement {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "dimensionX", column = @Column(name = "count")),
            @AttributeOverride(name = "dimensionY", column = @Column(name = "size"))
    })
    private IntegerScalarProduct requirement;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_schema_node_cycle_feasibility_id", nullable = false)
    private NodeCycleFeasibility nodeCycleFeasibility;

    protected NodeCycleSubspanGroupRequirement() {
    }

    public NodeCycleSubspanGroupRequirement(NodeCycleFeasibility nodeCycleFeasibility, IntegerScalarProduct requirement) {
        this.nodeCycleFeasibility = nodeCycleFeasibility;
        this.requirement = requirement;
        nodeCycleFeasibility.getNodeCycleSubspanGroupFeasibilities().add(this);
    }

    public Integer getCycleSubspanGroupResidual() {
        return nodeCycleFeasibility.getFeasibilityReport().getCycleSubspanGroupSnapshots()
                .stream()
                .filter(group -> group.getAvailableAllocationArea().getDimensionY().equals(getRequirement().getDimensionY()))
                .findFirst()
                .map(CycleSubspanGroupSnapshot::getAvailableAllocationArea)
                .map(IntegerScalarProduct::getDimensionX)
                .orElse(0) - requirement.getDimensionX();
    }

    public NodeCycleFeasibility getWorkSchemaNodeCycleFeasibility() {
        return nodeCycleFeasibility;
    }

    public void setWorkSchemaNodeCycleFeasibility(NodeCycleFeasibility nodeCycleFeasibility) {
        this.nodeCycleFeasibility = nodeCycleFeasibility;
    }

    public IntegerScalarProduct getRequirement() {
        return requirement;
    }

    public void setRequirement(IntegerScalarProduct requirement) {
        this.requirement = requirement;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}