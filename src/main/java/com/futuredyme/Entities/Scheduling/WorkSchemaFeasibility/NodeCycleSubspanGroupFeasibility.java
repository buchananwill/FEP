package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility;

import com.futuredyme.Entities.Scheduling.Series.Schema.IntegerScalarProduct;
import jakarta.persistence.*;

@Entity
@Table(name = "work_schema_node_cycle_subspan_group_feasibility", uniqueConstraints = {
        @UniqueConstraint(name = "uc_work_schema_node_cycle_subspan_group_feasibility", columnNames = {"work_schema_node_cycle_feasibility_id", "size"})
})
public class NodeCycleSubspanGroupFeasibility {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "dimensionX", column = @Column(name = "count")),
            @AttributeOverride(name = "dimensionY", column = @Column(name = "size"))
    })
    private IntegerScalarProduct residual;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_schema_node_cycle_feasibility_id", nullable = false)
    private NodeCycleFeasibility nodeCycleFeasibility;

    public NodeCycleFeasibility getWorkSchemaNodeCycleFeasibility() {
        return nodeCycleFeasibility;
    }

    public void setWorkSchemaNodeCycleFeasibility(NodeCycleFeasibility nodeCycleFeasibility) {
        this.nodeCycleFeasibility = nodeCycleFeasibility;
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