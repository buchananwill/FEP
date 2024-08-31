package com.futuredyme.Entities.Time;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeCycleLayerExclusion;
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
    private List<WorkTaskTypeCycleLayerExclusion> workTaskTypeCycleLayerExclusions = new ArrayList<>();

    public List<WorkTaskTypeCycleLayerExclusion> getWorkTaskTypeCycleLayerPermissions() {
        return workTaskTypeCycleLayerExclusions;
    }

    public void setWorkTaskTypeCycleLayerPermissions(List<WorkTaskTypeCycleLayerExclusion> workTaskTypeCycleLayerExclusions) {
        this.workTaskTypeCycleLayerExclusions = workTaskTypeCycleLayerExclusions;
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