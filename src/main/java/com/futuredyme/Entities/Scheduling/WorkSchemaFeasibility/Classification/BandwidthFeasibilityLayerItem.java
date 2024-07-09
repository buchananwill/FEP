package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification;

import com.futuredyme.Dto.DataSummaries.Feasibility.BandwidthFeasibilityLayerItemDto;
import jakarta.persistence.*;

@Entity
@Table(name = "bandwidth_feasibility_layer_item")
public class BandwidthFeasibilityLayerItem {

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, optional = false)
    @JoinColumn(name = "bandwidth_feasibility_layer_id", nullable = false)
    private BandwidthFeasibilityLayer bandwidthFeasibilityLayer;

    @ManyToOne
    @JoinColumn(name = "task_type_classification_id")
    private TaskTypeClassification taskTypeClassification;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    public BandwidthFeasibilityLayerItem(BandwidthFeasibilityLayer bandwidthFeasibilityLayer, TaskTypeClassification taskTypeClassification) {
        this.bandwidthFeasibilityLayer = bandwidthFeasibilityLayer;
        this.taskTypeClassification = taskTypeClassification;
        bandwidthFeasibilityLayer.getBandwidthFeasibilityLayerItems().add(this);
    }

    protected BandwidthFeasibilityLayerItem() {
    }

    public TaskTypeClassification getTaskTypeClassification() {
        return taskTypeClassification;
    }

    public void setTaskTypeClassification(TaskTypeClassification taskTypeClassification) {
        this.taskTypeClassification = taskTypeClassification;
    }

    public BandwidthFeasibilityLayer getBandwidthFeasibilityLayer() {
        return bandwidthFeasibilityLayer;
    }

    public void setBandwidthFeasibilityLayer(BandwidthFeasibilityLayer bandwidthFeasibilityLayer) {
        this.bandwidthFeasibilityLayer = bandwidthFeasibilityLayer;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BandwidthFeasibilityLayerItemDto convertToDto() {
        return new BandwidthFeasibilityLayerItemDto(
                getId(), getBandwidthFeasibilityLayer().getId(),
             getTaskTypeClassification().getId()
        );
    }

}