package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification;

import com.futuredyme.Dto.DataSummaries.Feasibility.TaskTypeClassificationFeasibilityDto;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Entity
@Table(name = "task_type_classification_feasibility")
public class TaskTypeClassificationFeasibility {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "feasibility_report_id", nullable = false)
    private FeasibilityReport feasibilityReport;

    @ManyToOne(optional = false)
    @JoinColumn(name = "root_task_type_classification_id", nullable = false)
    private TaskTypeClassification rootTaskTypeClassification;

    @OneToMany(mappedBy = "taskTypeClassificationFeasibility", orphanRemoval = true, cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
    @OrderBy("layerOrdinal asc")
    private List<BandwidthFeasibilityLayer> bandwidthFeasibilityLayers = new ArrayList<>();

    public TaskTypeClassificationFeasibility(FeasibilityReport feasibilityReport, TaskTypeClassification rootTaskTypeClassification) {
        this.feasibilityReport = feasibilityReport;
        this.rootTaskTypeClassification = rootTaskTypeClassification;
    }

    public TaskTypeClassificationFeasibility() {
    }

    public List<BandwidthFeasibilityLayer> getBandwidthFeasibilityLayers() {
        return bandwidthFeasibilityLayers;
    }

    public void setBandwidthFeasibilityLayers(List<BandwidthFeasibilityLayer> bandwidthFeasibilityLayers) {
        this.bandwidthFeasibilityLayers = bandwidthFeasibilityLayers;
    }


    public TaskTypeClassification getRootTaskTypeClassification() {
        return rootTaskTypeClassification;
    }

    public void setRootTaskTypeClassification(TaskTypeClassification rootTaskTypeClassification) {
        this.rootTaskTypeClassification = rootTaskTypeClassification;
    }

    public FeasibilityReport getFeasibilityReport() {
        return feasibilityReport;
    }

    public void setFeasibilityReport(FeasibilityReport feasibilityReport) {
        this.feasibilityReport = feasibilityReport;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TaskTypeClassificationFeasibilityDto convertToDto() {
        return new TaskTypeClassificationFeasibilityDto(
                getId(),
                getFeasibilityReport().getId(),
                getRootTaskTypeClassification().convertToDto(),
                getBandwidthFeasibilityLayers().stream().sorted(Comparator.comparing(BandwidthFeasibilityLayer::getLayerOrdinal)).map(BandwidthFeasibilityLayer::convertToDto).toList()
        );
    }

}