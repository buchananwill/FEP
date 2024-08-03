package com.futuredyme.EntityViews.Asset;

import com.futuredyme.Entities.Asset.Asset;
import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import org.hibernate.Hibernate;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class AssetToWorkTaskTypeToAssetClassificationSetId implements Serializable {
    private static final long serialVersionUID = -2229906653994378887L;

    @ManyToOne
    @JoinColumn(name = "id")
    private Asset id;

    @ManyToOne
    @JoinColumn(name = "classification_set_id")
    private WorkTaskTypeToAssetClassificationSet classificationSet;

    public Asset getId() {
        return id;
    }

    public WorkTaskTypeToAssetClassificationSet getClassificationSet() {
        return classificationSet;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        AssetToWorkTaskTypeToAssetClassificationSetId entity = (AssetToWorkTaskTypeToAssetClassificationSetId) o;
        return Objects.equals(this.id, entity.getId()) &&
                Objects.equals(this.classificationSet, entity.getClassificationSet());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, classificationSet);
    }

}