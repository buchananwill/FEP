package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility;

import com.futuredyme.Entities.Scheduling.Series.Schema.IntegerScalarProduct;
import jakarta.persistence.*;

@Entity
@Table(name = "assignment_cycle_subspan_group_feasibility", uniqueConstraints = {
        @UniqueConstraint(name = "uc_assignmentcyclesubspangroupfeasibility", columnNames = {"assignment_feasibility_id", "size"})
})
public class NodeAssignmentCycleSubspanGroupFeasibility {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "assignment_feasibility_id", nullable = false)
    private NodeAssignmentFeasibility nodeAssignmentFeasibility;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "dimensionX", column = @Column(name = "count")),
            @AttributeOverride(name = "dimensionY", column = @Column(name = "size"))
    })
    private IntegerScalarProduct residual;

    /**
     * Hibernate
     * */
    protected NodeAssignmentCycleSubspanGroupFeasibility() {
    }

    public NodeAssignmentCycleSubspanGroupFeasibility(NodeAssignmentFeasibility nodeAssignmentFeasibility, IntegerScalarProduct residual) {
        this.nodeAssignmentFeasibility = nodeAssignmentFeasibility;
        this.residual = residual;
        nodeAssignmentFeasibility.getAssignmentCycleSubspanGroupFeasibilities().add(this);
    }

    public NodeAssignmentFeasibility getAssignmentFeasibility() {
        return nodeAssignmentFeasibility;
    }

    public void setAssignmentFeasibility(NodeAssignmentFeasibility nodeAssignmentFeasibility) {
        this.nodeAssignmentFeasibility = nodeAssignmentFeasibility;
    }

    public IntegerScalarProduct getResidual() {
        return residual;
    }

    public void setResidual(IntegerScalarProduct residual) {
        this.residual = residual;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}