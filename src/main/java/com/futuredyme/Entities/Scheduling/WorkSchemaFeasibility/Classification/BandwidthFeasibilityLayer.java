package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification;

import com.futuredyme.Dto.DataSummaries.Feasibility.BandwidthFeasibilityLayerDto;
import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bandwidth_feasibility_layer", uniqueConstraints = {
        @UniqueConstraint(name = "uc_bandwidth_feasibility_layer", columnNames = {"task_type_classification_feasibility_id", "layer_ordinal"})
})
public class BandwidthFeasibilityLayer {
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, optional = false)
    @JoinColumn(name = "task_type_classification_feasibility_id", nullable = false)
    private TaskTypeFeasibility taskTypeFeasibility;

    @Column(name = "layer_ordinal", nullable = false)
    private Integer layerOrdinal;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToMany(mappedBy = "bandwidthFeasibilityLayer", orphanRemoval = true, cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
    @Fetch(FetchMode.SUBSELECT)
    private List<BandwidthFeasibilityLayerItem> bandwidthFeasibilityLayerItems = new ArrayList<>();

    protected BandwidthFeasibilityLayer() {
    }

    public BandwidthFeasibilityLayer(TaskTypeFeasibility taskTypeFeasibility, Integer layerOrdinal) {
        this.taskTypeFeasibility = taskTypeFeasibility;
        this.layerOrdinal = layerOrdinal;
        taskTypeFeasibility.getBandwidthFeasibilityLayers().add(this);
    }

    public List<BandwidthFeasibilityLayerItem> getBandwidthFeasibilityLayerItems() {
        return bandwidthFeasibilityLayerItems;
    }

    public Integer getLayerOrdinal() {
        return layerOrdinal;
    }

    public void setLayerOrdinal(Integer layerOrdinal) {
        this.layerOrdinal = layerOrdinal;
    }

    public TaskTypeFeasibility getTaskTypeClassificationFeasibility() {
        return taskTypeFeasibility;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BandwidthFeasibilityLayerDto convertToDto() {
        int residualForLayer = getTaskTypeClassificationFeasibility().getResidualForLayer(getLayerOrdinal());
        return new BandwidthFeasibilityLayerDto(
                getId(),
                getTaskTypeClassificationFeasibility().getId(),
                getLayerOrdinal(),
                getBandwidthFeasibilityLayerItems().stream().map(BandwidthFeasibilityLayerItem::convertToDto).toList(),
                residualForLayer,
                residualForLayer >= 0
        );
    }

    public int sumLayerCycleSubspans() {
        return getBandwidthFeasibilityLayerItems().stream()
                .map(BandwidthFeasibilityLayerItem::getTaskTypeClassification)
                .map(TaskTypeClassification::getCycleSubspanTotal)
                .reduce(Integer::sum)
                .orElse(0);
    }
}