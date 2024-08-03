package com.futuredyme.EntityViews.Asset;

import com.futuredyme.Entities.Asset.Asset;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import org.hibernate.Hibernate;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class AssetByWorkTaskTypeToAssetClassificationId implements Serializable {
    private static final long serialVersionUID = 4757858831971674020L;

    @ManyToOne
    @JoinColumn(name = "id")
    private Asset asset;

    @Column(name = "classification_set_id")
    private Long classificationSetId;

    public Asset getAsset() {
        return asset;
    }

    public Long getClassificationSetId() {
        return classificationSetId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        AssetByWorkTaskTypeToAssetClassificationId entity = (AssetByWorkTaskTypeToAssetClassificationId) o;
        return Objects.equals(this.asset, entity.asset) &&
                Objects.equals(this.classificationSetId, entity.classificationSetId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(asset, classificationSetId);
    }

}