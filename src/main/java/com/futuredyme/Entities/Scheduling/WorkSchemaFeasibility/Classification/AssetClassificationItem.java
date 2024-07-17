package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification;

import com.futuredyme.Dto.DataSummaries.Feasibility.AssetClassificationItemDto;
import com.futuredyme.Entities.Asset.Asset;
import jakarta.persistence.*;

@Entity
@Table(name = "asset_classification_item")
public class AssetClassificationItem {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "task_type_classification_id", nullable = false)
    private TaskTypeClassification taskTypeClassification;

    @ManyToOne(optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    public AssetClassificationItem(TaskTypeClassification taskTypeClassification, Asset asset) {
        this.taskTypeClassification = taskTypeClassification;
        this.asset = asset;
        taskTypeClassification.getAssetClassificationItems().add(this);
    }

    protected AssetClassificationItem() {
    }

    public Asset getAsset() {
        return asset;
    }

    public void setAsset(Asset asset) {
        this.asset = asset;
    }

    public TaskTypeClassification getTaskTypeClassification() {
        return taskTypeClassification;
    }

    public void setTaskTypeClassification(TaskTypeClassification taskTypeClassification) {
        this.taskTypeClassification = taskTypeClassification;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AssetClassificationItemDto convertToDto() {
        return new AssetClassificationItemDto(
                getId(),
                getTaskTypeClassification().getId(),
                getAsset().getId()
        );
    }
}