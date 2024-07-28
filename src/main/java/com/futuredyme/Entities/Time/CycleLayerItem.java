package com.futuredyme.Entities.Time;

import jakarta.persistence.*;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "cycle_layer_item", uniqueConstraints = {
        @UniqueConstraint(name = "uc_cyclelayeritem", columnNames = {"cycle_layer_id", "cycle_subspan_group_id"})
})
@Audited
public class CycleLayerItem {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = CascadeType.PERSIST, optional = false)
    @JoinColumn(name = "cycle_layer_id", nullable = false)
    private CycleLayer cycleLayer;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cycle_subspan_group_id", nullable = false)
    private CycleSubspanGroup cycleSubspanGroup;

    /**
     * Hibernate
     * */
    protected CycleLayerItem() {
    }

    protected CycleLayerItem(CycleLayer cycleLayer, CycleSubspanGroup cycleSubspanGroup) {
        CycleLayerItem.validateParentCycle(cycleLayer, cycleSubspanGroup);
        this.cycleLayer = cycleLayer;
        this.cycleSubspanGroup = cycleSubspanGroup;
        cycleSubspanGroup.getCycleLayerItems().add(this);
        cycleLayer.getCycleLayerItems().add(this);
    }

    private static void validateParentCycle(CycleLayer cycleLayer, CycleSubspanGroup cycleSubspanGroup) {
        if (!cycleLayer.getCycle().equals(cycleSubspanGroup.getParentCycle().orElseThrow())) throw new IllegalArgumentException("Cycle layer items must come from the same Cycle.");
    }

    public CycleLayer getCycleLayer() {
        return cycleLayer;
    }

    public void setCycleLayer(CycleLayer cycleLayer) {
        this.cycleLayer = cycleLayer;
    }

    public CycleSubspanGroup getCycleSubspanGroup() {
        return cycleSubspanGroup;
    }

    public void setCycleSubspanGroup(CycleSubspanGroup cycleSubspanGroup) {
        this.cycleSubspanGroup = cycleSubspanGroup;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}