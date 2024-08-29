package com.futuredyme.EntityViews.Asset;

import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeResourceRequirement;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import jakarta.persistence.*;
import org.apache.poi.sl.draw.geom.GuideIf;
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
@Table(name = "work_task_type_to_asset_classification_set")
public class WorkTaskTypeToAssetClassificationSet implements Classification<WorkTaskType, Asset, Set<WorkTaskTypeResourceRequirement>> {
    @Id
    @Column(name = "id")
    private Long id;

    @OneToMany(mappedBy = "classificationSet")
    @Fetch(FetchMode.SUBSELECT)
    private Collection<WorkTaskTypeToAssetClassification> workTaskTypeToAssetClassifications;

    @OneToMany(mappedBy = "classificationSet")
    @Fetch(FetchMode.SUBSELECT)
    private Collection<AssetToWorkTaskTypeToAssetClassification> assetToWorkTaskTypeToAssetClassifications;

    protected WorkTaskTypeToAssetClassificationSet() {
    }

    public Long getId() {
        return id;
    }

    public Collection<WorkTaskTypeToAssetClassification> getWorkTaskTypeToAssetClassifications() {
        return workTaskTypeToAssetClassifications;
    }

    public void setWorkTaskTypeToAssetClassifications(Collection<WorkTaskTypeToAssetClassification> workTaskTypeToAssetClassifications) {
        this.workTaskTypeToAssetClassifications = workTaskTypeToAssetClassifications;
    }

    public Collection<AssetToWorkTaskTypeToAssetClassification> getAssetToWorkTaskTypeToAssetClassificationSet() {
        return assetToWorkTaskTypeToAssetClassifications;
    }

    public void setAssetToWorkTaskTypeToAssetClassificationSet(Collection<AssetToWorkTaskTypeToAssetClassification> assetToWorkTaskTypeToAssetClassification) {
        this.assetToWorkTaskTypeToAssetClassifications = assetToWorkTaskTypeToAssetClassification;
    }

    @Override
    public Set<WorkTaskType> getSetOfT() {
        return Optional.ofNullable(getWorkTaskTypeToAssetClassifications()).orElse(new ArrayList<>()).stream()
                .map(WorkTaskTypeToAssetClassification::getWorkTaskType)
                .collect(Collectors.toSet());
    }

    @Override
    public Set<WorkTaskTypeResourceRequirement> getClassificationReference() {
        return WorkTaskType.getWorkTaskTypeResourceRequirements(getSetOfT());
    }

    @Override
    public Set<Asset> getSetOfU() {
        return Optional.ofNullable(getAssetToWorkTaskTypeToAssetClassificationSet()).orElse(new ArrayList<>()).stream()
                .map(AssetToWorkTaskTypeToAssetClassification::getAsset)
                .collect(Collectors.toSet());
    }

    @Override
    public int getBandwidthOfU() {
        return getSetOfU().size();
    }
}