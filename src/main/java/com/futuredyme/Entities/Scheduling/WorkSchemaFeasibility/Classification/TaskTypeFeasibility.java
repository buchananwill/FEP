package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification;

import com.futuredyme.Dto.DataSummaries.Feasibility.BandwidthFeasibilityLayerDto;
import com.futuredyme.Dto.DataSummaries.Feasibility.TaskTypeFeasibilityDto;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.FeasibilityReport;
import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Entity
@Table(name = "task_type_classification_feasibility")
public class TaskTypeFeasibility {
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

    @OneToMany(mappedBy = "taskTypeFeasibility", orphanRemoval = true, cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
    @OrderBy("layerOrdinal asc")
    @Fetch(FetchMode.SUBSELECT)
    private List<BandwidthFeasibilityLayer> bandwidthFeasibilityLayers = new ArrayList<>();

    public TaskTypeFeasibility(FeasibilityReport feasibilityReport, TaskTypeClassification rootTaskTypeClassification) {
        this.feasibilityReport = feasibilityReport;
        this.rootTaskTypeClassification = rootTaskTypeClassification;
    }

    public TaskTypeFeasibility() {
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

    // Todo add a transient field that is activated in this method and used to cache the residual values to avoid repeating the calculations.
    public TaskTypeFeasibilityDto convertToDto() {
        List<BandwidthFeasibilityLayerDto> layerList = getBandwidthFeasibilityLayers().stream().sorted(Comparator.comparing(BandwidthFeasibilityLayer::getLayerOrdinal)).map(BandwidthFeasibilityLayer::convertToDto).toList();
        return new TaskTypeFeasibilityDto(
                getId(),
                getFeasibilityReport().getId(),
                getRootTaskTypeClassification().convertToDto(),
                layerList,
                layerList.stream().allMatch(layer -> layer.residual() >= 0)
        );
    }

    public int getResidualForLayer(Integer layerOrdinal) {
        if (layerOrdinal >= getBandwidthFeasibilityLayers().size()) throw new IllegalArgumentException(String.format("Layer ordinal %s exceeds number of layers present: %s.", layerOrdinal, getBandwidthFeasibilityLayers().size()));
        int layerParity = getLayerParity(layerOrdinal);
        int cutoffLayer = Math.min(layerOrdinal + 2 - layerParity, getBandwidthFeasibilityLayers().size());
        Map<Boolean, List<BandwidthFeasibilityLayer>> collect = getBandwidthFeasibilityLayers().subList(0, cutoffLayer)
                .stream()
                .collect(Collectors.partitioningBy(bfl -> getLayerParity(bfl.getLayerOrdinal()) == 0));
        Map<Boolean, Integer> requirementsTrueAvailableFalseMap = collect.entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream()
                                .map(BandwidthFeasibilityLayer::sumLayerCycleSubspans)
                                .reduce(Integer::sum)
                                .orElse(0)
                ));
        return requirementsTrueAvailableFalseMap.get(false) - requirementsTrueAvailableFalseMap.get(true);


    }

    private int getLayerParity(Integer layerOrdinal) {
        return layerOrdinal % 2;
    }
}