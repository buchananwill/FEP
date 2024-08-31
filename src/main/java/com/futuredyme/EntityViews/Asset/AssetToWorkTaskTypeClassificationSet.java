package com.futuredyme.EntityViews.Asset;

import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeResourceRequirement;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.Immutable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Mapping for DB view
 */
@Entity
@Immutable
@Table(name = "asset_to_work_task_type_classification_set")
public class AssetToWorkTaskTypeClassificationSet implements Classification<Asset, WorkTaskType, Set<WorkTaskTypeResourceRequirement>> {
    @Id
    @Column(name = "id")
    private Long id;

    @OneToMany(mappedBy = "classificationSet")
    private Collection<AssetToWorkTaskTypeClassification> assetToWorkTaskTypeClassifications;

    @OneToMany(mappedBy = "assetToWorkTaskTypeClassificationSet")
    private Collection<WorkTaskTypeToAssetToWorkTaskTypeClassification> workTaskTypeToAssetToWorkTaskTypeClassifications;

    protected AssetToWorkTaskTypeClassificationSet() {
    }

    public Long getId() {
        return id;
    }

    public Collection<AssetToWorkTaskTypeClassification> getAssetToWorkTaskTypeClassifications() {
        return assetToWorkTaskTypeClassifications;
    }

    public void setAssetToWorkTaskTypeClassifications(Collection<AssetToWorkTaskTypeClassification> assetToWorkTaskTypeClassifications) {
        this.assetToWorkTaskTypeClassifications = assetToWorkTaskTypeClassifications;
    }

    public Collection<WorkTaskTypeToAssetToWorkTaskTypeClassification> getWorkTaskTypeToAssetToWorkTaskTypeClassifications() {
        return workTaskTypeToAssetToWorkTaskTypeClassifications;
    }

    public void setWorkTaskTypeToAssetToWorkTaskTypeClassifications(Collection<WorkTaskTypeToAssetToWorkTaskTypeClassification> workTaskTypeToAssetToWorkTaskTypeClassifications) {
        this.workTaskTypeToAssetToWorkTaskTypeClassifications = workTaskTypeToAssetToWorkTaskTypeClassifications;
    }

    @Override
    public Set<Asset> getSetOfT() {
        return   Optional.ofNullable(getAssetToWorkTaskTypeClassifications())
                .orElse(new ArrayList<>())
                .stream()
                .map(AssetToWorkTaskTypeClassification::getAsset)
                .collect(Collectors.toSet());
    }

    @Override
    public Set<WorkTaskTypeResourceRequirement> getClassificationReference() {
        return WorkTaskType.getWorkTaskTypeResourceRequirements(getSetOfU());
    }

    @Override
    public Set<WorkTaskType> getSetOfU() {
        return Optional.ofNullable(getWorkTaskTypeToAssetToWorkTaskTypeClassifications())
                .orElse(new ArrayList<>())
                .stream()
                .map(WorkTaskTypeToAssetToWorkTaskTypeClassification::getWorkTaskType)
                .collect(Collectors.toSet());
    }

    @Override
    public int getBandwidthOfU() {
        return getSetOfU().size();
    }
}