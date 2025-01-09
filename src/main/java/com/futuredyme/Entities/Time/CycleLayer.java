package com.futuredyme.Entities.Time;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.WorkTypeCycleLayerExclusion;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cycle_layer")
@Audited
public class CycleLayer {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "cycle_id")
    private Cycle cycle;

    @OneToMany(mappedBy = "cycleLayer", cascade = {CascadeType.MERGE, CascadeType.REMOVE, CascadeType.REFRESH, CascadeType.DETACH}, orphanRemoval = true)
    private List<CycleLayerItem> cycleLayerItems = new ArrayList<>();

    @OneToMany(mappedBy = "cycleLayer", cascade = {CascadeType.MERGE, CascadeType.REMOVE, CascadeType.REFRESH, CascadeType.DETACH}, orphanRemoval = true)
    private List<WorkTypeCycleLayerExclusion> workTypeCycleLayerExclusions = new ArrayList<>();

    public List<WorkTypeCycleLayerExclusion> getWorkTaskTypeCycleLayerPermissions() {
        return workTypeCycleLayerExclusions;
    }

    public void setWorkTaskTypeCycleLayerPermissions(List<WorkTypeCycleLayerExclusion> workTypeCycleLayerExclusions) {
        this.workTypeCycleLayerExclusions = workTypeCycleLayerExclusions;
    }

    public List<CycleLayerItem> getCycleLayerItems() {
        return cycleLayerItems;
    }

    public void setCycleLayerItems(List<CycleLayerItem> cycleLayerItems) {
        this.cycleLayerItems = cycleLayerItems;
    }

    public Cycle getCycle() {
        return cycle;
    }

    public void setCycle(Cycle cycle) {
        this.cycle = cycle;
    }

    public CycleLayerItem addItem(CycleSubspanGroup cycleSubspanGroup) {
        return new CycleLayerItem(this, cycleSubspanGroup);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}