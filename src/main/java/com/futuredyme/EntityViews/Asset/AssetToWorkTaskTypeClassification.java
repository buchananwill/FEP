package com.futuredyme.EntityViews.Asset;

import com.futuredyme.Entities.Asset.Asset;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.util.Objects;

/**
 * Mapping for DB view
 */
@Entity
@Immutable
@Table(name = "asset_to_work_task_type_classification")
public class AssetToWorkTaskTypeClassification {

    @OneToOne
    @MapsId
    private Asset asset;

    @Id
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetToWorkTaskTypeClassification that)) return false;
        return Objects.equals(getAsset(), that.getAsset()) && Objects.equals(getClassificationSet(), that.getClassificationSet());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getAsset(), getClassificationSet());
    }

    @ManyToOne
    @JoinColumn(name = "classification_set_id")
    private AssetToWorkTaskTypeClassificationSet classificationSet;

    public Long getId() {
        return id;
    }



    public Asset getAsset() {
        return asset;
    }

    public Long getClassificationSet() {
        return classificationSet.getId();
    }

    protected AssetToWorkTaskTypeClassification() {
    }
}